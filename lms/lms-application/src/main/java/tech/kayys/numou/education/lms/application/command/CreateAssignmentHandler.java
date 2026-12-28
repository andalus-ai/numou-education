package tech.kayys.numou.education.lms.application.command;

import tech.kayys.numou.education.lms.domain.Assignment;
import tech.kayys.numou.education.lms.domain.AssignmentId;
import tech.kayys.numou.education.lms.domain.CourseStatus;
import tech.kayys.numou.education.lms.spi.AssignmentRepository;
import tech.kayys.numou.education.lms.spi.CourseRepository;
import tech.kayys.numou.education.security.application.EducationAccessDeniedException;
import tech.kayys.numou.education.security.application.EducationAuthorizationGuard;
import tech.kayys.numou.foundation.application.result.Result;
import tech.kayys.numou.security.domain.valueobject.ActionType;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

public class CreateAssignmentHandler {
    private final CourseRepository courses;
    private final AssignmentRepository assignments;
    private final EducationAuthorizationGuard authorization;

    public CreateAssignmentHandler(CourseRepository courses, AssignmentRepository assignments,
                                   EducationAuthorizationGuard authorization) {
        this.courses = Objects.requireNonNull(courses);
        this.assignments = Objects.requireNonNull(assignments);
        this.authorization = Objects.requireNonNull(authorization);
    }

    public CompletionStage<Result<AssignmentId>> handle(CreateAssignmentCommand cmd) {
        return authorization.authorize(cmd.tenantId(), ActionType.CREATE, "education-assignment", "",
                        "parentCourseId=" + cmd.courseId().value())
                .thenCompose(verified -> courses.findById(cmd.courseId()).thenCompose(opt -> {
                    if (opt.isEmpty() || !opt.get().getTenantId().equals(verified.tenantId())) {
                        return Outcomes.<AssignmentId>failed("lms.course.not-found", "Course not found");
                    }
                    if (opt.get().getStatus() != CourseStatus.PUBLISHED) {
                        return Outcomes.<AssignmentId>failed("lms.course.not-published", "Assignments require a published course");
                    }
                    Assignment assignment;
                    try {
                        assignment = Assignment.create(AssignmentId.generate(), verified.tenantId(), cmd.courseId(), cmd.title(),
                                cmd.instructions(), cmd.dueAt(), cmd.maxScore(), cmd.allowLate());
                        if (cmd.publish()) assignment.publish();
                    } catch (IllegalArgumentException | NullPointerException e) {
                        return Outcomes.<AssignmentId>failed("lms.assignment.invalid", e.getMessage());
                    }
                    return assignments.save(assignment).thenApply(saved -> Result.success(saved.getId()));
                }))
                .exceptionallyCompose(error -> EducationAccessDeniedException.isCausedBy(error)
                        ? Outcomes.failed("education.access.denied", "Access denied")
                        : CompletableFuture.failedFuture(error));
    }
}

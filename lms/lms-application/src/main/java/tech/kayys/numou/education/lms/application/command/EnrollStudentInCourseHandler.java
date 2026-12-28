package tech.kayys.numou.education.lms.application.command;

import tech.kayys.numou.education.lms.domain.CourseId;
import tech.kayys.numou.education.lms.spi.CourseRepository;
import tech.kayys.numou.education.security.application.EducationAccessDeniedException;
import tech.kayys.numou.education.security.application.EducationAuthorizationGuard;
import tech.kayys.numou.foundation.application.result.Result;
import tech.kayys.numou.security.domain.valueobject.ActionType;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

public class EnrollStudentInCourseHandler {
    private final CourseRepository courses;
    private final EducationAuthorizationGuard authorization;

    public EnrollStudentInCourseHandler(CourseRepository courses, EducationAuthorizationGuard authorization) {
        this.courses = Objects.requireNonNull(courses);
        this.authorization = Objects.requireNonNull(authorization);
    }

    public CompletionStage<Result<CourseId>> handle(EnrollStudentInCourseCommand cmd) {
        return authorization.authorize(cmd.tenantId(), ActionType.UPDATE, "education-course",
                        cmd.courseId().value().toString())
                .thenCompose(verified -> authorization.authorize(verified.tenantId(), ActionType.READ,
                                "education-student", cmd.studentId().value().toString()))
                .thenCompose(verified -> courses.findById(cmd.courseId()).thenCompose(opt -> {
                    if (opt.isEmpty() || !opt.get().getTenantId().equals(verified.tenantId())) {
                        return Outcomes.<CourseId>failed("lms.course.not-found", "Course not found");
                    }
                    try {
                        opt.get().enroll(cmd.studentId());
                    } catch (IllegalStateException e) {
                        return Outcomes.<CourseId>failed("lms.course.cannot-enroll", e.getMessage());
                    }
                    return courses.save(opt.get()).thenApply(saved -> Result.success(saved.getId()));
                }))
                .exceptionallyCompose(error -> EducationAccessDeniedException.isCausedBy(error)
                        ? Outcomes.failed("education.access.denied", "Access denied")
                        : CompletableFuture.failedFuture(error));
    }
}

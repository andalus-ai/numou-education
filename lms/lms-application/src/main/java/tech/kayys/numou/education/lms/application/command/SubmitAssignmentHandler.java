package tech.kayys.numou.education.lms.application.command;

import tech.kayys.numou.education.lms.domain.Submission;
import tech.kayys.numou.education.lms.domain.SubmissionId;
import tech.kayys.numou.education.lms.spi.AssignmentRepository;
import tech.kayys.numou.education.lms.spi.CourseRepository;
import tech.kayys.numou.education.lms.spi.SubmissionRepository;
import tech.kayys.numou.education.security.application.EducationAccessDeniedException;
import tech.kayys.numou.education.security.application.EducationAuthorizationGuard;
import tech.kayys.numou.foundation.application.result.Result;
import tech.kayys.numou.security.domain.valueobject.ActionType;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

/** Creates a submission, or replaces the student's earlier one while it is still revisable. */
public class SubmitAssignmentHandler {
    private final AssignmentRepository assignments;
    private final CourseRepository courses;
    private final SubmissionRepository submissions;
    private final EducationAuthorizationGuard authorization;

    public SubmitAssignmentHandler(AssignmentRepository assignments, CourseRepository courses,
                                   SubmissionRepository submissions, EducationAuthorizationGuard authorization) {
        this.assignments = Objects.requireNonNull(assignments);
        this.courses = Objects.requireNonNull(courses);
        this.submissions = Objects.requireNonNull(submissions);
        this.authorization = Objects.requireNonNull(authorization);
    }

    public CompletionStage<Result<SubmissionId>> handle(SubmitAssignmentCommand cmd) {
        return authorization.authorize(cmd.tenantId(), ActionType.CREATE, "education-submission", "",
                        "parentAssignmentId=" + cmd.assignmentId().value() + ";studentId=" + cmd.studentId().value())
                .thenCompose(verified -> authorization.authorize(verified.tenantId(), ActionType.READ,
                                "education-student", cmd.studentId().value().toString()))
                .thenCompose(verified -> assignments.findById(cmd.assignmentId()).thenCompose(aOpt -> {
                    if (aOpt.isEmpty() || !aOpt.get().getTenantId().equals(verified.tenantId())) {
                        return Outcomes.<SubmissionId>failed("lms.assignment.not-found", "Assignment not found");
                    }
                    var assignment = aOpt.get();
                    return courses.findById(assignment.getCourseId()).thenCompose(cOpt -> {
                        if (cOpt.isEmpty() || !cOpt.get().getTenantId().equals(verified.tenantId())) {
                            return Outcomes.<SubmissionId>failed("lms.course.not-found", "Course not found");
                        }
                        if (!cOpt.get().isEnrolled(cmd.studentId())) {
                            return Outcomes.<SubmissionId>failed("lms.submission.not-enrolled", "Student is not enrolled in this course");
                        }
                        return submissions.findByAssignmentAndStudent(assignment.getId(), cmd.studentId()).thenCompose(existing -> {
                            if (existing.isPresent() && !existing.get().getTenantId().equals(verified.tenantId())) {
                                return Outcomes.<SubmissionId>failed("lms.submission.not-found", "Submission not found");
                            }
                            Submission submission;
                            try {
                                if (existing.isPresent()) {
                                    submission = existing.get();
                                    submission.resubmit(assignment, cmd.content(), cmd.now());
                                } else {
                                    submission = Submission.submit(SubmissionId.generate(), verified.tenantId(), assignment,
                                            cmd.studentId(), cmd.content(), cmd.now());
                                }
                            } catch (IllegalStateException | IllegalArgumentException e) {
                                return Outcomes.<SubmissionId>failed("lms.submission.rejected", e.getMessage());
                            }
                            return submissions.save(submission).thenApply(saved -> Result.success(saved.getId()));
                        });
                    });
                }))
                .exceptionallyCompose(error -> EducationAccessDeniedException.isCausedBy(error)
                        ? Outcomes.failed("education.access.denied", "Access denied")
                        : CompletableFuture.failedFuture(error));
    }
}

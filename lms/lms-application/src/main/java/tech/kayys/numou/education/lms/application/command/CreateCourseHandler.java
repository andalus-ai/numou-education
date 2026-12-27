package tech.kayys.numou.education.lms.application.command;

import tech.kayys.numou.education.lms.domain.Course;
import tech.kayys.numou.education.lms.domain.CourseId;
import tech.kayys.numou.education.lms.spi.CourseRepository;
import tech.kayys.numou.education.security.application.EducationAuthorizationGuard;
import tech.kayys.numou.education.security.application.EducationAccessDeniedException;
import tech.kayys.numou.security.domain.valueobject.ActionType;
import tech.kayys.numou.foundation.application.result.Result;

import java.util.Objects;
import java.util.concurrent.CompletionStage;

public class CreateCourseHandler {

    private final CourseRepository courses;
    private final EducationAuthorizationGuard authorization;

    public CreateCourseHandler(CourseRepository courses, EducationAuthorizationGuard authorization) {
        this.courses = Objects.requireNonNull(courses);
        this.authorization = Objects.requireNonNull(authorization);
    }

    public CompletionStage<Result<CourseId>> handle(CreateCourseCommand cmd) {
        return authorization.authorize(cmd.tenantId(), ActionType.CREATE, "education-course", "",
                        "parentSchoolId=" + cmd.schoolId().value())
                .thenCompose(verified -> {
                    Course course;
                    try {
                        course = Course.create(CourseId.generate(), verified.tenantId(), cmd.schoolId(), cmd.instructor(), cmd.title(),
                                cmd.code(), cmd.academicYear(), cmd.semester());
                    } catch (IllegalArgumentException | NullPointerException e) {
                        return Outcomes.failed("lms.course.invalid", e.getMessage());
                    }
                    return courses.save(course).thenApply(saved -> Result.success(saved.getId()));
                })
                .exceptionallyCompose(error -> EducationAccessDeniedException.isCausedBy(error)
                        ? Outcomes.failed("education.access.denied", "Access denied")
                        : java.util.concurrent.CompletableFuture.failedFuture(error));
    }
}

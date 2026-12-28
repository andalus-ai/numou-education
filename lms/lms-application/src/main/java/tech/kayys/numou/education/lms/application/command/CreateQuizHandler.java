package tech.kayys.numou.education.lms.application.command;

import tech.kayys.numou.education.lms.domain.CourseStatus;
import tech.kayys.numou.education.lms.domain.Quiz;
import tech.kayys.numou.education.lms.domain.QuizId;
import tech.kayys.numou.education.lms.spi.CourseRepository;
import tech.kayys.numou.education.lms.spi.QuizRepository;
import tech.kayys.numou.education.security.application.EducationAccessDeniedException;
import tech.kayys.numou.education.security.application.EducationAuthorizationGuard;
import tech.kayys.numou.foundation.application.result.Result;
import tech.kayys.numou.security.domain.valueobject.ActionType;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

public class CreateQuizHandler {
    private final CourseRepository courses;
    private final QuizRepository quizzes;
    private final EducationAuthorizationGuard authorization;

    public CreateQuizHandler(CourseRepository courses, QuizRepository quizzes,
                             EducationAuthorizationGuard authorization) {
        this.courses = Objects.requireNonNull(courses);
        this.quizzes = Objects.requireNonNull(quizzes);
        this.authorization = Objects.requireNonNull(authorization);
    }

    public CompletionStage<Result<QuizId>> handle(CreateQuizCommand cmd) {
        return authorization.authorize(cmd.tenantId(), ActionType.CREATE, "education-quiz", "",
                        "parentCourseId=" + cmd.courseId().value())
                .thenCompose(verified -> courses.findById(cmd.courseId()).thenCompose(opt -> {
                    if (opt.isEmpty() || !opt.get().getTenantId().equals(verified.tenantId())) {
                        return Outcomes.<QuizId>failed("lms.course.not-found", "Course not found");
                    }
                    if (opt.get().getStatus() != CourseStatus.PUBLISHED) {
                        return Outcomes.<QuizId>failed("lms.course.not-published", "Quizzes require a published course");
                    }
                    Quiz quiz;
                    try {
                        quiz = Quiz.create(QuizId.generate(), verified.tenantId(), cmd.courseId(), cmd.title(), cmd.maxAttempts());
                        if (cmd.questions() != null) cmd.questions().forEach(quiz::addQuestion);
                        if (cmd.publish()) quiz.publish();
                    } catch (IllegalArgumentException | IllegalStateException | NullPointerException e) {
                        return Outcomes.<QuizId>failed("lms.quiz.invalid", e.getMessage());
                    }
                    return quizzes.save(quiz).thenApply(saved -> Result.success(saved.getId()));
                }))
                .exceptionallyCompose(error -> EducationAccessDeniedException.isCausedBy(error)
                        ? Outcomes.failed("education.access.denied", "Access denied")
                        : CompletableFuture.failedFuture(error));
    }
}

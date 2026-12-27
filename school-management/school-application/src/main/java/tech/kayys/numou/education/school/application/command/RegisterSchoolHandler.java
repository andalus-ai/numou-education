package tech.kayys.numou.education.school.application.command;

import tech.kayys.numou.education.core.Npsn;
import tech.kayys.numou.education.core.SchoolId;
import tech.kayys.numou.education.school.domain.School;
import tech.kayys.numou.education.school.spi.SchoolRepository;
import tech.kayys.numou.education.security.application.EducationAuthorizationGuard;
import tech.kayys.numou.education.security.application.EducationAccessDeniedException;
import tech.kayys.numou.security.domain.valueobject.ActionType;
import tech.kayys.numou.foundation.application.result.Result;

import java.util.Objects;
import java.util.concurrent.CompletionStage;

public class RegisterSchoolHandler {

    private final SchoolRepository schools;
    private final EducationAuthorizationGuard authorization;

    public RegisterSchoolHandler(SchoolRepository schools, EducationAuthorizationGuard authorization) {
        this.schools = Objects.requireNonNull(schools);
        this.authorization = Objects.requireNonNull(authorization);
    }

    public CompletionStage<Result<SchoolId>> handle(RegisterSchoolCommand cmd) {
        SchoolId schoolId = SchoolId.generate();
        return authorization.authorize(cmd.tenantId(), ActionType.CREATE, "education-school", schoolId.value().toString())
                .thenCompose(verified -> {
                    School school;
                    try {
                        school = School.register(schoolId, verified.tenantId(), Npsn.of(cmd.npsn()), cmd.name(),
                                cmd.level(), cmd.curriculum(), cmd.ownership());
                    } catch (IllegalArgumentException | NullPointerException e) {
                        return Outcomes.failed("school.invalid", e.getMessage());
                    }
                    return schools.save(school).thenApply(saved -> Result.success(saved.getId()));
                })
                .exceptionallyCompose(error -> EducationAccessDeniedException.isCausedBy(error)
                        ? Outcomes.failed("education.access.denied", "Access denied")
                        : java.util.concurrent.CompletableFuture.failedFuture(error));
    }
}

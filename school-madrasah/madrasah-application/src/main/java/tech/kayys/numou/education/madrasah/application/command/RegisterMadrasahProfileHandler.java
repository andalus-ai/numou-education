package tech.kayys.numou.education.madrasah.application.command;

import tech.kayys.numou.education.madrasah.domain.MadrasahProfile;
import tech.kayys.numou.education.madrasah.domain.MadrasahProfileId;
import tech.kayys.numou.education.madrasah.domain.Nsm;
import tech.kayys.numou.education.madrasah.spi.MadrasahProfileRepository;
import tech.kayys.numou.education.security.application.EducationAuthorizationGuard;
import tech.kayys.numou.education.security.application.EducationAccessDeniedException;
import tech.kayys.numou.security.domain.valueobject.ActionType;
import tech.kayys.numou.foundation.application.result.Result;

import java.util.Objects;
import java.util.concurrent.CompletionStage;

public class RegisterMadrasahProfileHandler {

    private final MadrasahProfileRepository profiles;
    private final EducationAuthorizationGuard authorization;

    public RegisterMadrasahProfileHandler(MadrasahProfileRepository profiles, EducationAuthorizationGuard authorization) {
        this.profiles = Objects.requireNonNull(profiles);
        this.authorization = Objects.requireNonNull(authorization);
    }

    public CompletionStage<Result<MadrasahProfileId>> handle(RegisterMadrasahProfileCommand cmd) {
        return authorization.authorize(cmd.tenantId(), ActionType.CREATE, "education-madrasah-profile", "",
                        "parentSchoolId=" + cmd.schoolId().value())
                .thenCompose(verified -> profiles.findBySchool(cmd.schoolId()).thenCompose(existing -> {
                    if (existing.isPresent()) {
                        return Outcomes.<MadrasahProfileId>failed("madrasah.profile.exists", "School already has a madrasah profile");
                    }
                    MadrasahProfile profile;
                    try {
                        profile = MadrasahProfile.register(MadrasahProfileId.generate(), verified.tenantId(), cmd.schoolId(),
                                Nsm.of(cmd.nsm()), cmd.level(), cmd.ownership());
                        if (cmd.tahfidzProgram()) profile.enableTahfidzProgram();
                    } catch (IllegalArgumentException | NullPointerException e) {
                        return Outcomes.<MadrasahProfileId>failed("madrasah.profile.invalid", e.getMessage());
                    }
                    return profiles.save(profile).thenApply(saved -> Result.success(saved.getId()));
                }))
                .exceptionallyCompose(error -> EducationAccessDeniedException.isCausedBy(error)
                        ? Outcomes.failed("education.access.denied", "Access denied")
                        : java.util.concurrent.CompletableFuture.failedFuture(error));
    }
}

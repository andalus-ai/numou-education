package tech.kayys.numou.education.pesantren.application.command;

import tech.kayys.numou.education.pesantren.domain.Pesantren;
import tech.kayys.numou.education.pesantren.domain.PesantrenId;
import tech.kayys.numou.education.pesantren.spi.PesantrenRepository;
import tech.kayys.numou.education.security.application.EducationAuthorizationGuard;
import tech.kayys.numou.education.security.application.EducationAccessDeniedException;
import tech.kayys.numou.security.domain.valueobject.ActionType;
import tech.kayys.numou.foundation.application.result.Result;

import java.util.Objects;
import java.util.concurrent.CompletionStage;

public class RegisterPesantrenHandler {

    private final PesantrenRepository pesantrens;
    private final EducationAuthorizationGuard authorization;

    public RegisterPesantrenHandler(PesantrenRepository pesantrens, EducationAuthorizationGuard authorization) {
        this.pesantrens = Objects.requireNonNull(pesantrens);
        this.authorization = Objects.requireNonNull(authorization);
    }

    public CompletionStage<Result<PesantrenId>> handle(RegisterPesantrenCommand cmd) {
        String parentSchool = cmd.affiliatedSchool() == null ? "" : "parentSchoolId=" + cmd.affiliatedSchool().value();
        return authorization.authorize(cmd.tenantId(), ActionType.CREATE, "education-pesantren", "", parentSchool)
                .thenCompose(verified -> {
                    Pesantren pesantren;
                    try {
                        pesantren = Pesantren.register(PesantrenId.generate(), verified.tenantId(), cmd.name(), cmd.nspp(),
                                cmd.type(), cmd.affiliatedSchool());
                    } catch (IllegalArgumentException | NullPointerException e) {
                        return Outcomes.failed("pesantren.invalid", e.getMessage());
                    }
                    return pesantrens.save(pesantren).thenApply(saved -> Result.success(saved.getId()));
                })
                .exceptionallyCompose(error -> EducationAccessDeniedException.isCausedBy(error)
                        ? Outcomes.failed("education.access.denied", "Access denied")
                        : java.util.concurrent.CompletableFuture.failedFuture(error));
    }
}

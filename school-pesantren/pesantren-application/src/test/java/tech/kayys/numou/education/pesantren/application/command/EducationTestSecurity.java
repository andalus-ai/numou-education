package tech.kayys.numou.education.pesantren.application.command;

import io.smallrye.mutiny.Uni;
import tech.kayys.numou.education.security.application.EducationAuthorizationGuard;
import tech.kayys.numou.foundation.domain.tenant.TenantId;
import tech.kayys.numou.security.domain.authorization.AccessDecision;
import tech.kayys.numou.security.domain.authorization.Principal;
import tech.kayys.numou.security.domain.identifier.PrincipalId;
import tech.kayys.numou.security.spi.context.VerifiedPrincipalContext;

import java.util.Optional;

final class EducationTestSecurity {
    private EducationTestSecurity() {}

    static EducationAuthorizationGuard allowFor(TenantId tenant) {
        return new EducationAuthorizationGuard(
                () -> Optional.of(new VerifiedPrincipalContext(
                        Principal.of(PrincipalId.generate(), "test-user", tenant), tenant)),
                request -> Uni.createFrom().item(AccessDecision.allow("test policy")));
    }
}

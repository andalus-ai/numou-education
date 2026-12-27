package tech.kayys.numou.education.security.application;

import io.smallrye.mutiny.Uni;
import org.junit.jupiter.api.Test;
import tech.kayys.numou.foundation.domain.tenant.TenantId;
import tech.kayys.numou.security.domain.authorization.AccessDecision;
import tech.kayys.numou.security.domain.authorization.Principal;
import tech.kayys.numou.security.domain.identifier.PrincipalId;
import tech.kayys.numou.security.domain.valueobject.ActionType;
import tech.kayys.numou.security.spi.context.VerifiedPrincipalContext;
import tech.kayys.numou.security.spi.port.AuthorizationServicePort;
import tech.kayys.numou.security.spi.port.CurrentPrincipalContextPort;

import java.util.Optional;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EducationAuthorizationGuardTest {

    private VerifiedPrincipalContext context(TenantId tenant) {
        return new VerifiedPrincipalContext(Principal.of(PrincipalId.generate(), "test-user", tenant), tenant);
    }

    @Test
    void authorizeUsesOnlyVerifiedPrincipalAndTenant() {
        TenantId tenant = TenantId.generate();
        VerifiedPrincipalContext verified = context(tenant);
        AtomicReference<tech.kayys.numou.security.domain.authorization.AccessRequest> captured = new AtomicReference<>();
        CurrentPrincipalContextPort current = () -> Optional.of(verified);
        AuthorizationServicePort policy = request -> {
            captured.set(request);
            return Uni.createFrom().item(AccessDecision.allow("test"));
        };

        var result = new EducationAuthorizationGuard(current, policy)
                .authorize(tenant, ActionType.CREATE, "education-school", "", "parentSchoolId=school-1")
                .toCompletableFuture().join();

        assertThat(result).isSameAs(verified);
        assertThat(captured.get().principal()).isSameAs(verified.principal());
        assertThat(captured.get().tenantId()).isEqualTo(verified.tenantId());
        assertThat(captured.get().resourceType()).isEqualTo("education-school");
        assertThat(captured.get().resourceId()).isEmpty();
        assertThat(captured.get().context()).isEqualTo("parentSchoolId=school-1");
    }

    @Test
    void missingVerifiedContextFailsClosed() {
        CurrentPrincipalContextPort current = Optional::<VerifiedPrincipalContext>empty;
        AuthorizationServicePort policy = request -> Uni.createFrom().item(AccessDecision.allow("must not be reached"));

        assertThatThrownBy(() -> new EducationAuthorizationGuard(current, policy)
                .authorize(TenantId.generate(), ActionType.CREATE, "education-school", "")
                .toCompletableFuture().join())
                .isInstanceOf(CompletionException.class)
                .hasCauseInstanceOf(EducationAccessDeniedException.class);
    }

    @Test
    void assertedTenantMismatchFailsBeforePolicyEvaluation() {
        TenantId verifiedTenant = TenantId.generate();
        CurrentPrincipalContextPort current = () -> Optional.of(context(verifiedTenant));
        AtomicReference<Boolean> evaluated = new AtomicReference<>(false);
        AuthorizationServicePort policy = request -> {
            evaluated.set(true);
            return Uni.createFrom().item(AccessDecision.allow("must not be reached"));
        };

        assertThatThrownBy(() -> new EducationAuthorizationGuard(current, policy)
                .authorize(TenantId.generate(), ActionType.CREATE, "education-school", "")
                .toCompletableFuture().join())
                .isInstanceOf(CompletionException.class)
                .hasCauseInstanceOf(EducationAccessDeniedException.class);
        assertThat(evaluated.get()).isFalse();
    }

    @Test
    void policyDenialFailsClosed() {
        TenantId tenant = TenantId.generate();
        CurrentPrincipalContextPort current = () -> Optional.of(context(tenant));
        AuthorizationServicePort policy = request -> Uni.createFrom().item(AccessDecision.deny("private policy detail"));

        assertThatThrownBy(() -> new EducationAuthorizationGuard(current, policy)
                .authorize(tenant, ActionType.UPDATE, "education-school", "student-1")
                .toCompletableFuture().join())
                .isInstanceOf(CompletionException.class)
                .hasCauseInstanceOf(EducationAccessDeniedException.class);
    }
}

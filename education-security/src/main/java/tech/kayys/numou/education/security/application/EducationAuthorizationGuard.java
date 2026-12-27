package tech.kayys.numou.education.security.application;

import io.smallrye.mutiny.Uni;
import tech.kayys.numou.foundation.domain.tenant.TenantId;
import tech.kayys.numou.security.domain.authorization.AccessDecision;
import tech.kayys.numou.security.domain.authorization.AccessRequest;
import tech.kayys.numou.security.domain.valueobject.ActionType;
import tech.kayys.numou.security.spi.context.VerifiedPrincipalContext;
import tech.kayys.numou.security.spi.port.AuthorizationServicePort;
import tech.kayys.numou.security.spi.port.CurrentPrincipalContextPort;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CompletionException;

/**
 * Enforces the Numou Security trust boundary for Education application use cases.
 *
 * <p>The tenant supplied by a command is treated only as an assertion to compare
 * with Security's verified tenant. It is never used as the authorization scope.
 * The principal and tenant in AccessRequest always come from the verified context.
 */
public final class EducationAuthorizationGuard {

    private final CurrentPrincipalContextPort principalContext;
    private final AuthorizationServicePort authorization;

    public EducationAuthorizationGuard(CurrentPrincipalContextPort principalContext,
                                        AuthorizationServicePort authorization) {
        this.principalContext = Objects.requireNonNull(principalContext, "principalContext");
        this.authorization = Objects.requireNonNull(authorization, "authorization");
    }

    public CompletionStage<VerifiedPrincipalContext> authorize(
            TenantId assertedTenant,
            ActionType action,
            String resourceType,
            String resourceId) {
        return authorize(assertedTenant, action, resourceType, resourceId, "");
    }

    /**
     * The optional context carries a trusted domain scope (for example, the parent
     * school ID when creating a course). It is evaluated by Security policy and is
     * never treated as identity or tenant evidence.
     */
    public CompletionStage<VerifiedPrincipalContext> authorize(
            TenantId assertedTenant,
            ActionType action,
            String resourceType,
            String resourceId,
            String policyContext) {
        final VerifiedPrincipalContext verified;
        try {
            verified = principalContext.require();
        } catch (RuntimeException unavailable) {
            return CompletableFuture.failedFuture(new EducationAccessDeniedException());
        }

        if (assertedTenant == null || !verified.tenantId().equals(assertedTenant)) {
            return CompletableFuture.failedFuture(new EducationAccessDeniedException());
        }
        if (action == null || resourceType == null || resourceType.isBlank()) {
            return CompletableFuture.failedFuture(new IllegalArgumentException("Authorization action and resource type are required"));
        }

        try {
            Uni<AccessDecision> decision = Objects.requireNonNull(
                    authorization.authorize(new AccessRequest(
                            verified.principal(), verified.tenantId(), action, resourceType, resourceId, policyContext)),
                    "Authorization service returned no decision");
            return decision.subscribeAsCompletionStage().handle((result, failure) -> {
                if (failure != null || result == null || !result.isAllowed()) {
                    throw new CompletionException(new EducationAccessDeniedException());
                }
                return verified;
            });
        } catch (RuntimeException failure) {
            return CompletableFuture.failedFuture(failure instanceof EducationAccessDeniedException
                    ? failure : new EducationAccessDeniedException());
        }
    }
}

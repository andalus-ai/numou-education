package tech.kayys.numou.education.school.application.command;

import tech.kayys.numou.education.school.domain.ReportCardId;
import tech.kayys.numou.education.school.spi.ReportCardRepository;
import tech.kayys.numou.education.security.application.EducationAccessDeniedException;
import tech.kayys.numou.education.security.application.EducationAuthorizationGuard;
import tech.kayys.numou.foundation.application.result.Result;
import tech.kayys.numou.security.domain.valueobject.ActionType;

import java.util.Objects;
import java.util.concurrent.CompletionStage;

public class FinalizeReportCardHandler {

    private final ReportCardRepository reportCards;
    private final EducationAuthorizationGuard authorization;

    public FinalizeReportCardHandler(ReportCardRepository reportCards, EducationAuthorizationGuard authorization) {
        this.reportCards = Objects.requireNonNull(reportCards);
        this.authorization = Objects.requireNonNull(authorization);
    }

    public CompletionStage<Result<ReportCardId>> handle(FinalizeReportCardCommand cmd) {
        return authorization.authorize(cmd.tenantId(), ActionType.UPDATE, "education-report-card",
                        cmd.reportCardId().value().toString())
                .thenCompose(verified -> reportCards.findById(cmd.reportCardId()).thenCompose(opt -> {
                    if (opt.isEmpty() || !opt.get().getTenantId().equals(verified.tenantId())) {
                        return Outcomes.<ReportCardId>failed("school.report-card.not-found", "Report card not found");
                    }
                    var rc = opt.get();
                    try {
                        rc.finalizeCard();
                    } catch (IllegalStateException e) {
                        return Outcomes.<ReportCardId>failed("school.report-card.cannot-finalize", e.getMessage());
                    }
                    return reportCards.save(rc).thenApply(saved -> Result.success(saved.getId()));
                }))
                .exceptionallyCompose(error -> EducationAccessDeniedException.isCausedBy(error)
                        ? Outcomes.failed("education.access.denied", "Access denied")
                        : java.util.concurrent.CompletableFuture.failedFuture(error));
    }
}

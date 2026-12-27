package tech.kayys.numou.education.school.application.command;

import tech.kayys.numou.education.school.domain.ReportCardId;
import tech.kayys.numou.education.school.spi.ReportCardRepository;
import tech.kayys.numou.education.security.application.EducationAccessDeniedException;
import tech.kayys.numou.education.security.application.EducationAuthorizationGuard;
import tech.kayys.numou.foundation.application.result.Result;
import tech.kayys.numou.security.domain.valueobject.ActionType;

import java.util.Objects;
import java.util.concurrent.CompletionStage;

/** Fills a draft report card with subject results, attendance totals and the homeroom note. */
public class RecordReportCardHandler {

    private final ReportCardRepository reportCards;
    private final EducationAuthorizationGuard authorization;

    public RecordReportCardHandler(ReportCardRepository reportCards, EducationAuthorizationGuard authorization) {
        this.reportCards = Objects.requireNonNull(reportCards);
        this.authorization = Objects.requireNonNull(authorization);
    }

    public CompletionStage<Result<ReportCardId>> handle(RecordReportCardCommand cmd) {
        return authorization.authorize(cmd.tenantId(), ActionType.UPDATE, "education-report-card",
                        cmd.reportCardId().value().toString())
                .thenCompose(verified -> reportCards.findById(cmd.reportCardId()).thenCompose(opt -> {
                    if (opt.isEmpty() || !opt.get().getTenantId().equals(verified.tenantId())) {
                        return Outcomes.<ReportCardId>failed("school.report-card.not-found", "Report card not found");
                    }
                    var rc = opt.get();
                    try {
                        if (cmd.subjects() != null) cmd.subjects().forEach(rc::recordSubject);
                        rc.recordAttendance(cmd.sick(), cmd.permitted(), cmd.absent());
                        if (cmd.homeroomNote() != null) rc.writeHomeroomNote(cmd.homeroomNote());
                    } catch (IllegalStateException | IllegalArgumentException e) {
                        return Outcomes.<ReportCardId>failed("school.report-card.cannot-edit", e.getMessage());
                    }
                    return reportCards.save(rc).thenApply(saved -> Result.success(saved.getId()));
                }))
                .exceptionallyCompose(error -> EducationAccessDeniedException.isCausedBy(error)
                        ? Outcomes.failed("education.access.denied", "Access denied")
                        : java.util.concurrent.CompletableFuture.failedFuture(error));
    }
}

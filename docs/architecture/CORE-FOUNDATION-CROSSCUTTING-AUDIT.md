# Numou Education — Core/Foundation Cross-Cutting Contract Audit

**Audit date:** 2026-12-27  
**Source:** current `andalus-ai/numu` default-branch Git tree and the exact source/POM files linked below.  
**Status:** source-inspected contracts; artifact resolution and runtime integration remain unverified.

## 1. Domain events vs public business events

Core deliberately distinguishes:

- `DomainEvent` (`numou-foundation`): internal domain fact with event ID, occurrence time, and type. It has no tenant, aggregate, or correlation fields.
- `BusinessEvent` (`numou-event-domain`): public ecosystem contract extending DomainEvent, with a stable dotted event type and an explicit event contract version.
- `EventEnvelope<T>`: transport-neutral wrapper around a BusinessEvent, with metadata and envelope version.
- `EventMetadata`: event ID, correlation ID, causation ID, tenant ID (nullable for platform events), participant ID, actor ID, occurrence time, and trace ID.
- `EventPublisherPort` (`numou-event-spi`): transport-independent publisher port.

`EventVersion` uses major/minor versioning: additive compatible changes increment minor; breaking changes increment major. `EventEnvelope.of` takes the version from the payload.

**Education rules**
1. Keep internal school aggregate events private unless another bounded context genuinely needs the fact.
2. Publish only explicit Education `BusinessEvent` contracts for cross-capability consumers; version them from the first release.
3. Put tenant/actor/correlation/causation data in the envelope metadata, not duplicated ad hoc in payload fields.
4. Derive tenant and actor from verified server-side context. Never populate actor/tenant from request-supplied display names or headers.
5. Avoid publishing student PII or NIK in event payloads. Prefer opaque subject/aggregate references and let authorized consumers retrieve permitted details.

## 2. Transactional outbox boundary

Core's `OutboxDomainEventSink` converts domain events to outbox entries and appends them through `OutboxStorePort`. Its documented contract is that it runs inside the Unit of Work so aggregate state and outbox append commit or roll back together. The inspected test verifies metadata propagation, preservation of the aggregate-generated event ID, serialization, and empty-batch behavior.

This is a useful platform pattern, not proof that Education can safely instantiate the sink directly. The test shown is an adapter-level unit test; it does not establish Education's transaction wiring or end-to-end database atomicity.

**Education rules**
- Do not implement a second outbox, relay, retry queue, or broker publisher.
- Use the platform's Unit of Work/outbox composition once the correct public artifacts and runtime wiring are verified.
- Add an Education integration test proving aggregate write + outbox append atomicity, rollback behavior, tenant isolation, and redelivery deduplication before production use.

## 3. Idempotency contract and retry semantics

Core's `IdempotentExecutor` claims a `(scope, key)` pair through `IdempotencyStorePort`, replays a recorded result for duplicates, and releases a claim only when business work fails. If business work succeeds but result encoding/persistence fails, it intentionally retains the claim to prevent an unsafe duplicate side effect. A duplicate with no replayable result raises `DuplicateRequestException` and requires reconciliation rather than automatic re-execution.

**Education rules**
- Require idempotency for retryable enrolment, attendance imports, assessment submissions, result publication, fee-obligation creation requests, and inbound event handling where duplicate effects are possible.
- Scope keys with the verified tenant and operation/resource namespace; never trust a client-provided scope.
- Preserve the platform's uncertain-outcome/reconciliation behavior. Do not release a claim merely because response persistence failed.
- Define which commands are naturally idempotent and which require stored replay results.

## 4. Tenant isolation and request context

Core Foundation provides:

- `TenantId` as the typed tenant identifier.
- `TenantAware` to mark tenant-owned aggregates.
- `TenantScopedRepository` whose operations are bounded by the active execution context; callers do not pass tenant IDs to each repository method.
- A request-scoped `RequestContextHolder` intended to avoid ThreadLocal cross-request leakage in reactive execution. It has an explicit verified-tenant state.
- A legacy static `TenantContext` facade with a ThreadLocal fallback outside active request scope. The inspected holder/facade sources contain sandbox-not-compiled notes.

Security's `CurrentPrincipalContextPort` remains the verified application-facing principal + tenant source identified in the primary contract audit. Do not use a legacy static/thread-local accessor or raw request header as proof of tenant scope.

Core's `TenantTransaction` sets PostgreSQL `app.tenant_id` transaction-locally for RLS and documents joining the Unit of Work, but the source itself says it was not compiled in the authoring sandbox. Do not treat this helper as a verified production primitive without the owning repository's build and PostgreSQL integration evidence.

**Education rules**
- Tenant-own all institutional records that belong to a deployment tenant, but model institution/campus/class separately from the platform tenant.
- Make every tenant-owned aggregate implement the canonical tenant ownership contract if the selected persistence architecture requires it.
- Ensure tenant context is propagated across reactive work and asynchronous jobs; background jobs must receive an explicit trusted execution identity/scope.
- Test cross-tenant reads, writes, unique constraints, event consumption, and RLS. A tenant ID in a DTO is not authorization.

## 5. Audit metadata

Foundation's `AuditMeta` carries created/updated actor strings and timestamps. It is intentionally small; it does not itself verify actor identity or provide a complete immutable audit trail.

**Education rules**
- Populate actor identifiers only from verified Security context (prefer stable principal/service identifiers over mutable handles or display names).
- Use the platform's dedicated audit capability/immutable audit records for sensitive student, guardian, assessment, and official-record access/change history; do not mistake `AuditMeta` for that entire capability.
- Include purpose, resource, action, outcome, tenant, and correlation context in security/audit records according to the canonical audit contract once verified.
- Never log student records or sensitive attributes merely to make an audit trail.

## 6. Application errors — adapter mapping caveat

Foundation's `ApplicationError` is a transport-neutral `(code, message)` value and `ApplicationErrorException` carries it to inbound adapters. The inspected `ApplicationErrors` factory emits generic codes such as `NOT_FOUND`, `CONFLICT`, `UNAUTHORIZED`, and `FORBIDDEN`.

However, the inspected `BaseApplicationErrorExceptionMapper` maps suffix forms such as `*_NOT_FOUND`, `*_CONFLICT`, `*_UNAUTHORIZED`, and `*_FORBIDDEN`; the generic factory codes above do not match those suffix checks and fall through to its default BAD_REQUEST mapping.

**Education decision:** do not assume generic factory codes automatically map to the intended HTTP status. Define stable Education error codes and add explicit adapter mapping tests for every public API. This is an upstream Foundation consistency issue to reconcile with the Core owners; Education should not silently fork or patch the shared mapper.

## 7. Packaging gap relevant to the first vertical slice

The inspected Core `numou-bom` currently manages `numou-reliability-application` and `numou-reliability-adapter`, but not `numou-reliability-spi`. It manages event transport adapters, but not `numou-event-domain` or `numou-event-spi`.

The event and reliability POMs declare these artifacts within Core's reactor, but the platform BOM does not currently manage all the exact artifacts needed for a clean external consumer. This is a dependency-alignment gap, not a reason to hardcode versions in Education.

**Decision:** before Education depends on event/outbox/idempotency artifacts, reconcile Core's public artifact/BOM coverage and verify clean package resolution. The first school-management slice can be designed independently of these implementation dependencies; add them only when persistence/events are implemented.

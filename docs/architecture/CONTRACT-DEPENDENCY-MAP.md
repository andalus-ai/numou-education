# Numou Education — Contract Dependency Map

**Status:** source-inspected candidate contracts; not yet a production dependency lockfile.  
**Version observed:** current sibling artifacts use `0.1.0-SNAPSHOT`. Publication and clean-room resolution have not been verified.

## 1. Verified primary integration contracts

| Concern | Verified public type/artifact | Education use | Dependency decision |
|---|---|---|---|
| Canonical subject reference | `numou-identity-contract`: `CanonicalSubjectReference(UUID subjectId, String subjectType)` | Reference Identity-owned Person/Organization subjects in Education relationships and events. | Candidate direct dependency only where used. It is not currently listed in Core `numou-bom`; do not assume BOM management. |
| Verified caller and tenant scope | `numou-security-spi`: `CurrentPrincipalContextPort`, `VerifiedPrincipalContext` | Resolve authenticated actor and trusted tenant scope at the application boundary. | Preferred Security context contract. `current()` may be empty; `require()` fails closed. |
| Application authorization | `numou-security-spi`: `AuthorizationServicePort`, `AccessRequest`, `AccessDecision` | Authorize Education actions/resources with tenant and resource context. | Use Security; never duplicate RBAC/ABAC or rely on role strings alone. |
| Resource-level policy | `numou-security-spi`: `ResourceAuthorizationPort` | Fine-grained student, guardian, class, assessment, and record access. | Configure resource types and policies through Security's supported composition; missing required evaluator must deny. |
| Tenant lifecycle/provisioning | Core `numou-tenancy-spi`: repository and provisioner ports | Only if a deployment explicitly orchestrates tenant lifecycle/provisioning. | Not a default Education dependency and not the current-request context API. |

### Identity/principal distinction

Identity's `CanonicalSubjectReference` is only a canonical Person/Organization reference. Security owns the separate verified association between a Security principal and an Identity subject through `PrincipalSubjectBinding` / `PrincipalSubjectBindingService`. The Security binding workflow requires a verified HUMAN principal, verified tenant, one-time proof, and Identity-side subject verification; the binding itself grants no tenant membership or permissions.

Education stores canonical subject IDs/types for student, guardian, educator, and organization relationships; it owns its education-specific relationships (e.g. guardian-of-student and educator-to-class). It never treats a subject reference as authentication or authorization and never creates a duplicate principal-subject binding lifecycle.

## 2. Core cross-cutting contracts

| Concern | Core contract | Intended Education use | Dependency caveat |
|---|---|---|---|
| Domain event | `numou-foundation`: `DomainEvent` | Private aggregate facts. | Do not expose every domain event as an integration event. |
| Public business event | `numou-event-domain`: `BusinessEvent`, `EventEnvelope`, `EventMetadata`, `EventVersion` | Versioned Education integration events only when another bounded context needs them. | Existing in Core reactor, but Event Domain is not currently managed in Core `numou-bom`. |
| Event publishing | `numou-event-spi`: `EventPublisherPort` | Publish envelopes through replaceable transport. | Existing in Core reactor, but Event SPI is not currently managed in Core `numou-bom`. |
| Idempotency | `numou-reliability-application`: `IdempotentExecutor`; `numou-reliability-spi`: `IdempotencyStorePort` | Protect retryable enrolment, attendance, submission, publication, and inbound event handling. | Reliability Application is managed in Core BOM; Reliability SPI is not. Verify compatible artifact alignment and scope with trusted tenant. |
| Transactional outbox | Core aggregate persistence `OutboxDomainEventSink` and Reliability outbox ports | Atomic aggregate state + event append. | Adapter-level code exists; Education transaction/runtime composition and production verification remain unproven. Do not duplicate outbox infrastructure. |
| Tenant ownership | `numou-foundation`: `TenantId`, `TenantAware`, `TenantScopedRepository` | Mark and query tenant-owned institutional records. | Requires trusted active context and correct adapter wiring; do not use raw tenant input. |
| Audit metadata | `numou-foundation`: `AuditMeta` | Basic created/updated actor and timestamps. | Not a complete immutable audit/security trail. |
| Application errors | `numou-foundation-application`: `ApplicationError`, `ApplicationErrors` | Stable machine-readable application errors. | Generic factory codes do not align with suffix checks in the inspected base HTTP mapper; test explicit Education mappings. |

## 3. Optional integrations — source inspection still required

| Capability | Candidate artifact observed | Potential Education use | Gate before dependency |
|---|---|---|---|
| Workforce | `numou-workforce-spi` | Verify employment/worker facts for educators or staff. | Inspect public application/port contracts; Education still owns teaching assignments and academic responsibilities. |
| Document | `numou-document-application` | Student evidence, certificates, signed forms, report-card files. | Inspect document reference, version, lifecycle, and authorization APIs. |
| Notification | `numou-notification-application` | Delivery of school communications and workflow notifications. | Inspect notification intent, recipient, preference, and idempotency contracts. |
| Finance | Billing application artifact not yet established; `finance-billing` is an aggregator. | Fee definitions may be Education-owned; invoices, receivables, payments, and ledger are Finance-owned. | Identify exact published Finance application contract before integration. |
| Budget | `numou-budget` reactor contains domain/application/SPI/adapter modules. | Read budget availability or submit commitments where applicable. | Inspect the consumer-facing API; do not depend on the root aggregator or access budget persistence. |

## 4. Build and version alignment

- Core `core/parent/pom.xml` defines `numou-parent:0.1.0-SNAPSHOT`, Java 21, and Quarkus BOM 4.0.2.
- Core `core/bom/pom.xml` defines `numou-bom`; it manages Security and Tenancy SPI but not `numou-identity-contract`.
- The same Core BOM manages Reliability Application/Adapter but not Reliability SPI; it manages event transport adapters but not Event Domain/SPI.
- Identity's root reactor includes `numou-identity-contract`, whose POM inherits `numou-parent` and has only JUnit as a test dependency. No Identity BOM was present in the inspected Identity tree.
- Security's root reactor includes `numou-security-spi`; its own BOM imports `numou-bom`.
- Parent/BOM POMs declare GitHub Packages configuration. Actual artifact publication and clean-room resolution have not been verified.
- Other extracted repositories still show parent/version inconsistencies. Do not copy their POMs or assume every candidate coordinate resolves.

## 5. Dependency rules

1. Keep the Education shared kernel free of Security application/runtime, persistence, and provider dependencies.
2. Keep Education domain/application modules framework-independent.
3. Use Identity subject references; do not copy global person/contact/profile data.
4. Use Security verified context and authorization contracts; do not parse tenant headers or implement a parallel access policy engine.
5. Use Tenancy lifecycle APIs only for explicit lifecycle orchestration, not to discover the current tenant from a request.
6. Reuse Core event, outbox, idempotency, tenant, and audit infrastructure after artifact/BOM alignment and runtime wiring are verified.
7. Add optional capability dependencies only in the Education module that needs them.
8. Do not treat POM presence as proof of release, compatibility, or clean-room resolution.

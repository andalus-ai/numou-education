# School Management — First Vertical Slice Design

**Status:** proposed domain design for review; not implementation or a frozen public contract.  
**Scope:** institution setup → academic year → class group (rombel) → learner enrolment, with a defined guardian-relationship extension.

## 1. Design objective

Deliver one complete SIS lifecycle that proves the Education boundary and its Numou integrations. Start with one bounded context, not a collection of empty modules.

The first slice should answer:

- Which education institution owns the academic activity?
- Which academic year is open?
- Which class group belongs to that year?
- Which canonical Person subject is enrolled?
- What is the enrolment's lifecycle and institutional student number?
- Which verified actor and tenant performed the operation?
- Which authorization, audit, idempotency, and tenant-isolation rules protect it?

## 2. Ownership decisions

| Concept | Owner | Rule |
|---|---|---|
| Person/Organization subject and global profile | Numou Identity | Education stores canonical subject references; it does not copy global profile/contact/address data. |
| Authenticated account, principal, tenant membership, authorization | Numou Security / Core Tenancy | Education consumes verified context and authorization decisions. |
| Institution's education-specific setup and lifecycle | Education | An education institution is not automatically a tenant or identical to its legal Organization subject. |
| Academic year, periods, class group, enrolment, guardian-of-learner relationship | Education | These are education-domain relationships and policies. |
| Employment and HR lifecycle | Numou Workforce | Educator employment remains outside Education. |
| Teaching assignment and class/subject allocation | Education | Academic responsibility is distinct from employment/position. |
| Invoices, payments, receivables, ledger | Numou Finance | Education may later define fee/service semantics, not financial execution. |
| Budget plans, allocations, commitments, balances | Numou Budget | Education references budget decisions only. |
| Evidence/document bytes and version lifecycle | Numou Document | Education stores document/version references only. |
| Notification routing, inbox, delivery | Numou Notification | Education emits intents through a verified contract; it does not deliver messages. |

## 3. Initial aggregate model

### 3.1 EducationInstitution

Represents an institution as an education-domain unit. It may reference an Identity Organization subject when a corresponding canonical organization exists, but it is not merely a renamed Identity profile.

Suggested fields:
- `institutionId` — Education-owned typed identifier.
- `tenantId` — typed platform tenant from verified host composition.
- `institutionCode` — institution-scoped code, unique within the tenant.
- `name` — education-facing name only if this is an authoritative education label; avoid duplicating full Organization profile.
- `organizationSubject` — optional canonical Organization reference.
- `status` — `DRAFT`, `ACTIVE`, `SUSPENDED`, `ARCHIVED`.
- `createdAt`, `updatedAt`, `version`.

Invariants:
- Tenant ownership is explicit and immutable through ordinary updates.
- Institution code is unique within the owning tenant.
- A suspended/archived institution cannot open a new academic year or enrol learners.
- Changes to the canonical Organization profile remain Identity-owned.

### 3.2 AcademicYear

Represents one institution's academic cycle, not a universal Gregorian-year assumption.

Suggested fields:
- `academicYearId`, `tenantId`, `institutionId`.
- `code` (e.g. institution-defined display code), `startsOn`, `endsOn`.
- `status`: `DRAFT`, `OPEN`, `CLOSED`.
- Optional timezone/calendar metadata only when a real requirement is confirmed.

Invariants:
- Start date precedes end date.
- No overlapping OPEN academic years for the same institution unless an explicitly approved calendar policy permits it.
- A closed year is immutable for normal enrolment/class creation; corrections use explicit audited workflows.
- Academic-year boundaries are institution-configurable; do not hardcode July–June or a universal semester model.

### 3.3 ClassGroup (rombel)

Represents a class grouping within one institution and academic year.

Suggested fields:
- `classGroupId`, `tenantId`, `institutionId`, `academicYearId`.
- `code`, `displayName`, `levelCode`.
- Optional `capacity`.
- `status`: `DRAFT`, `OPEN`, `CLOSED`.
- `version` for optimistic concurrency.

Invariants:
- Institution and academic year must belong to the same tenant and institution.
- Class group code is unique within its academic year.
- Enrolment is accepted only when the institution, year, and class group are in eligible states.
- If capacity is configured, concurrent enrolments must not exceed it. Use an atomic reservation/count update or equivalent database constraint/locking strategy; do not rely on a preflight count alone.

Do not add campus, building, room, seating, or timetable models to this first slice. Add a Campus context only when a verified operational lifecycle requires it.

### 3.4 LearnerEnrolment

Represents a learner's participation in one institution and academic year. It is not a global Student/Person aggregate.

Suggested fields:
- `enrolmentId`, `tenantId`, `institutionId`, `academicYearId`, `classGroupId`.
- `learnerSubject` — Identity `CanonicalSubjectReference` with type `person`.
- `studentNumber` — institution/academic-year-scoped identifier, not NIK and not an Identity identifier.
- `status`: `PENDING`, `ACTIVE`, `SUSPENDED`, `TRANSFERRED_OUT`, `COMPLETED`, `WITHDRAWN`.
- `effectiveFrom`, optional `effectiveTo`.
- `version`.

Invariants:
- Learner subject type must be `person`.
- Enrolment, institution, academic year, and class group must share tenant and institution ownership.
- A learner cannot have two ACTIVE enrolments in the same institution and academic year. Enforce this with a database uniqueness strategy that accounts for lifecycle state, not only an application pre-check.
- Student number uniqueness is scoped to the institution/year policy; it must not be assumed globally unique.
- Enrolment into a closed academic year or closed class group is rejected.
- Class-group transfer within the same academic year updates the existing enrolment with a transfer-history record; transfer to another institution closes the old enrolment and creates a new one.
- Completion/withdrawal is an explicit transition, never deletion of the enrolment record.

### 3.5 LearnerGuardianRelationship — first extension, not a prerequisite to initial enrolment

Represents an education-specific relationship between a learner and a canonical Person subject.

Suggested fields:
- `relationshipId`, `tenantId`, `institutionId`, `learnerSubject`, `guardianSubject`.
- `relationshipType` (configurable code; do not hardcode a complete legal taxonomy).
- `status`: `PENDING_VERIFICATION`, `ACTIVE`, `REVOKED`, `EXPIRED`.
- Effective dates and a reference to evidence in Document where required.
- A narrowly scoped consent/authority state only when the institution has a defined verification process.

Invariants:
- Learner and guardian are distinct canonical Person subjects unless a specific, audited exception is explicitly supported.
- Relationship status is not proof of legal custody or blanket permission to access every student record.
- Security authorization must evaluate the applicable relationship, purpose, record sensitivity, and any required consent/authority; Education supplies facts, Security makes the application access decision.
- Contact details remain Identity-owned. Education must not copy phone numbers, addresses, or unrelated profile data.
- Evidence files and immutable document versions remain Document-owned.

## 4. First command/use-case boundary

Implement application use cases around these operations:

1. `RegisterInstitution`
2. `ActivateInstitution`
3. `CreateAcademicYear`
4. `OpenAcademicYear`
5. `CreateClassGroup`
6. `OpenClassGroup`
7. `EnrolLearner`
8. `TransferLearnerWithinInstitution`
9. `CompleteEnrolment` / `WithdrawEnrolment`

Guardian relationship operations follow as a separate use-case increment:
- `ProposeLearnerGuardianRelationship`
- `VerifyLearnerGuardianRelationship`
- `RevokeLearnerGuardianRelationship`

Each command must:
- obtain tenant and actor from Security's verified execution context;
- authorize the action/resource through Security, including resource-level policy where required;
- validate cross-aggregate ownership using tenant/institution IDs, not object graph traversal;
- apply idempotency for retryable writes using a tenant-derived scope;
- persist state and outbox records atomically through the platform Unit of Work when event publication is required;
- produce stable application errors without exposing sensitive student details.

Queries must apply the same tenant and resource authorization rules. Hiding a button in a client is not authorization.

## 5. Event and audit policy

Keep domain events private by default. Candidate internal events include:
- `InstitutionRegistered`
- `InstitutionActivated`
- `AcademicYearOpened`
- `ClassGroupOpened`
- `LearnerEnrolled`
- `LearnerTransferred`
- `EnrolmentCompleted`

Publish a public `BusinessEvent` only when a real external consumer is identified. Candidate contract names (not yet approved): `education.learner.enrolled`, `education.learner.transferred`, `education.academic-year.opened`.

Public events must:
- use the Core event envelope and explicit major/minor contract version;
- carry verified tenant, stable actor/principal reference, correlation, causation, and event identity in metadata;
- avoid names, NIK, birth dates, contact details, guardian evidence, grades, and other student PII;
- expose opaque references and minimal facts only;
- be tested for schema compatibility and duplicate delivery.

Aggregate `AuditMeta` is basic created/updated metadata, not the complete audit trail. Sensitive reads and mutations require the platform audit capability and immutable access/change evidence once its public contract is verified.

## 6. Tenant and security model

- Tenant is a platform deployment boundary. It is not a synonym for school, foundation, campus, academic year, or class.
- Every tenant-owned Education aggregate carries the canonical `TenantId` and is accessed through tenant-scoped persistence.
- The active tenant/principal comes from Security's verified execution context; do not accept a tenant ID from a body/header as authority.
- An institution-to-tenant mapping is explicit. One tenant may operate multiple institutions; cross-tenant institution sharing is not assumed.
- Education resource types (institution, learner enrolment, class group, guardian relationship, official record) need explicit Security policy registration and resource-level checks.
- Guardian relationships, teacher assignments, and enrolment status are authorization facts, not self-granting roles.
- Background jobs and event consumers need an explicit trusted service execution identity and tenant scope; never reuse a previous request's context.

## 7. Module and deployment strategy

- Start with one bounded context: `school-management`.
- Keep domain, application, SPI, and adapter boundaries explicit in code and architecture tests. Do not split every aggregate into its own Maven module.
- Defer `school-core`. Introduce it only when at least two independent Education contexts demonstrably share stable education-specific contracts. Do not extract generic wrappers around Identity/Security/Core types.
- Keep LMS, Madrasah, and Pesantren independently composable extensions; none is a dependency of the base school-management slice.
- Defer an Education BOM until multiple published Education artifacts make version alignment useful.
- Prefer a modular monolith deployment first; keep external contracts and persistence ownership clean so later extraction is possible without premature microservices.

## 8. Minimum test plan

### Domain tests
- Every lifecycle transition and invalid transition.
- Tenant/institution/year/class ownership mismatch.
- Academic date-range and overlapping-year policy.
- Student-number uniqueness and duplicate active enrolment.
- Class capacity under concurrent enrolment.
- Transfer, completion, withdrawal, and immutable history.

### Application/contract tests
- Missing verified principal/tenant fails closed.
- Cross-tenant and unauthorized resource access denied.
- Guardian relationship does not imply broad student-record access.
- Idempotent retries return the recorded result; uncertain result persistence requires reconciliation.
- Repeated command/event delivery does not duplicate enrolment or side effects.
- Domain write and outbox append commit/rollback atomically.
- Public event payloads contain no student PII.

### Persistence/security tests
- Tenant-scoped repository cannot read/write another tenant's rows.
- PostgreSQL RLS is active and tenant setting is transaction-local.
- Unique constraints protect active enrolment and class capacity under race conditions.
- Audit records identify the verified actor and resource without logging sensitive payloads.

Use synthetic data only. Never put real student records or NIK in fixtures.

## 9. Decisions still requiring product/domain confirmation

1. Whether an Education Institution represents a school unit, legal organization, or a configurable combination; how multi-campus institutions are modeled.
2. The supported institution types and level/curriculum taxonomy for the first release.
3. Student-number generation/format policy and whether it is stable across academic years.
4. Academic-year/semester/calendar rules for each institution type.
5. Whether enrolment capacity is required in the first deployment.
6. Guardian verification, custody/authority evidence, consent, and record-access policy.
7. Whether one platform tenant may contain multiple independent institutions and what administrative roles span them.
8. External Dapodik/government integrations and required identifiers; do not add them until requirements and contracts are verified.

These are product/domain decisions. Keep the model configurable where legitimate variation is known, but do not build a generic rules engine before a real policy requires one.

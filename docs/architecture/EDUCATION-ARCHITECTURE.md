# Numou Education Architecture

**Status:** implemented module suite; architecture and production-readiness gaps remain under audit.

Numou Education is a composable education-domain capability suite for school information systems, learning management, madrasah and pesantren operations. It is not a replacement for Numou Identity, Security, Tenancy, Finance, Workforce, Document, Notification, or Access Control.

## 1. Implemented bounded contexts

- `school-core`: existing education value objects and identifiers. Keep this deliberately small; its current contents require a reuse and privacy review.
- `education-security`: shared application integration with Numou Security verified context, authorization SPI, and capability-owned resource type declarations. It is an integration module, not a second security system.
- `school-management`: school administration, students, teachers, classrooms, attendance, official academic records and report cards.
- `lms`: courses, lessons, course participation, assignments, submissions, quizzes and learning activity grading.
- `school-madrasah`: optional madrasah-specific profile and education capabilities.
- `school-pesantren`: optional santri, dormitory, halaqah, hafalan and leave-permit capabilities.
- `bom`: Education artifact version alignment.

See [MODULE-CATALOG.md](MODULE-CATALOG.md) for the artifact and layer inventory. The module list describes the current repository structure, not a guarantee that all adapters are production implementations.

## 2. Dependency direction

The intended dependency direction is inward:

- Domain depends on Foundation domain primitives and other stable domain contracts only.
- Application depends on its own domain and SPI ports, and on application-level platform contracts where required.
- SPI exposes the ports required by an owning context; adapters implement those ports.
- Adapters may depend on framework, persistence, messaging and external provider APIs.
- One bounded context must not depend on another context's internal classes or tables.
- Madrasah and Pesantren remain optional extensions. A basic SIS or LMS deployment must not pull them in transitively.

Avoid adding layers that have no responsibility. The Maven module split must correspond to real contracts and replaceable implementation boundaries.

## 3. Canonical ecosystem ownership

| Concern | Canonical owner | Education responsibility |
|---|---|---|
| Person/Organization subjects, profile and contact data | numou-identity | Reference canonical subject IDs; own education relationships and records |
| Authentication, principal, verified context and application authorization | numou-security | Consume verified context and authorize education resources |
| Tenant lifecycle, hierarchy and membership | Numou Core/Tenancy | Consume trusted tenant context; do not treat every school as a tenant |
| Physical campus/facility access | numou-access-control | Integrate door/access-point decisions only |
| Employment and HR lifecycle | numou-workforce | Reference workers; own academic teaching assignments only |
| Billing, invoices, receivables, payments, wallets and accounting | numou-finance | Own fee/service definitions and education references only |
| Budget planning, allocations, commitments and controls | numou-budget | Consume budget references and approval outcomes |
| Document identity, versions, scan state and storage | numou-document | Reference document/version IDs |
| Notification intent, inbox and delivery | numou-notification | Publish notification intents |
| AI and agent runtime | numou-ai and Andalus | Expose authorized domain APIs/tools; do not bypass policy |

Existing Education fee invoice/payment and santri wallet implementations conflict with the Finance ownership boundary. Preserve them during audit, but do not extend them; define migration, compatibility, and event/API contracts before moving financial ownership.

## 4. Identity, principal, tenant and authorization

These concepts are distinct:

- An Identity subject is a canonical Person or Organization reference, not proof of authentication.
- A Security principal represents authenticated execution identity.
- Tenant lifecycle and membership belong to Core/Tenancy.
- Security evaluates access using verified principal and tenant context, resource, action and policy.
- Education owns enrolment, guardian relationships, teaching assignments and academic participation facts. These facts may inform policy but do not themselves grant broad access.

Application commands must not treat caller-supplied tenant IDs or actor IDs as trusted context. Resolve tenant and principal from the verified Security execution context at the application boundary. The shared `EducationAuthorizationGuard` obtains `VerifiedPrincipalContext`, compares any command tenant assertion to the verified tenant, and calls `AuthorizationServicePort` using only the verified principal and tenant. Education registers stable kebab-case resource types through Security's `ResourceTypeDefinitionProvider`; collection access is declared scope-required. Parent scope (such as the school ID when creating a course or madrasah profile) is passed as policy context, not identity evidence. Enforce resource authorization and tenant-scoped repository predicates independently. Missing context, denial, or policy/evaluator failure must fail closed for protected operations. The guard is currently wired into four creation handlers only; all remaining handlers and queries must be migrated before production exposure.

Physical campus access is separate from application authorization: opening a door does not authorize access to student records.

## 5. Education data and privacy

Student and guardian records may contain information about children and other sensitive personal data.

- Minimize NIK, birth details, religion, addresses, guardian details and other sensitive attributes.
- Store NIK only for a documented purpose and approved handling policy; do not make it a generic required identifier.
- Do not expose raw sensitive identifiers through `toString()`, logs, exception messages, telemetry, or generated representations.
- Use canonical Identity subject references for people where the Identity contract is available; retain only education-specific attributes and relationships in Education.
- Define purpose, authority, retention, correction, deletion/export, and access-audit workflows before production use.
- Use synthetic data in tests and demos.

This is architecture guidance, not a legal compliance determination.

## 6. Domain-specific distinctions

- LMS activity grades are distinct from official academic results and report-card publication.
- A school, foundation, campus, district, and tenant are not interchangeable concepts.
- Madrasah-specific curriculum and religious-practice records require explicit purpose, access and retention rules.
- Pesantren residential operations are distinct from generic school classroom membership.
- Guardian relationships, teaching assignments and enrolment status are education facts, not automatic Security permissions.

## 7. Integration and reliability

- Use versioned public contracts for synchronous integration and versioned business events for asynchronous consumers.
- Keep domain events private unless a real cross-context consumer requires a public event.
- Use transactional outbox when publication must be atomic with persistence.
- Make command handling idempotent where retries can create duplicate enrolments, attendance, submissions, grades or financial side effects.
- Enforce concurrency at the persistence boundary for unique enrolment, classroom capacity and financial operations; in-memory checks alone are not sufficient.
- Audit sensitive reads and writes; Foundation created/updated metadata is not a substitute for a security audit trail.
- Keep external SIS/LMS, government reporting and AI integrations behind adapters.

## 8. Build, packaging and deployment

The root Maven reactor currently includes `school-core`, `education-security`, `school-management`, `lms`, `school-madrasah`, `school-pesantren`, and `bom`. The root POM inherits `numou-framework` through a relative path into a sibling Core checkout. Verify both the intended workspace build and a clean-room build before claiming the repository is independently buildable.

The presence of a BOM or POM does not prove that artifacts are published or resolvable. Keep domain/application modules framework-free and add runtime-specific dependencies only to adapters or deployment modules.

Current deployment profiles should be assembled from the required contexts and adapters: SIS, LMS, madrasah, pesantren, or a combined institutional deployment. Optional extensions must remain optional.

## 9. Open production gates

- Verified Security principal/tenant context and resource authorization in application command paths.
- Finance ownership and migration for fee invoices, payments and santri wallet state.
- Durable persistence, transaction boundaries, optimistic locking and tenant isolation.
- Privacy-safe handling of NIK and personal/guardian attributes.
- Public event/outbox integration and idempotent command execution.
- Clean-room Maven resolution, reproducible CI, integration tests and migration tests.
- Module catalog and deployment composition evidence.

See [IMPLEMENTATION-AUDIT.md](IMPLEMENTATION-AUDIT.md) for source-level findings and [ROADMAP.md](../roadmap/ROADMAP.md) for sequencing.

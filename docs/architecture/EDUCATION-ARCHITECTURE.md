# Numou Education Architecture

**Status:** proposed foundation; implementation has not yet been audited or established.

## 1. Purpose

Numou Education provides reusable education-domain capabilities for Indonesian education providers and adjacent learning organizations. It should support composable deployments: a school information system, an LMS, a madrasah deployment, a pesantren deployment, or a combined platform.

This is a domain capability suite within Numou. It is not a generic identity provider, HR platform, accounting system, document-management platform, notification gateway, or authorization engine.

The first implementation target is a modular Java platform aligned with the Numou platform baseline. Runtime and framework versions must be reconciled with the actual Numou BOM; do not create a competing version catalog.

## 2. Principles

- Bounded contexts own their models, invariants, use cases, and persistence.
- Cross-context integration uses public APIs, SPI, and versioned events, never another context's tables or internal classes.
- Modules are composable; optional extensions do not become mandatory dependencies.
- The shared kernel stays small and contains only stable education-specific concepts.
- National, institutional, curriculum, assessment, and religious-education rules remain with their owning contexts.
- Support idempotency, synchronization, conflict handling, and audit trails where the use case requires them.
- Minimize personal data and design for scoped access, traceability, and child safety.
- Keep infrastructure adapters replaceable; do not couple domain models to one vendor, LMS engine, or AI provider.

## 3. Proposed bounded contexts

This is a target ownership map, not a claim that these modules already exist in code.

### 3.1 Education shared kernel — school-core

Own only stable education-specific concepts and cross-context contracts, for example:
- Education level / jenjang and education-specific classification references.
- Academic year and semester value objects, if semantics are shared by multiple contexts.
- Typed education identifiers/references such as NISN, NPSN, NUPTK, and NSM, with justified validation and normalization.
- Stable education contract primitives and IDs.

Do not make this a dumping ground for student, teacher, school, course, gradebook, attendance, or religious-program entities. Do not store a general-purpose person profile here.

NIK is sensitive personal data, not a convenience identifier. Do not require it for every student or educator workflow; avoid storing it unless a documented purpose and approved data-handling policy require it.

### 3.2 School information system — school-management

Own education administration:
- School/institution education profile and education-specific identifiers.
- Student and educator participation records and education roles.
- Academic cohort/class grouping (rombel), class membership, and class assignment.
- Academic calendar configuration, attendance, and academic-period administration.
- Official student academic records and report-card (rapor) publication workflow.

Reference people and organizations from shared Numou services where available. Own education-specific relationships and lifecycle, not global person, contact, credential, or employment records.

### 3.3 Learning management — lms

Own learning delivery and participation:
- Courses, modules, lessons, learning resources, and course enrolment.
- Learning activities, assignments, submissions, feedback, and progress.
- Formative assessment and activity-level grading tied to LMS work.
- Learning content lifecycle and course delivery rules.

Do not make LMS the authoritative owner of student identity, school enrolment, official report cards, or institution-wide attendance. Consume those references through contracts.

### 3.4 Madrasah extension — school-madrasah

Own madrasah-specific profile and education capabilities, such as NSM-related profile data, PAI curriculum extensions, and madrasah-specific academic configuration.

Depend on public education contracts, not school-management persistence. Religious-practice records require explicit purpose, authority, access, and retention rules; do not assume every deployment needs daily ibadah tracking.

### 3.5 Pesantren extension — school-pesantren

Own pesantren-specific capabilities such as santri participation, asrama/boarding allocation, halaqah, hafalan progression, and leave-permit workflows.

Keep residential operations distinct from generic school class grouping. Integrate with school-management or LMS only through contracts.

### 3.6 Assessment boundary

Preserve the distinction implied by the initial module map:
- LMS owns grading and feedback for learning activities it delivers.
- School-management owns official academic-period records and report-card publication.
- A separate assessment/examination context is justified only if reusable exam authoring, scheduling, proctoring, item banks, scoring, moderation, or cross-LMS workflows have a distinct lifecycle and owner.

Do not duplicate gradebooks or create an assessment module merely to mirror LMS functionality.

## 4. Cross-Numou ownership

| Concern | Canonical owner | Education responsibility |
|---|---|---|
| Person, contact, identity profile | numou-identity | Reference person IDs; own education roles, affiliations, and education identifiers |
| Authentication and authorization | numou-access-control / platform security | Declare education resources/actions and provide institution/class/learner context |
| Employment and HR lifecycle | numou-workforce | Reference staff; own teaching assignment and academic role only |
| Money, billing, payment, accounting, subscription | numou-finance | Publish education service/fee references and consume billing outcomes; no parallel ledger |
| Budget planning and control | numou-budget | Consume budget references and approval outcomes only |
| Documents and file lifecycle | numou-document | Reference document IDs |
| Notification delivery | numou-notification | Publish notification intents; do not own delivery infrastructure |
| Audit/history | Numou history/audit capabilities | Emit domain facts and access context |
| AI and agent runtime | numou-ai and Andalus | Expose authorized tools/contracts; never bypass domain authorization or approval |

This proposal must be checked against actual sibling repository contracts before implementation.

## 5. Tenant, institution, and authorization model

Do not equate a tenant with a school, campus, foundation, district, or government authority without confirming Numou's tenant model.

Use canonical Numou tenant and organization contracts. Model education hierarchy (foundation/group, institution, campus, unit, academic cohort, class) as education relationships, not as a replacement tenant system.

Tenant context must be trusted and propagated through requests, events, and persisted records. Authorization must consider platform membership and education relationships (institution, campus, class, role, learner/guardian relationship, and permitted purpose). Never trust tenant or role identifiers supplied only by a client.

Guardian access is relationship-based and scoped, revocable, and auditable; it is not a broad student-record permission.

## 6. Data protection and child safety

Student records may concern children and contain sensitive educational and family information. Before production use:
- Define data classification, purpose, lawful basis/authority, retention, deletion, export, and correction workflows with qualified local review.
- Minimize NIK, addresses, health/disability information, family details, biometrics, and other sensitive fields.
- Keep secrets and personal data out of logs, telemetry labels, fixtures, samples, and public documentation.
- Enforce least privilege, institution and relationship scoping, field-level protections where needed, and audit trails for sensitive reads/writes.
- Treat guardian authority and student safeguarding as explicit workflows where applicable.
- Use synthetic data in tests and demos. Document external processors and AI providers before student data leaves the deployment boundary.

This is architecture guidance, not a legal compliance determination.

## 7. Integration patterns

- Synchronous commands/queries use versioned public application contracts.
- Asynchronous integration uses versioned events with event identity, tenant context, schema evolution, and explicit ownership.
- Use a transactional outbox when event publication must be atomic with persistence and the selected architecture supports it.
- Consumers are idempotent; retries and duplicate delivery must not create duplicate enrolments, attendance, submissions, grades, or payments.
- Use orchestration only for genuine multi-step lifecycles; avoid distributed transactions and hidden shared databases.
- Keep external SIS/LMS, government reporting, and AI integrations behind adapters.

## 8. Module structure and catalog

The proposed Numou convention is:
- domain: entities, value objects, invariants, domain services, domain events.
- spi: public ports and contracts for other modules/adapters.
- application: use cases, authorization orchestration, transaction boundaries.
- adapter: persistence, messaging, external APIs, framework-specific integration.

Do not create empty layers just to satisfy a template. A module may omit a layer without a real responsibility. Avoid both a god module and thin modules that only rename another API.

Every implemented module must be registered in a catalog with owner, purpose, public contracts, consumers, persistence, dependencies, optionality, and deployment profile.

## 9. Deployment profiles

1. **School SIS:** school-management plus required shared contracts and platform services.
2. **LMS:** lms plus identity/access contracts; school-management integration is optional when standalone course delivery is valid.
3. **Madrasah:** school-management plus school-madrasah.
4. **Pesantren:** school-pesantren with only the school-management/LMS integrations actually required.
5. **Combined institution:** selected SIS, LMS, and optional extensions.
6. **Demo/test:** synthetic data and replaceable local adapters; no production secrets or real student records.

Profiles compose modules and adapters; they are not forks of domain logic.

## 10. Decisions still open

Do not silently assume:
- Parent Maven/BOM structure and exact Quarkus 4.x version.
- Whether school-management is required for standalone LMS.
- Canonical organization hierarchy and tenant propagation contract.
- Official assessment/examination scope beyond LMS activity grading.
- Government reporting/import-export boundaries and supported standards.
- Retention, guardian authority, consent, and production privacy controls.
- Whether pesantren residential operations need additional standalone boundaries.

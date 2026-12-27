<<<<<<< HEAD
# Education suite architecture

Follows [DOMAIN-CAPABILITY-MATRIX](DOMAIN-CAPABILITY-MATRIX.md): a neutral core with extensions that depend inward.

```
            numou-education-core  (shared kernel, ids, value objects)
             /        |         \
  school-management  lms    (no dependency between them)
             \
   school-madrasah   school-pesantren   <- extensions, reference school/student by id only
```

## Rules
1. Contexts depend on `numou-education-core` and the foundation, never on each other's aggregates.
2. Madrasah and pesantren attach to general-school concepts through `SchoolId`/`StudentId`/`TeacherId`.
3. A pesantren may run without a formal school; a madrasah profile always points to a school.
4. Policies that vary per school (score bands/KKM, curriculum) are data, not constants.
5. Finalized records (report cards, locked attendance, graded submissions) are historical facts.

## Indonesian specifics
NISN/NPSN/NIK/NUPTK/NSM identifiers, jenjang and grade ranges, July-start academic year with ganjil/genap semesters,
rapor knowledge/skill scores, hadir/sakit/izin/alpa attendance, PAI subject group, mukim/kalong santri,
setoran/muraja'ah hafalan, sorogan/bandongan study methods.

## Integration points (not yet built)
Fee billing (SPP) should use the finance module; notifications to wali via `numou-communication`;
identities and roles via identity/security; timetable via the scheduling context (rooms and teachers as resources).
=======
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
| Canonical Person/Organization subjects and identity-owned profile/contact/address data | numou-identity | Store education-specific relationships and reference canonical subject IDs |
| Authentication, Security principals, credentials, verified request context, application authorization and security audit | numou-security | Use verified principal/tenant context; register Education resource types and enforce resource-level policies |
| Tenant lifecycle, membership, hierarchy, and trusted tenant context | Numou Core/Tenancy in andalus-ai/numu | Consume canonical tenant context; never model a school as a new tenant system |
| Physical spaces, access points, credentials, controllers, and physical access decisions | numou-access-control | Integrate only for physical campus/facility access workflows |
| Employment and HR lifecycle | numou-workforce | Reference canonical workers; own teaching assignment and academic responsibility only |
| Money, billing, payment, accounting, subscription finance | numou-finance | Publish education service/fee references and consume billing outcomes; no parallel ledger |
| Budget planning, allocation, commitment, control, and balances | numou-budget | Consume budget references and approval/commitment outcomes only |
| Document identity, immutable versions, scan state, and storage lifecycle | numou-document | Reference document/version IDs; do not store document bytes or reimplement scan lifecycle |
| Notification intent, inbox, routing, and delivery | numou-notification | Publish notification intents; do not own delivery or inbox infrastructure |
| Audit/history | Numou history/audit capabilities | Emit domain facts and access context |
| AI and agent runtime | numou-ai and Andalus | Expose authorized tools/contracts; never bypass domain authorization or approval |

See [ECOSYSTEM-INTEGRATION-AUDIT.md](ECOSYSTEM-INTEGRATION-AUDIT.md) for source-backed repository findings and caveats, and [CONTRACT-DEPENDENCY-MAP.md](CONTRACT-DEPENDENCY-MAP.md) for candidate artifacts and verification gates.

## 5. Identity, principal, tenant, and authorization model

These concepts must remain distinct:

- **Identity subject:** canonical Person or Organization reference owned by Identity. It is not automatically an authenticated account.
- **Security principal:** authenticated execution identity and principal lifecycle owned by Security. A principal is not interchangeable with an Identity subject; any association must use the explicit Security-owned binding contract.
- **Tenant:** tenant lifecycle, hierarchy, membership, and trusted tenant context owned by Core/Tenancy.
- **Authorization:** Security evaluates the verified principal, trusted tenant context, resource, action, and relevant policy context. Tenant membership is not an application role or permission.
- **Education relationship:** Education owns student enrolment, guardian-to-learner relationships where appropriate, teacher/class/course participation, and institution-specific academic roles. These facts can inform authorization but do not replace Security policy evaluation.

Education adapters must obtain verified execution context through Security contracts and trusted tenant context through Core/Tenancy. Never trust tenant IDs, principal IDs, roles, guardian relationships, or resource ownership supplied only by a request body or header.

Security resource authorization must be applied to protected resource instances and collection queries. Register Education resource types through the trusted Security provider contract; ensure tenant-scoped repository predicates independently constrain returned rows. Missing resource evaluators or policy infrastructure must fail closed for protected instance operations.

Physical Access Control is separate. A campus door-access decision does not imply permission to view a student's records, and application authorization does not itself actuate a physical door.

Do not equate a tenant with a school, campus, foundation, district, or government authority without confirming the canonical organization model. Model education hierarchy (foundation/group, institution, campus, unit, academic cohort, class) as education relationships or references, not as a replacement tenant system.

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

## 8. Build and packaging alignment

The Core Maven policy distinguishes the shared `numou-parent`, the platform composition/version catalog `numou-bom`, and optional capability-specific BOMs. Education must inherit the canonical parent and import only the BOMs it needs; managed artifacts must not become automatic runtime dependencies.

Current sibling repositories document Java 21 and Quarkus 4.0.2 as the platform baseline. Keep domain/application modules framework-free and add Quarkus only to adapters/runtime modules when required. Verify clean-room dependency resolution and actual package publication before claiming an independent build. Do not copy legacy relative-parent configurations from extracted repositories.

## 9. Module structure and catalog

The proposed Numou convention is:
- domain: entities, value objects, invariants, domain services, domain events.
- spi: public ports and contracts for other modules/adapters.
- application: use cases, authorization orchestration, transaction boundaries.
- adapter: persistence, messaging, external APIs, framework-specific integration.

Do not create empty layers just to satisfy a template. A module may omit a layer without a real responsibility. Avoid both a god module and thin modules that only rename another API.

Every implemented module must be registered in a catalog with owner, purpose, public contracts, consumers, persistence, dependencies, optionality, and deployment profile.

## 10. Deployment profiles

1. **School SIS:** school-management plus required shared contracts and platform services.
2. **LMS:** lms plus identity/security/tenant contracts; school-management integration is optional when standalone course delivery is valid.
3. **Madrasah:** school-management plus school-madrasah.
4. **Pesantren:** school-pesantren with only the school-management/LMS integrations actually required.
5. **Combined institution:** selected SIS, LMS, and optional extensions.
6. **Demo/test:** synthetic data and replaceable local adapters; no production secrets or real student records.

Profiles compose modules and adapters; they are not forks of domain logic.

## 11. Decisions still open

Do not silently assume:
- Exact parent/BOM artifact versions available from the package registry at implementation time.
- Whether school-management is required for standalone LMS.
- Canonical organization hierarchy and tenant-to-institution mapping.
- Official assessment/examination scope beyond LMS activity grading.
- Government reporting/import-export boundaries and supported standards.
- Retention, guardian authority, consent, and production privacy controls.
- Whether pesantren residential operations need additional standalone boundaries.
>>>>>>> e74c64b00985d7504a167b02158bd0bed924801b

# Numou Education

Numou Education is the education-domain capability suite in the Numou ecosystem. It supports composable Indonesian education deployments: school information systems (SIS), learning management (LMS), madrasah extensions, pesantren extensions, and combined institutional platforms.

**Repository status:** implementation code, Maven module descriptors, and unit tests are present. Production readiness is not yet established: adapters are predominantly in-memory, database migrations and GitHub Actions workflows are absent from the inspected tree, Security enforcement is wired into 18 command handlers, but remaining SIS fee and Madrasah/Pesantren commands and query/read paths still need review, and Finance integration remains to be completed.

## Implemented module map

| Module | Maven artifact family | Responsibility |
|---|---|---|
| `school-core` | `numou-education-core` | Shared education value objects and identifiers. Its actual shared-kernel scope needs review against the rule that only stable concepts shared by multiple contexts belong here. |
| `education-security` | `numou-education-security-application` | Shared application-layer integration with Numou Security's verified principal/tenant context and authorization SPI. Used by the initial secured creation use cases, expanded SIS timetable/student/classroom workflows, and LMS command slice; remaining SIS fee and Madrasah/Pesantren workflows and query/read paths still need review. |
| `school-management` | `numou-school-*` | SIS: school, student, teacher, classroom, attendance, report-card and related school administration capabilities. |
| `lms` | `numou-lms-*` | Courses, lessons, course enrolment, assignments, submissions, quizzes and learning activity grading. |
| `school-madrasah` | `numou-madrasah-*` | Optional madrasah profile and curriculum/practice extensions. |
| `school-pesantren` | `numou-pesantren-*` | Optional santri, dormitory, halaqah, hafalan, leave-permit and related pesantren capabilities. |
| `bom` | `numou-education-bom` | Education artifact version alignment. |

See [Module Catalog](docs/architecture/MODULE-CATALOG.md) for module ownership, artifact structure, optionality, and current implementation notes. See [Implementation Audit](docs/architecture/IMPLEMENTATION-AUDIT.md) for source-backed risks and next gates.

## Ownership boundaries

Numou Education must reuse canonical Numou capabilities rather than recreate them:

- Identity subjects and profiles: numou-identity.
- Authentication, principals, verified execution context, and application authorization: numou-security.
- Tenant lifecycle: Numou Core/Tenancy in andalus-ai/numu; Security supplies verified principal + tenant execution context.
- Physical campus access control only: numou-access-control.
- Employment and HR: numou-workforce.
- Billing, payments, receivables, accounting and wallets: numou-finance.
- Budget planning and control: numou-budget.
- Document identity, versions, scanning and storage: numou-document.
- Notification inbox and delivery: numou-notification.
- AI and agent runtime: numou-ai and Andalus.

Education owns education-specific relationships, workflows, and records. It must not own a parallel identity profile, security principal/authentication system, tenant engine, finance ledger, payment state machine, budget balance, HR lifecycle, document store, or notification delivery platform.

## Architecture and contributor guidance

- [Agent guide](AGENTS.md)
- [Education architecture](docs/architecture/EDUCATION-ARCHITECTURE.md)
- [Module catalog](docs/architecture/MODULE-CATALOG.md)
- [Implementation audit](docs/architecture/IMPLEMENTATION-AUDIT.md)
- [Capability ownership matrix](docs/architecture/BOUNDARY-OWNERSHIP.md)
- [Ecosystem integration audit](docs/architecture/ECOSYSTEM-INTEGRATION-AUDIT.md)
- [Candidate contract dependency map](docs/architecture/CONTRACT-DEPENDENCY-MAP.md)
- [Contract verification status](docs/architecture/CONTRACT-VERIFICATION-STATUS.md)
- [Core/Foundation cross-cutting audit](docs/architecture/CORE-FOUNDATION-CROSSCUTTING-AUDIT.md)
- [Implementation roadmap](docs/roadmap/ROADMAP.md)

## Important domain boundaries

- LMS activity grades are distinct from official academic results and report-card publication.
- Madrasah and Pesantren are optional extensions, not dependencies of a basic SIS or LMS deployment.
- NIK and student/guardian records require data minimization, scoped access, retention, and audit controls. Use synthetic data in tests and demos.
- A canonical Identity subject is not automatically a Security principal.
- A school, campus, foundation, or class is not automatically a tenant.
- Guardian relationships, teaching assignments, and enrolment status are education facts, not automatic application permissions.
- Application authorization belongs to Security. Physical Access Control is a separate campus-door/facility concern.
- Fee definitions and education service references may belong to Education; invoice, receivable, payment, wallet, and ledger state belong to Finance.

## Implementation approach

Preserve the existing implementation while auditing it against the documented ecosystem boundaries. Prioritize completing verified Security/tenant enforcement across every handler, Finance ownership, durable persistence and concurrency, privacy-safe identifiers, reproducible builds, and executable CI before expanding features. Do not remove existing APIs or data models until migration and compatibility decisions are documented.

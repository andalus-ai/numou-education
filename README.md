# Numou Education

Numou Education is the education-domain capability suite in the Numou ecosystem. It is intended to support composable Indonesian education deployments: school information systems (SIS), learning management (LMS), madrasah extensions, pesantren extensions, and combined institutional platforms.

**Repository status:** architecture and repository foundation are being established. The module names below are proposed boundaries, not a claim that implementation modules or a build currently exist.

## Proposed bounded contexts

| Proposed module | Artifact prefix | Responsibility |
|---|---|---|
| school-core | numou-education-core | Small education shared kernel: stable education concepts, typed identifiers, and public contracts |
| school-management | numou-school-* | SIS: institution profile, student/educator participation, rombel, academic calendar, attendance, official academic records, rapor |
| lms | numou-lms-* | Courses, lessons, learning resources, enrolment, assignments, submissions, feedback, learning progress, activity-level grading |
| school-madrasah | numou-madrasah-* | Optional madrasah profile and curriculum extensions |
| school-pesantren | numou-pesantren-* | Optional santri, asrama, halaqah, hafalan, and leave-permit capabilities |
| bom | numou-education-bom | Version alignment, only if required by the actual Numou build structure |

## Ownership boundaries

Numou Education must reuse canonical Numou capabilities rather than recreate them:

- Identity subjects and profiles: numou-identity.
- Authentication, principals, and application authorization: numou-security.
- Tenant lifecycle, membership, and trusted tenant context: Numou Core/Tenancy in andalus-ai/numu.
- Physical campus access control only: numou-access-control.
- Employment and HR: numou-workforce.
- Billing, payments, and accounting: numou-finance.
- Budget planning and control: numou-budget.
- Document identity, versions, scanning, and storage integration: numou-document.
- Notification inbox and delivery: numou-notification.
- AI and agent runtime: numou-ai and Andalus.

Education owns education-specific relationships, workflows, and records. It must not own a parallel identity profile, security principal/authentication system, tenant engine, finance ledger, budget balance, HR lifecycle, document store, or notification delivery platform.

## Architecture and contributor guidance

- [Agent guide](AGENTS.md)
- [Education architecture](docs/architecture/EDUCATION-ARCHITECTURE.md)
- [Capability ownership matrix](docs/architecture/BOUNDARY-OWNERSHIP.md)
- [Ecosystem integration audit](docs/architecture/ECOSYSTEM-INTEGRATION-AUDIT.md)
- [Candidate contract dependency map](docs/architecture/CONTRACT-DEPENDENCY-MAP.md)
- [Implementation roadmap](docs/roadmap/ROADMAP.md)

## Important domain boundaries

- LMS activity grades are distinct from official academic results and report-card publication.
- Madrasah and Pesantren are optional extensions, not dependencies of a basic SIS or LMS.
- NIK and student/guardian records require data minimization, scoped access, retention, and audit controls. Use synthetic data in tests and demos.
- A canonical Identity subject is not automatically a Security principal.
- A school, campus, foundation, or class is not automatically a tenant. Tenant context comes from Core/Tenancy.
- Application authorization belongs to Security. Physical Access Control is a separate campus-door/facility concern.

## Implementation approach

Start with an evidence-based audit of sibling Numou contracts and the build baseline. Then establish a reproducible build and module catalog before implementing one complete, tested school-management vertical slice. Avoid creating empty modules or speculative abstractions.

See the roadmap for exit criteria and unresolved decisions.

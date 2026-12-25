# Education Capability Ownership

**Status:** proposed baseline. Verify against sibling Numou repositories before implementation.

| Capability | Owner | Education may |
|---|---|---|
| Person profile, contact, identity lifecycle | numou-identity | Reference person IDs; maintain education affiliations/roles |
| Login, credentials, sessions | Platform identity/security | Consume authenticated principal and trusted tenant context |
| Authorization policies and grants | numou-access-control / platform security | Supply education resource/action and relationship context |
| School profile and school identifiers | school-management | Own education-specific school data |
| Student enrolment and class membership | school-management | Own education lifecycle and history |
| Educator employment and HR | numou-workforce | Reference staff; own teaching/academic assignments |
| Academic calendar and attendance | school-management | Own academic-period and attendance records |
| Courses, lessons, submissions, learning progress | lms | Own learning delivery lifecycle |
| LMS activity grading and feedback | lms | Own activity-level results |
| Official academic records and report cards | school-management | Own official results and publication |
| Reusable examination engine / item bank | Undecided | Integrate through contracts if a distinct context is justified |
| Madrasah curriculum extensions | school-madrasah | Own madrasah-specific policy and records |
| Santri, asrama, halaqah, hafalan, leave permits | school-pesantren | Own pesantren-specific lifecycle |
| Documents and file storage | numou-document | Reference document IDs and permitted metadata |
| Billing, payments, receivables, accounting | numou-finance | Publish education fee/service references; consume payment status |
| Budget planning, allocation, control | numou-budget | Consume budget references and approval outcomes |
| Staff scheduling/employment lifecycle | numou-workforce | Consume workforce references; own academic timetable/teaching assignment only |
| Notification delivery | numou-notification | Publish notification intents |
| Audit/history infrastructure | Numou history/audit capability | Emit education domain facts and audit context |
| AI inference, agents, orchestration | numou-ai / Andalus | Expose authorized tools and domain APIs |

## Boundary rules

1. No duplicate source of truth. Education references canonical identity, finance, workforce, document, and notification records.
2. Domain ownership is not UI ownership. Education can provide education-specific experiences while invoking canonical services.
3. Cache only when needed, with explicit freshness and reconciliation rules.
4. No cross-module table access. Integrate through public contracts or versioned events.
5. A new module needs a distinct lifecycle, invariants, persistence ownership, and independently useful contract.
6. Do not generalize early. Keep school, madrasah, and pesantren policy in their contexts until a stable shared invariant is demonstrated.
7. Madrasah and pesantren extensions must not be transitive requirements of a basic SIS or LMS deployment.
8. Money and budgets stay canonical. No education-owned wallet, ledger, receivable, payment state machine, or budget balance.
9. Authorization is relationship-aware. Guardian, teacher, school administrator, and platform operator must not inherit the same access merely by sharing a tenant.
10. AI is a client of domain contracts. Model output cannot bypass validation, authorization, audit, or approval workflows.

## Evidence required before adding a capability

A module proposal must state:
- Lifecycle and invariants it owns.
- Why an existing Numou module cannot own it.
- Public contracts and consumers.
- Persistence and tenant ownership.
- Data classification and authorization model.
- Idempotency, event, and audit behavior where applicable.
- Tests proving the boundary and preventing duplicate ownership.

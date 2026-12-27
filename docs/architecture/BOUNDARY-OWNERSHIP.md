# Education Capability Ownership

**Status:** source-backed proposed ownership baseline. See [Ecosystem Integration Audit](ECOSYSTEM-INTEGRATION-AUDIT.md) for evidence and caveats.

| Capability | Canonical owner | Education may |
|---|---|---|
| Canonical Person/Organization subjects and identity profile/contact/address | numou-identity | Reference subject IDs; own education affiliations and participation |
| Authentication principals, credentials, sessions, verified execution context | numou-security | Consume verified principal context; never create credentials or principals |
| Application authorization, RBAC/ABAC, resource/action policy | numou-security | Register Education resource types and supply trusted relationship/resource context |
| Tenant lifecycle, hierarchy, membership, tenant context | Numou Core/Tenancy in andalus-ai/numu | Consume trusted tenant context and canonical tenant references |
| Physical campus/facility access control | numou-access-control | Integrate door/access-point decisions only; not application authorization |
| School profile and education identifiers | school-management | Own education-specific school data |
| Student enrolment and class membership | school-management | Own education lifecycle and history |
| Educator employment and HR | numou-workforce | Reference workers; own teaching assignments and academic responsibilities |
| Academic calendar and attendance | school-management | Own academic-period and attendance records |
| Courses, lessons, submissions, learning progress | lms | Own learning delivery lifecycle |
| LMS activity grading and feedback | lms | Own activity-level results |
| Official academic records and report cards | school-management | Own official results and publication |
| Reusable examination engine / item bank | Undecided | Integrate through contracts if a distinct context is justified |
| Madrasah curriculum extensions | school-madrasah | Own madrasah-specific policy and records |
| Santri, asrama, halaqah, hafalan, leave permits | school-pesantren | Own pesantren-specific lifecycle |
| Document identity, versions, scan state, storage | numou-document | Reference document/version IDs; do not own binary storage or scan lifecycle |
| Billing, payments, receivables, accounting | numou-finance | Publish education fee/service references; consume financial outcomes |
| Budget planning, allocations, commitments, controls, balances | numou-budget | Consume budget references and approval/commitment outcomes |
| Notification intent, inbox, routing, delivery | numou-notification | Publish notification intents and consume inbox/delivery contracts |
| AI inference, agents, orchestration | numou-ai / Andalus | Expose authorized tools and domain APIs |

## Boundary rules

1. No duplicate source of truth. Education references canonical identity, security, tenant, finance, workforce, document, and notification records.
2. Domain ownership is not UI ownership. Education can provide education-specific experiences while invoking canonical services.
3. Cache only when needed, with explicit freshness and reconciliation rules.
4. No cross-module table access. Integrate through public contracts or versioned events.
5. A new module needs a distinct lifecycle, invariants, persistence ownership, and independently useful contract.
6. Do not generalize early. Keep school, madrasah, and pesantren policy in their contexts until a stable shared invariant is demonstrated.
7. Madrasah and pesantren extensions must not be transitive requirements of a basic SIS or LMS deployment.
8. Money and budgets stay canonical. No education-owned wallet, ledger, receivable, payment state machine, budget plan, allocation, or budget balance.
9. Authorization is relationship-aware and evaluated by Security. Guardian, teacher, school administrator, and platform operator must not inherit the same access merely by sharing a tenant.
10. Physical access control is not application authorization.
11. AI is a client of domain contracts. Model output cannot bypass validation, authorization, audit, or approval workflows.

## Evidence required before adding a capability

A module proposal must state:
- Lifecycle and invariants it owns.
- Why an existing Numou module cannot own it.
- Public contracts and consumers.
- Persistence and tenant ownership.
- Data classification and authorization model.
- Idempotency, event, and audit behavior where applicable.
- Tests proving the boundary and preventing duplicate ownership.

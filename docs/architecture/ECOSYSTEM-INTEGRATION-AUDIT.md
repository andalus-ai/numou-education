# Numou Education — Ecosystem Integration Audit

**Milestone:** M0.2  
**Status:** source-backed initial audit; contract-level integration still requires inspection of the exact public artifacts and consumer APIs.  
**Audited:** 2026-12-26

This document records repository evidence found during the initial sibling-repository audit. A README or repository declaration establishes intended ownership, not production completeness or a guarantee that a consumer artifact is currently published.

## 1. Confirmed ownership and integration direction

| Capability | Canonical repository | Evidence-backed ownership | Education integration rule |
|---|---|---|---|
| Core/Foundation and Tenancy | `andalus-ai/numu` | Shared primitives, Money, tenant lifecycle, hierarchy, membership, trusted tenant context, runtime/platform contracts | Reuse canonical IDs, event/reliability and tenant contracts. Never create a school-specific tenant engine or duplicate Money. |
| Identity | `numou-identity` | Canonical Person/Organization subjects and identity-owned profile/contact/address/external identity data; publishes subject references | Store education relationships against canonical subject references. Do not duplicate people, contact books, addresses, credentials, or global profiles. |
| Authentication and application authorization | `numou-security` | Authentication, credentials, principals, verified execution context, contextual RBAC/ABAC, resource/action policy evaluation, security audit, Vault | Protect Education commands and queries through Security contracts. Register Education resource types and require instance/resource-scope evaluation for protected records. Fail closed. |
| Physical access control | `numou-access-control` | Physical spaces, access points, physical credentials/policies/decisions, devices/controllers, access history | Integrate only for physical facilities/access workflows (for example, a campus door controller). It is not Education's general application authorization provider. |
| Workforce | `numou-workforce` | Worker/employment, positions/assignments, talent, leave, attendee and HRIS-related capabilities | Reference canonical workers. Education owns academic teaching assignments, course/class allocations, and education-specific responsibilities, not employment lifecycle. |
| Finance | `numou-finance` | Accounting/ledger, payment execution, wallet, billing/AR/AP, treasury, tax, subscription finance, Syirkah finance | Education may own fee schedules/service definitions as education-domain policy if needed, but invoices, receivables, payment execution, wallet and ledger consequences stay in Finance through public contracts. |
| Budget | `numou-budget` | Canonical budget planning, allocations, commitments, controls, forecasts, balances and availability decisions (also explicitly confirmed by Finance ownership rules and user direction) | Consume budget references and approval/commitment outcomes. Do not implement education budget plans, balances, allocations, or budget controls. |
| Document | `numou-document` | Document identity/metadata/classification, immutable versions, lifecycle, upload sessions, scan state and evidence links; binary storage through storage SPI/providers | Store document IDs/references for evidence and learning materials. Do not store document bytes or reimplement scanning/version lifecycle. |
| Notification | `numou-notification` | Notification intent, recipient resolution through platform contracts, routing, templates, preferences, persistent inbox and delivery orchestration | Publish notification intents and consume inbox/delivery contracts. Do not build email/SMS/WhatsApp/push delivery or a second inbox. |

## 2. Identity, principal, tenant, and authorization are distinct

Do not conflate these concepts:

- **Identity subject:** canonical Person or Organization reference owned by Identity.
- **Security principal:** authenticated execution identity and principal lifecycle owned by Security. A subject is not automatically a principal.
- **Tenant:** tenant lifecycle, membership, hierarchy and verified tenant context owned by Core/Tenancy.
- **Authorization:** Security evaluates the authenticated principal, verified tenant context, resource, action and policy context. Tenant membership alone is not an application role or permission.
- **Education relationship:** Education owns student enrolment, guardian-to-learner relationship facts where appropriate, teacher/class/course participation, and institution-specific academic roles. These are inputs to authorization, not substitutes for Security policy evaluation.

Education adapters must obtain verified execution context from Security contracts and trusted tenant context from Core/Tenancy. Never trust a tenant ID, principal ID, role, guardian relationship, or resource owner supplied solely by a request body/header. Resource-instance requests must fail closed when the relevant resource authorization evaluator is absent.

The physical Access Control capability is a separate concern. A campus door-access decision does not imply permission to view a student's records, and application authorization does not itself actuate a physical door.

## 3. Build and dependency baseline

The Core Maven ownership document distinguishes:
- `numou-parent`: shared Maven build parent.
- `numou-bom`: platform/composition version catalog.
- Capability BOMs: optional, owned by their respective capability and limited to their own published artifacts.

The Identity, Security, Workforce and Notification repositories use the published `tech.kayys.numou:numou-parent:0.1.0-SNAPSHOT` and consume Core packages from the Numou Core GitHub Packages repository. Several sibling repositories document Java 21 and Quarkus 4.0.2 as the current runtime baseline.

Education should therefore:
1. Resolve and inherit the canonical `numou-parent`; do not invent a second parent or point the released POM at a sibling checkout path.
2. Import `numou-bom` only where the selected modules need platform dependency alignment. A BOM does not make all managed capabilities runtime dependencies.
3. Create `numou-education-bom` only when Education has independently published artifacts whose versions need a capability-specific catalog.
4. Keep domain modules framework-free. Add Quarkus only in runtime/adapter modules if the first deployment requires it; align to the Core baseline (currently Quarkus 4.0.2, Java 21) through the canonical parent/BOM.
5. Verify actual published artifact availability and clean-room Maven resolution before claiming an independent build. Repository POM declarations alone are not proof of publication.

The Finance and Budget repositories still expose some migration/build inconsistencies (including older parent references in their POMs). Do not copy their legacy build setup into Education.

## 4. Important source evidence and caveats

- `numou-identity/README.md` and `AGENTS.md`: canonical identity subject/profile ownership; Identity domain must not absorb Security credentials, authentication, authorization, or Core tenancy.
- `numou-security/README.md` and `AGENTS.md`: authentication and contextual authorization ownership; trusted principal context, tenant guard, resource-instance authorization, and fail-closed requirements.
- `numou-access-control/README.md` and `AGENTS.md`: physical access-control scope, explicitly separate from application RBAC/authorization.
- `numou-workforce/README.md` and `AGENTS.md`: worker/employment ownership, tenant scoping, and education-specific assignment separation.
- `numou-finance/README.md`: Finance explicitly excludes Budget and consumes versioned budget references/outcomes.
- `numou-document/README.md` and `AGENTS.md`: immutable document versions, scan-state-gated delivery, storage SPI and optional identity integration.
- `numou-notification/README.md` and `AGENTS.md`: durable notification intent/inbox, provider-neutral delivery and Security integration.
- `numou-budget` currently has a minimal README and a POM with a legacy relative parent path into a Core checkout. Treat ownership as established, but do not infer its public API or independent release readiness from that repository state.

## 5. Decisions for Education

1. Security, not physical Access Control, is the application authorization integration.
2. Core/Tenancy, not Education, owns tenant lifecycle and verified tenant context.
3. Identity subject references are not Security principals; do not infer a one-to-one mapping.
4. Education owns institution-specific student, guardian, teacher, class, enrolment, academic and learning relationships.
5. Workforce owns employment; Education owns teaching assignment and academic responsibility.
6. Finance owns billing/receivables/payment/accounting; Budget owns budget planning and control.
7. Document owns files and immutable versions; Notification owns inbox and delivery.
8. Do not create any new Education runtime modules until the source tree, module inventory, public contracts, and build prerequisites have been inspected.

## 6. Remaining audit work

- Inspect exact published Core, Identity, Security, Workforce, Finance, Budget, Document and Notification contract artifacts and their versions.
- Verify current Core Foundation types and event/reliability contracts to reuse.
- Inventory every file and module in the Education repository, including hidden workflows and any untracked historical source trees.
- Verify Maven package availability with a clean local repository and documented GitHub Packages credentials.
- Record the first approved module graph and catalog before implementation.

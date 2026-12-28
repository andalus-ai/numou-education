# Numou Education — Agent Guide

This is the concise entry point for contributors and coding agents. Read it before changing the repository.

## Required reading

1. README.md — repository purpose and implemented module map.
2. docs/architecture/EDUCATION-ARCHITECTURE.md — boundaries, dependencies, and integration.
3. docs/architecture/MODULE-CATALOG.md — actual module/artifact inventory and ownership.
4. docs/architecture/BOUNDARY-OWNERSHIP.md — capability ownership and duplication rules.
5. docs/architecture/IMPLEMENTATION-AUDIT.md — source-backed findings and unresolved production gates.
6. docs/architecture/ECOSYSTEM-INTEGRATION-AUDIT.md — sibling repository findings.
7. docs/architecture/CONTRACT-DEPENDENCY-MAP.md and CONTRACT-VERIFICATION-STATUS.md — dependency evidence and gaps.
8. docs/architecture/CORE-FOUNDATION-CROSSCUTTING-AUDIT.md — event, outbox, idempotency, tenant, audit, and error integration rules.
9. docs/architecture/SCHOOL-MANAGEMENT-FIRST-VERTICAL-SLICE.md — target SIS lifecycle and invariants.
10. docs/roadmap/ROADMAP.md — staged implementation sequence.

## Rules

- Treat Numou Education as an education-domain capability suite, not a second Identity, Security, Tenancy, Finance, Budget, Workforce, Document, Notification, or physical Access Control platform.
- Identity owns canonical Person/Organization subjects and identity profiles. Security owns principals, authentication, credentials, application authorization, and verified principal-subject binding. Core/Tenancy owns tenant lifecycle; Security supplies the verified principal + tenant execution context.
- numou-access-control owns physical facility/access-point decisions; it is not the application authorization engine.
- Audit existing code and sibling Numou contracts before adding a module, abstraction, dependency, or duplicate capability.
- Each bounded context owns its domain model, invariants, application use cases, and persistence. Integrate through published public contracts, SPI, or versioned events; never reach into another module's tables or internal classes.
- Keep shared education concepts minimal. `school-core` already exists; do not expand it by default. Move concepts only after demonstrating stable education-specific reuse across independent contexts and documenting compatibility.
- Madrasah and Pesantren capabilities are optional; basic school and LMS deployments must not require them.
- Finance owns invoice, receivable, payment, wallet, ledger and financial balance lifecycles. Do not add new Education-owned financial state. Existing fee-invoice/payment and santri-wallet code must be audited and migrated through an explicit compatibility plan; do not silently delete or duplicate records.
- Never put secrets, real student records, NIK, or other personal data in fixtures, tests, logs, examples, or documentation. Avoid logging raw identifiers; sensitive identifier value objects must not reveal values through `toString()`.
- Treat student and guardian data as high-sensitivity data. Apply data minimization, purpose limitation, scoped authorization, auditability, retention rules, and child-safety review.
- Derive tenant and actor context from verified server-side execution context; never trust caller-supplied tenant headers, command fields, or display names as proof of identity or tenant membership. Use the shared `numou-education-security-application` guard from `education-security`; do not implement per-module authentication or policy engines. The 17 currently guarded command handlers are not proof that all commands are protected: every new or modified handler must enforce the guard, and remaining SIS lesson/fee and Madrasah/Pesantren commands plus every query/read path must be migrated before production exposure.
- Reuse Core event, outbox, idempotency, tenant, audit, and error contracts only after artifact/BOM alignment and runtime wiring are verified. Do not create parallel infrastructure.
- Authorization must use the principal and tenant returned by `CurrentPrincipalContextPort`; a command tenant is only a consistency assertion. Fail closed when context is absent, tenant assertion differs, policy denies, or policy evaluation fails. Never convert database/infrastructure errors into authorization denials.
- Do not claim a build or test passes unless the relevant command was actually run and its result recorded.
- Keep domain/application modules framework-free. Verify actual published artifact availability and a clean-room build before claiming independent buildability.

## Change workflow

1. Inspect the target module, tests, dependency graph, and relevant sibling Numou contracts.
2. State the ownership decision and why an existing module cannot own the capability.
3. Make the smallest coherent change; avoid broad renames or speculative scaffolding.
4. Add contract, unit, integration, migration, and architecture tests as appropriate.
5. Run formatting, compilation, tests, and relevant static checks; report exact commands and outcomes.
6. Update the module catalog and architecture docs whenever ownership or public contracts change.

Keep this guide short. Detailed architecture, ownership, roadmap, and operational guidance belong in docs. Every implemented module must be registered in the module catalog with its responsibility, public contracts, dependencies, persistence ownership, and deployment profile.

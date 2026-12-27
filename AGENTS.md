# Numou Education — Agent Guide

This is the concise entry point for contributors and coding agents. Read it before changing the repository.

## Required reading

1. README.md — repository purpose and module map.
2. docs/architecture/EDUCATION-ARCHITECTURE.md — boundaries, dependencies, and integration.
3. docs/architecture/BOUNDARY-OWNERSHIP.md — capability ownership and duplication rules.
4. docs/architecture/ECOSYSTEM-INTEGRATION-AUDIT.md — source-backed sibling repository findings.
5. docs/architecture/CONTRACT-DEPENDENCY-MAP.md — candidate public artifacts and contract verification gates.
6. docs/architecture/CONTRACT-VERIFICATION-STATUS.md — evidence verified so far and unresolved source/build gates.
7. docs/architecture/CORE-FOUNDATION-CROSSCUTTING-AUDIT.md — event, outbox, idempotency, tenant, audit, and error integration rules.
8. docs/architecture/SCHOOL-MANAGEMENT-FIRST-VERTICAL-SLICE.md — first SIS lifecycle, aggregate invariants, authorization, and test plan.
9. docs/roadmap/ROADMAP.md — staged implementation sequence.

## Rules

- Treat Numou Education as an education-domain capability suite, not a second Identity, Security, Tenancy, Finance, Budget, Workforce, Document, Notification, or physical Access Control platform.
- Identity owns canonical Person/Organization subjects and identity profiles. Security owns principals, authentication, credentials, application authorization, and verified principal-subject binding. Core/Tenancy owns tenant lifecycle; Security supplies the verified principal + tenant execution context.
- numou-access-control owns physical facility/access-point decisions; it is not the application authorization engine.
- Audit existing code and sibling Numou contracts before adding a module, abstraction, dependency, or duplicate capability.
- Each bounded context owns its domain model, invariants, application use cases, and persistence. Integrate through published public contracts, SPI, or versioned events; never reach into another module's tables or internal classes.
- Keep the shared education kernel small. Defer `school-core` until stable education-specific contracts are demonstrably shared by at least two independent contexts.
- Madrasah and Pesantren capabilities are optional; basic school and LMS deployments must not require them.
- Never put secrets, real student records, NIK, or other personal data in fixtures, tests, logs, examples, or documentation.
- Treat student and guardian data as high-sensitivity data. Apply data minimization, purpose limitation, scoped authorization, auditability, retention rules, and child-safety review.
- Derive tenant and actor context from verified server-side execution context; never trust caller-supplied tenant headers or display names.
- Reuse Core event, outbox, idempotency, tenant, audit, and error contracts only after artifact/BOM alignment and runtime wiring are verified. Do not create parallel infrastructure.
- Do not claim a build or test passes unless the relevant command was actually run and its result recorded.
- Use the canonical Numou Maven parent and BOM policy. Do not create a competing parent/BOM or copy legacy relative-parent configurations. Keep domain/application modules framework-free; verify actual published artifact availability before adding runtime dependencies.

## Change workflow

1. Inspect the target module, tests, dependency graph, and relevant sibling Numou contracts.
2. State the ownership decision and why an existing module cannot own the capability.
3. Make the smallest coherent change; avoid broad renames or speculative scaffolding.
4. Add contract, unit, integration, migration, and architecture tests as appropriate.
5. Run formatting, compilation, tests, and relevant static checks; report exact commands and outcomes.
6. Update the module catalog and architecture docs whenever ownership or public contracts change.

Keep this guide short. Detailed architecture, ownership, roadmap, and operational guidance belong in docs. Every implemented module must be registered in the module catalog with its responsibility, public contracts, dependencies, persistence ownership, and deployment profile.

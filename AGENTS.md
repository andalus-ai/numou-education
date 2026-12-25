# Numou Education — Agent Guide

This is the concise entry point for contributors and coding agents. Read it before changing the repository.

## Required reading

1. README.md — repository purpose and module map.
2. docs/architecture/EDUCATION-ARCHITECTURE.md — boundaries, dependencies, and integration.
3. docs/architecture/BOUNDARY-OWNERSHIP.md — capability ownership and duplication rules.
4. docs/roadmap/ROADMAP.md — staged implementation sequence.

## Rules

- Treat Numou Education as an education-domain capability suite, not a second identity, finance, workforce, document, notification, or access-control platform.
- Audit existing code and sibling Numou contracts before adding a module, abstraction, dependency, or duplicate capability.
- Each bounded context owns its domain model, invariants, application use cases, and persistence. Integrate through public contracts, SPI, or versioned events; never reach into another module's tables or internal classes.
- Keep the shared education kernel small. Domain-specific policy belongs to its owning context or an optional extension.
- Madrasah and Pesantren capabilities are optional; basic school and LMS deployments must not require them.
- Never put secrets, real student records, NIK, or other personal data in fixtures, tests, logs, examples, or documentation.
- Treat student and guardian data as high-sensitivity data. Apply data minimization, purpose limitation, scoped authorization, auditability, retention rules, and child-safety review.
- Do not claim a build or test passes unless the relevant command was actually run and its result recorded.
- Do not introduce a framework or version by assumption. For runtime work, align with the Numou platform baseline, including its Quarkus 4.x direction, after checking the actual platform BOM and sibling modules.

## Change workflow

1. Inspect the target module, tests, dependency graph, and relevant sibling Numou contracts.
2. State the ownership decision and why an existing module cannot own the capability.
3. Make the smallest coherent change; avoid broad renames and speculative scaffolding.
4. Add contract, unit, integration, migration, and architecture tests as appropriate.
5. Run formatting, compilation, tests, and relevant static checks; report exact commands and outcomes.
6. Update the module catalog and architecture docs whenever ownership or public contracts change.

Keep this guide short. Detailed architecture, ownership, roadmap, and operational guidance belong in docs. Every implemented module must be registered in the module catalog with its responsibility, public contracts, dependencies, persistence ownership, and deployment profile.

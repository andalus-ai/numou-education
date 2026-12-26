# Numou Education Roadmap

This is a sequence of evidence gates, not a promise that every listed module must be implemented.

## M0 — Repository and ecosystem audit

- [x] Establish repository purpose and proposed bounded-context map.
- [x] Establish initial cross-Numou capability ownership rules.
- [ ] Inspect sibling repositories and confirm actual public contracts, versions, and dependency directions.
- [ ] Inventory all repository files, modules, build configuration, workflows, and tests.
- [ ] Decide authoritative parent build/BOM and module catalog format.
- [ ] Record decisions and unresolved questions.

**Exit gate:** no duplicate ownership or framework baseline is assumed; build graph and module catalog are grounded in evidence.

## M1 — Build and engineering foundation

- [ ] Establish parent build and module aggregation consistent with the Numou BOM and Quarkus 4.x direction.
- [ ] Add formatting, compilation, unit/integration tests, dependency convergence, and static analysis.
- [ ] Add module catalog and contribution guidance.
- [ ] Reuse Numou standards for API/event versioning, tenant propagation, errors, observability, and migrations.
- [ ] Add synthetic-data fixtures and privacy-safe demo configuration.

**Exit gate:** clean checkout builds and tests reproducibly; CI enforces the agreed baseline.

## M2 — Shared contracts and first vertical slice

- [ ] Implement only education primitives proven to be shared.
- [ ] Establish identity and tenant integration through existing Numou contracts.
- [ ] Implement one complete school-management lifecycle (institution setup → academic year → class group → student enrolment).
- [ ] Include authorization, audit, migrations, idempotency, and contract tests.
- [ ] Document one supported deployment profile.

**Exit gate:** an end-to-end use case works without cross-module persistence access or duplicated identity.

## M3 — LMS integration

- [ ] Implement course and learning-activity lifecycle.
- [ ] Integrate learner/educator references through contracts.
- [ ] Support submissions, feedback, and activity-level grading.
- [ ] Define the boundary between LMS grades and official school results.
- [ ] Add import/export and offline synchronization only for validated use cases.

**Exit gate:** course delivery and assessment are independent of school-management internals.

## M4 — Official academic records

- [ ] Implement official result capture and report-card publication in school-management.
- [ ] Make grading scales and promotion rules configurable policy, not universal constants.
- [ ] Add correction, approval, publication, and audit history.
- [ ] Introduce a separate examination context only if its lifecycle and consumers justify it.

**Exit gate:** official records are traceable, versioned, authorized, and distinct from LMS activity grades.

## M5 — Optional domain extensions

- [ ] Add madrasah capabilities against stable public education contracts.
- [ ] Add pesantren residential and learning-program capabilities against stable public education contracts.
- [ ] Verify basic SIS/LMS profiles do not require either extension.
- [ ] Add extension-specific authorization, retention, and safeguarding tests.

**Exit gate:** extensions compose independently without leaking their policies into the shared kernel.

## M6 — Ecosystem integrations and production readiness

- [ ] Integrate document, notification, workforce, finance, budget, and history services through canonical contracts.
- [ ] Add external SIS/LMS and government adapters where requirements are verified.
- [ ] Complete privacy, security, backup/restore, retention, observability, and operational runbooks.
- [ ] Validate demo, test, and production profiles independently.

**Exit gate:** supported profiles are reproducible, observable, secure, and documented.

## Working rule

Prefer one complete, tested vertical slice over many empty modules. Reassess the roadmap after each gate; do not implement speculative capabilities simply because they appear in this list.

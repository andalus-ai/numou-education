# Numou Education Roadmap

This is a sequence of evidence gates, not a promise that every listed module must be implemented.

## M0 — Repository and ecosystem audit

- [x] Establish repository purpose and proposed bounded-context map.
- [x] Establish initial cross-Numou capability ownership rules.
- [x] Inspect sibling repository READMEs, agent policies, and available Maven descriptors for Core, Identity, Security, physical Access Control, Workforce, Finance, Budget, Document, and Notification.
- [x] Correct the distinction between Identity subjects, Security principals, Core/Tenancy context, application authorization, and physical access control.
- [x] Record source-backed integration findings and build caveats.
- [x] Record candidate public contract artifact coordinates from selected module POMs.
- [x] Re-fetch selected Security, Core/Tenancy, Workforce, Document, Notification, and Budget POMs and record exactly what those descriptors establish.
- [ ] Inspect exact public contract Java source/tests and verify compatible versions and consumer-facing intent.
- [ ] Obtain a complete recursive Education repository inventory, including modules, workflows, and tests.
- [ ] Verify clean-room Maven package resolution and decide the Education reactor/BOM composition.

**Current M0.3 result:** the Education root `pom.xml` and proposed school module POMs are not present at the inspected paths. Code search did not return source results, and the available connector did not provide a recursive tree listing. This is an incomplete inventory, not proof that no source exists. Selected sibling POM evidence is recorded in [Contract Verification Status](../architecture/CONTRACT-VERIFICATION-STATUS.md). Do not scaffold Maven modules until the remaining evidence gates are satisfied.

**Exit gate:** capability ownership is source-backed; exact contracts, repository inventory, and build graph are verified before implementation.

## M1 — Build and engineering foundation

- [ ] Establish the parent build and module aggregation consistent with the canonical Numou parent and platform BOM.
- [ ] Confirm Java 21 and Quarkus 4.0.2 compatibility against the published Core baseline; keep domain/application modules framework-free.
- [ ] Add formatting, compilation, unit/integration tests, dependency convergence, and static analysis.
- [ ] Add module catalog and contribution guidance.
- [ ] Reuse Numou standards for API/event versioning, tenant propagation, errors, observability, and migrations.
- [ ] Add synthetic-data fixtures and privacy-safe demo configuration.

**Exit gate:** clean checkout builds and tests reproducibly; CI enforces the agreed baseline.

## M2 — Shared contracts and first vertical slice

- [ ] Implement only education primitives proven to be shared.
- [ ] Establish Identity subject, Security principal/authorization, and Core/Tenancy integration through existing contracts.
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

- [ ] Integrate Document, Notification, Workforce, Finance, Budget, and History services through canonical contracts.
- [ ] Add external SIS/LMS and government adapters where requirements are verified.
- [ ] Complete privacy, security, backup/restore, retention, observability, and operational runbooks.
- [ ] Validate demo, test, and production profiles independently.

**Exit gate:** supported profiles are reproducible, observable, secure, and documented.

## Working rule

Prefer one complete, tested vertical slice over many empty modules. Reassess the roadmap after each evidence gate; do not implement speculative capabilities simply because they appear in this list.

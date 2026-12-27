# Numou Education Roadmap

This is a sequence of evidence gates, not a promise that every listed module must be implemented.

## M0 — Repository and ecosystem audit

- [x] Establish repository purpose and proposed bounded-context map.
- [x] Establish initial cross-Numou capability ownership rules.
- [x] Inspect sibling repository READMEs, agent policies, and Maven descriptors for Core, Identity, Security, physical Access Control, Workforce, Finance, Budget, Document, and Notification.
- [x] Correct the distinction between Identity subjects, Security principals, Core/Tenancy lifecycle, trusted request context, application authorization, and physical access control.
- [x] Complete recursive Education `main` tree inventory: 7 files, 3 directories, no source, tests, build descriptors, migrations, or workflows.
- [x] Inspect Identity `CanonicalSubjectReference` source/test and Security verified-principal, authorization, and principal-subject-binding contracts/tests.
- [x] Inspect Core shared parent/platform BOM and identify missing BOM management for Identity subject, Event Domain/SPI, and Reliability SPI artifacts.
- [x] Inspect Core event envelope/versioning, outbox, idempotency, tenant isolation/context, audit metadata, and application error contracts.
- [ ] Verify package publication and clean-room Maven resolution for the selected parent, BOM, Identity, Security, Event, and Reliability contracts.
- [ ] Reconcile Core BOM coverage and the generic ApplicationErrors/base HTTP mapper inconsistency with Core owners.
- [ ] Inspect exact consumer-facing contracts for Workforce, Document, Notification, Finance, and Budget when a concrete use case requires them.

**M0 conclusion:** Education's repository inventory and primary identity/security/core cross-cutting semantics are source-backed. Package resolution and selected Core contract/BOM gaps remain open. See [Contract Verification Status](../architecture/CONTRACT-VERIFICATION-STATUS.md), [Contract Dependency Map](../architecture/CONTRACT-DEPENDENCY-MAP.md), and [Core/Foundation Cross-Cutting Contract Audit](../architecture/CORE-FOUNDATION-CROSSCUTTING-AUDIT.md).

**Exit gate:** package resolution and required platform contracts are verified before committing to an Education Maven reactor.

## M1 — Build and engineering foundation

- [ ] Establish the parent build and module aggregation consistent with the canonical Numou parent and platform BOM.
- [ ] Confirm Java 21 and Quarkus 4.0.2 compatibility from resolvable platform artifacts; keep domain/application modules framework-free.
- [ ] Add formatting, compilation, unit/integration tests, dependency convergence, and static analysis.
- [ ] Add module catalog and contribution guidance.
- [ ] Reuse Numou standards for API/event versioning, tenant propagation, errors, observability, and migrations.
- [ ] Add synthetic-data fixtures and privacy-safe demo configuration.

**Exit gate:** clean checkout builds and tests reproducibly; CI enforces the agreed baseline.

## M2 — School-management first vertical slice

The proposed first slice is defined in [School Management First Vertical Slice Design](../architecture/SCHOOL-MANAGEMENT-FIRST-VERTICAL-SLICE.md).

1. Register an education institution and map it explicitly to a platform tenant/deployment scope.
2. Define academic year and class group (rombel).
3. Enrol a learner using Identity's canonical Person reference.
4. Add guardian relationships as a separately verified extension.
5. Enforce Security authorization for institution, learner, guardian, class, and record resources.
6. Add tenant isolation, audit, idempotency, migrations, and contract tests.

- [x] Define the first use-case scope, ownership decisions, aggregate boundaries, and initial invariants.
- [ ] Resolve parent/BOM and selected contract artifacts from a clean consumer environment.
- [ ] Implement only Education-owned domain concepts.
- [ ] Integrate verified tenant/principal context and Security authorization through supported ports.
- [ ] Implement the complete lifecycle end-to-end.
- [ ] Document one supported deployment profile.

**Exit gate:** the vertical slice works without cross-module persistence access, duplicate identity, or a parallel authorization/tenant engine.

## M3 — LMS integration

- [ ] Implement course and learning-activity lifecycle.
- [ ] Integrate learner/educator references through canonical subject contracts.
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

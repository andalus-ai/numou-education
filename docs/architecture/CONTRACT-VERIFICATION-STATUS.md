# Numou Education — Contract Verification Status

**Audit date:** 2026-12-27  
**Status:** partial source/build evidence; not yet sufficient to select production dependencies or create the Education reactor.

This document separates facts verified from current repository descriptors from facts that remain unverified. A Maven coordinate or module description is not proof of a stable public API, publication, or clean-room resolvability.

## 1. Education repository inventory

Verified on the default branch:

- `README.md`, `AGENTS.md`, architecture documents, and roadmap are present.
- A root `pom.xml` was queried and returned GitHub `NOT_FOUND`.
- Proposed `school-core/pom.xml` and `school-management/pom.xml` were queried and returned `NOT_FOUND`.
- The README explicitly describes the module map as proposed rather than implemented.

**Inventory limitation:** the available repository connector did not expose a recursive Git tree listing, and code search returned no results. Therefore this is not a complete inventory of all files, workflows, tests, or historical directories. Do not interpret missing search results as proof that no source exists.

## 2. Sibling contract/build evidence

The following descriptors were fetched directly from the sibling repositories' default branches on the audit date.

| Capability | Verified descriptor evidence | What it establishes | What it does not establish |
|---|---|---|---|
| Security | `numou-security/security-spi/pom.xml` declares `tech.kayys.numou:numou-security-spi:0.1.0-SNAPSHOT`; parent is `numou-security`. Its description names AuthenticationPort, PolicyPort, and AuditPort. | The artifact and its direct dependencies on Security domain and Foundation application are declared in this reactor. | Exact Java types, method signatures, principal provenance, policy semantics, compatibility, and publication. |
| Core Tenancy | `numu/core/tenancy/tenancy-spi/pom.xml` declares `tech.kayys.numou:numou-tenancy-spi:0.1.0-SNAPSHOT`; parent is `numou-tenancy`. Description says repository and provisioner ports. | The artifact and dependency on Tenancy domain are declared. | A request-scoped trusted tenant-context API, external consumer intent, or artifact publication. Do not add it merely to read tenant context. |
| Workforce | `numou-workforce/workforce-spi/pom.xml` declares `tech.kayys.numou:numou-workforce-spi:0.1.0-SNAPSHOT`; parent is `numou-workforce`. | The artifact and dependency on Workforce domain are declared; description identifies persistence/integration ports. | Teaching-assignment APIs or the contract Education should consume for worker facts. |
| Document | `numou-document/document/numou-document-application/pom.xml` declares `tech.kayys.numou:numou-document-application:0.1.0-SNAPSHOT`; it depends on `numou-document` and `numou-foundation-application`. | An application-layer artifact exists in the inspected reactor descriptor. | Exact document lifecycle methods, version-reference value objects, public consumer intent, or publication. |
| Notification | `numou-notification/notification-application/pom.xml` declares `tech.kayys.numou:numou-notification-application:0.1.0-SNAPSHOT`; it depends on Notification domain. Its POM enforces framework/transport/provider independence for domain/application. | The application artifact and an explicit framework-independence rule are declared. | Exact notification-intent API, recipient resolution contract, event schema, or publication. |
| Budget | `numou-budget/pom.xml` declares a reactor with domain, application, SPI, and adapter modules. Its parent is `numou-framework:0.1.0-SNAPSHOT` with a relative path into a Core checkout. | The current root reactor still has a legacy local-parent dependency. | A stable public budget API artifact or a standalone clean build. |

### Identity and Security are distinct

The previously recorded candidate Identity coordinate (`numou-identity-contract`) still requires direct POM and Java-source verification. A guessed path lookup did not resolve, and code search did not return source matches; this is inconclusive, not evidence that the artifact is absent.

Security's SPI POM description is not enough to choose the dependency or wire application authorization. Education must consume the actual Security authorization contract, not infer one from the existence of an SPI artifact.

## 3. Dependency policy for Education

Until the source-level contracts are verified:

- Do not add sibling `*-spi`, adapter, persistence, or application dependencies to a shared Education kernel.
- Keep Education domain and application code framework-independent.
- Prefer host-provided ports/adapters for cross-capability integration where no stable published consumer contract is demonstrated.
- Do not treat a school, campus, class, student, or educator as a tenant or Security principal by implication.
- Do not store document bytes, notification delivery state, worker employment state, budget balances, or finance ledger state in Education.
- Record optional integrations at the module that needs them; avoid a broad Education-wide dependency bundle.

## 4. Required evidence before M1 build foundation

1. Obtain a complete recursive tree for Education and each selected sibling; inventory Java sources, tests, workflows, migrations, and build descriptors.
2. Inspect actual public Java types and tests for Identity subject references, Security principal/authorization context, and trusted tenant context.
3. Inspect event envelope, error, audit, idempotency, and tenant-propagation contracts in Core/Foundation.
4. Verify whether candidate artifacts are included in the canonical release/BOM and resolve from an empty local Maven repository without sibling checkout paths.
5. Confirm the canonical published parent and BOM coordinates and active Java/Quarkus baseline.
6. Only then decide the Education reactor and its smallest useful module set.

## 5. Current decision

**Do not scaffold Maven modules yet.** The Education repository has no verified build descriptor, the recursive inventory is incomplete, and the inspected sibling POMs do not expose enough evidence to select exact public APIs. The next engineering action is to obtain the missing repository/source/build evidence, then implement the smallest complete vertical slice—not empty module shells.

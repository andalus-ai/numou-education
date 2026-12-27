# Numou Education — Contract Verification Status

**Audit date:** 2026-12-27  
**Status:** Education inventory complete; primary Identity/Security contracts and Core cross-cutting source contracts inspected; artifact publication and clean-room resolution remain unverified.

This document distinguishes verified source/build facts from unresolved packaging and compatibility questions. A source file or Maven coordinate is not proof that an artifact has been published or is consumable outside its source reactor.

## 1. Complete Education repository inventory

The recursive Git tree for `main` was fetched successfully. GitHub reported `truncated=false`.

- **10 tree entries:** 7 files and 3 directories.
- Files: `README.md`, `AGENTS.md`, four architecture documents, and `docs/roadmap/ROADMAP.md`.
- No Java/Kotlin source, tests, Maven/Gradle build descriptor, migration, workflow, or `.github` directory exists on the inspected default branch.
- No root `pom.xml`, `school-core/pom.xml`, or `school-management/pom.xml`.

This is a complete inventory of the inspected `main` Git tree, not merely a failed code-search inference. It does not make a claim about unpushed local work or other branches.

## 2. Identity contract — source and test verified

Repository: `andalus-ai/numou-identity`

- Root `pom.xml` includes `numou-identity-contract` as a reactor module.
- `numou-identity-contract/pom.xml` inherits `numou-parent:0.1.0-SNAPSHOT`; its only declared dependency is JUnit in test scope.
- Public type: `tech.kayys.numou.identity.contract.subject.CanonicalSubjectReference`.
- It is a Java record containing `UUID subjectId` and `String subjectType`, with stable lower-case wire codes `person` and `organization`.
- It rejects null IDs/types and unsupported types. Its test verifies stable codes, opaque UUID preservation, and separation of Person from Organization references.
- It does not establish authentication, principal ownership, tenant membership, representation authority, roles, or permission. Contract/schema versions belong to the enclosing API/event envelope, not the identifier.

**Education decision:** use this canonical reference where Education needs a durable reference to a Person or Organization. Do not recreate a Person/Organization profile or reinterpret this reference as proof of login or access rights.

**Packaging caveat:** the Core `numou-bom` manages Security and Tenancy artifacts but does not contain `numou-identity-contract`. The Identity root reactor includes the contract module, but no Identity BOM was found in its complete tree. Do not assume the Core BOM manages its version. Artifact publication/resolution remains unverified.

## 3. Security contracts — source and behavior tests verified

Repository: `andalus-ai/numou-security`

- `CurrentPrincipalContextPort.current()` returns an optional `VerifiedPrincipalContext`; `require()` fails with `IllegalStateException` when no verified context exists.
- `VerifiedPrincipalContext` contains a Security `Principal` and Foundation `TenantId`. The source requires the tenant to be resolved and verified by Security; implementations must not reconstruct identity from headers, raw JWT claims, display names, or caller-provided values.
- Security principals distinguish `HUMAN`, `SERVICE`, and `PLATFORM`; tenant membership is separate and only HUMAN principals carry human tenant memberships.
- `AuthorizationServicePort.authorize(AccessRequest)` and `ResourceAuthorizationPort` are public SPI contracts. The inspected `DefaultAuthorizationServiceTest` covers RBAC denial, tenant mismatch, concrete-resource policy requirements, and fail-closed behavior when required policy/evaluators are missing or fail.
- Security owns `PrincipalSubjectBinding` / `PrincipalSubjectBindingService`. Binding requires a verified HUMAN principal in the verified tenant, a one-time proof, Identity-side subject verification, matching tenant/subject values, and versioned revocation. The binding grants no membership or permissions.

**Education decision:** use Security's verified context and authorization ports. Education owns student/guardian/educator relationships, but must not create its own authentication, role/permission engine, tenant-header parser, or principal-subject binding lifecycle.

## 4. Core/Foundation cross-cutting contracts

The detailed source audit is in [Core/Foundation Cross-Cutting Contract Audit](CORE-FOUNDATION-CROSSCUTTING-AUDIT.md). Verified decisions:

- Keep internal `DomainEvent` private; publish only explicit, versioned `BusinessEvent` contracts through the transport-neutral event envelope.
- Reuse the platform's transactional outbox and idempotency mechanisms; do not build parallel relays or duplicate request stores. Verify transaction wiring and tenant scope before use.
- Derive event actor and tenant metadata from verified Security context, not request-supplied values.
- Use tenant-aware aggregates/repositories and test cross-tenant isolation. Do not treat the legacy static `TenantContext` facade as the security boundary.
- Use `AuditMeta` only as basic aggregate metadata, not as a complete immutable audit trail.
- The inspected generic `ApplicationErrors` codes do not align with suffix checks in `BaseApplicationErrorExceptionMapper`; Education adapters need explicit error mapping tests and the shared inconsistency should be reconciled upstream.
- Core's BOM currently omits `numou-event-domain`, `numou-event-spi`, and `numou-reliability-spi` despite those artifacts existing in Core's reactor. Resolve this before depending on them externally.

## 5. Parent and BOM evidence

Fetched from `andalus-ai/numu`:

- `core/parent/pom.xml` defines `tech.kayys.numou:numou-parent:0.1.0-SNAPSHOT`, Java 21, and Quarkus BOM version 4.0.2. Its distribution management points to the Core GitHub Packages repository.
- `core/bom/pom.xml` defines `tech.kayys.numou:numou-bom`; it manages `numou-security-spi` and `numou-tenancy-spi`, but not `numou-identity-contract`.
- The same BOM currently manages `numou-reliability-application` and `numou-reliability-adapter`, but not `numou-reliability-spi`; it manages event transport adapters but not `numou-event-domain` or `numou-event-spi`.
- Identity and Security root POMs inherit `numou-parent` with an empty `relativePath`; both import `numou-bom`.
- Parent/BOM POMs declare package distribution/repository configuration. This is not proof that the exact snapshot artifacts are currently published or downloadable by an Education consumer.

**Build decision:** Java 21 / Quarkus 4.0.2 is the source-backed baseline in Core's current parent. Education should inherit the shared parent and import the platform BOM only after confirming package availability and consumer resolution. Do not invent a competing parent or copy a legacy relative-parent path.

## 6. Other sibling integrations still unverified at source level

POM coordinates were inspected for Workforce, Document, Notification, Finance, and Budget, but their exact Education-facing Java contracts, event semantics, compatibility, and package publication were not completed in this pass. Keep these as optional integrations and do not add their artifacts to the first Education dependency set without a concrete use case.

## 7. Remaining evidence gates

1. Verify package publication and clean-room resolution of `numou-parent`, `numou-bom`, `numou-identity-contract`, selected Security contracts, and any required event/reliability contracts.
2. Reconcile Core BOM coverage for Identity subject, Event, and Reliability SPI artifacts before adopting them.
3. Inspect exact consumer-facing contracts for Workforce, Document, Notification, Finance, and Budget only when the first vertical slice needs them.
4. Decide Education's smallest build/reactor and version strategy from verified package resolution, not from assumed sibling consistency.

## 8. Current decision

The repository inventory and primary Identity/Security/Core cross-cutting semantics are sufficiently clear to define integration boundaries, but not to implement a production build. **Do not create empty modules or a speculative BOM.** Design the first school-management vertical slice around Education-owned concepts while keeping external identity, tenant context, authorization, events, audit, and idempotency behind verified platform contracts. Begin executable build work only after package resolution and BOM coverage are proven.

# Numou Education — Contract Verification Status

**Audit date:** 2026-12-27  
**Status:** Education inventory complete; primary Identity/Security contracts source-inspected; artifact publication and clean-room resolution remain unverified.

This document distinguishes verified source/build facts from unresolved packaging and compatibility questions. A source file or Maven coordinate is not proof that an artifact has been published or is consumable outside its source reactor.

## 1. Complete Education repository inventory

The recursive Git tree for `main` was fetched successfully. GitHub reported `truncated=false`.

- **10 tree entries:** 7 files and 3 directories.
- Files: `README.md`, `AGENTS.md`, four architecture documents, and `docs/roadmap/ROADMAP.md`.
- No Java/Kotlin source, tests, Maven/Gradle build descriptor, migration, workflow, or `.github` directory exists on the inspected default branch.
- No root `pom.xml`, `school-core/pom.xml`, or `school-management/pom.xml`.

This is now a complete inventory of the inspected `main` Git tree, not merely a failed code-search inference. It does not make a claim about unpushed local work or other branches.

## 2. Identity contract — source and test verified

Repository: `andalus-ai/numou-identity`

- Root `pom.xml` includes `numou-identity-contract` as a reactor module.
- `numou-identity-contract/pom.xml` inherits `numou-parent:0.1.0-SNAPSHOT`; its only declared dependency is JUnit in test scope.
- Public type: `tech.kayys.numou.identity.contract.subject.CanonicalSubjectReference`.
- It is a Java record containing `UUID subjectId` and `String subjectType`, with stable lower-case wire codes `person` and `organization`.
- It rejects null IDs/types and unsupported types. Its test verifies stable codes, opaque UUID preservation, and separation of Person from Organization references.
- Its documentation explicitly says it does not establish authentication, principal ownership, tenant membership, representation authority, roles, or permission.
- Contract/schema versions belong to the enclosing API/event envelope, not the identifier.

**Education decision:** use this canonical reference where Education needs a durable reference to a Person or Organization. Do not recreate a Person/Organization profile or reinterpret this reference as proof of login or access rights.

**Packaging caveat:** the Core `numou-bom` currently manages Security and Tenancy artifacts but does not contain `numou-identity-contract`. The Identity root reactor includes the contract module, but no Identity BOM was found in its complete tree. Do not assume the Core BOM manages its version. Artifact publication/resolution remains unverified.

## 3. Security contracts — source and behavior tests verified

Repository: `andalus-ai/numou-security`

### Verified execution context

- `numou-security-spi` contains `CurrentPrincipalContextPort`.
- `current()` returns an `Optional<VerifiedPrincipalContext>`; `require()` fails with `IllegalStateException` when no verified context exists.
- `VerifiedPrincipalContext` contains a Security `Principal` and Foundation `TenantId`.
- Its source says the tenant is present only after Security has resolved and verified request scope. Implementations must not reconstruct identity from headers, raw JWT claims, display names, or caller-provided values.
- The Security principal distinguishes `HUMAN`, `SERVICE`, and `PLATFORM`. Tenant membership is a separate fact; only HUMAN principals carry human tenant memberships.

### Authorization

- Public SPI: `AuthorizationServicePort.authorize(AccessRequest)`.
- `AccessRequest` carries principal, tenant, action, resource type, optional resource ID, and context.
- `ResourceAuthorizationPort` evaluates resource-level policy.
- The inspected `DefaultAuthorizationServiceTest` verifies RBAC denial, tenant-membership denial, resource-level denial, and fail-closed behavior when required resource policy/evaluator is missing or fails. Concrete resource-instance access requires resource-level authorization; collection RBAC-only behavior requires an explicit trusted classifier.

**Education decision:** use Security's verified execution context and authorization ports at the application boundary. Do not create Education authentication, role/permission engines, tenant-header parsing, or fallback allow behavior. A request with no verified context must not silently become an anonymous tenant-scoped operation.

### Identity subject ↔ Security principal binding

Security owns `PrincipalSubjectBinding` and `PrincipalSubjectBindingService`. The inspected service requires a verified HUMAN principal in the verified tenant, a one-time binding proof, Identity-side subject verification, tenant/subject match validation, and versioned revocation. The domain comment explicitly says the binding grants no membership or permissions.

**Education decision:** do not create a parallel account-to-person binding table or service. Education stores canonical subject references for its own student/guardian/educator relationships; Security remains the owner of principal-subject binding and its verification lifecycle.

## 4. Tenancy boundary — correct consumer contract

The Core Tenancy SPI inspected contains repository and provisioning ports; it is not the request-scoped current-tenant context API.

For an authenticated request, the verified context contract currently identified is Security's `CurrentPrincipalContextPort` / `VerifiedPrincipalContext`, which carries the verified `TenantId`. Tenancy owns tenant lifecycle, membership, settings, and provisioning. Do not add `numou-tenancy-spi` merely to read the current request tenant.

A school, campus, class, student, guardian, or educator is not automatically a platform tenant. Education's institution model must be related to the platform tenant only through an explicit deployment/domain mapping.

## 5. Parent and BOM evidence

Fetched from `andalus-ai/numu`:

- `core/parent/pom.xml` defines `tech.kayys.numou:numou-parent:0.1.0-SNAPSHOT`, Java 21, and manages Quarkus BOM version 4.0.2. Its distribution management points to the Core GitHub Packages repository.
- `core/bom/pom.xml` defines `tech.kayys.numou:numou-bom` and imports the shared parent. It manages `numou-security-spi` and `numou-tenancy-spi`, among other platform artifacts, but not `numou-identity-contract`.
- Identity and Security root POMs inherit `numou-parent` with an empty `relativePath`; both import `numou-bom`.
- Security's own BOM also imports `numou-bom`.
- The parent/BOM POMs declare package distribution/repository configuration. This is not proof that the exact snapshot artifacts are currently published or downloadable by an Education consumer.

**Build decision:** Java 21 / Quarkus 4.0.2 is the source-backed baseline in Core's current parent. Education should inherit the shared parent and import the platform BOM only after confirming package availability and consumer resolution. Do not invent a competing parent or copy a legacy relative-parent path.

## 6. Other sibling integrations still unverified at source level

POM coordinates were inspected for Workforce, Document, Notification, Finance, and Budget, but their exact Education-facing Java contracts, event semantics, compatibility, and package publication were not completed in this pass. Keep these as optional integrations and do not add their artifacts to the first Education dependency set without a concrete use case.

## 7. Remaining evidence gates

1. Verify package publication and clean-room resolution of `numou-parent`, `numou-bom`, `numou-identity-contract`, and the selected Security contracts.
2. Inspect Core event envelope, error, audit, idempotency, and tenant propagation contracts before designing Education events and persistence.
3. Inspect exact consumer-facing contracts for Workforce, Document, Notification, Finance, and Budget only when the first vertical slice needs them.
4. Decide Education's smallest build/reactor and version strategy from verified package resolution, not from assumed sibling consistency.

## 8. Current decision

The repository inventory and primary Identity/Security contract semantics are now sufficiently clear to define integration boundaries, but not to implement a production build. **Do not create empty modules or a speculative BOM.** The next practical design step is to define the first school-management vertical slice and its own domain model while keeping external identity, tenant context, and authorization behind the verified platform contracts. Begin executable build work only after package resolution is proven.

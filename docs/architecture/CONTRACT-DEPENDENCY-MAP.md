# Numou Education — Contract Dependency Map

**Status:** preliminary dependency map from inspected Maven descriptors; not an approved dependency list.  
**Version observed:** most inspected capability descriptors use `0.1.0-SNAPSHOT`. Artifact publication and API compatibility have not been verified in a clean Maven environment.

## 1. Candidate platform contracts

| Concern | Repository/module observed | Maven artifact observed | Intended use in Education | Current confidence |
|---|---|---|---|---|
| Canonical subject reference | numou-identity / `numou-identity-contract` | `tech.kayys.numou:numou-identity-contract` | Typed Person/Organization subject reference in Education aggregates and events | Artifact coordinate verified in POM; exact Java API and publication not yet verified |
| Security policy/context ports | numou-security / `security-spi` | `tech.kayys.numou:numou-security-spi` | Security authorization, principal context and policy integration | Artifact coordinate verified in POM; exact consumer API and publication not yet verified |
| Security application services | numou-security / `security-application` | `tech.kayys.numou:numou-security-application` | Application-level authorization/context services where required by the host composition | Artifact coordinate verified in POM; inspect actual public service contract before depending |
| Tenant repository/provisioning ports | numu Core / `core/tenancy/tenancy-spi` | `tech.kayys.numou:numou-tenancy-spi` | Tenant-related integration only where Education genuinely needs tenancy operations; ordinary request context should use the platform's verified context contract | Artifact coordinate verified in POM; do not couple every Education module to tenancy lifecycle APIs |
| Tenant application use cases | numu Core / `core/tenancy/tenancy-application` | `tech.kayys.numou:numou-tenancy-application` | Provisioning or tenant lifecycle orchestration only if a deployment host owns that workflow | Artifact coordinate verified in POM; not a default Education dependency |
| Workforce integration ports | numou-workforce / `workforce-spi` | `tech.kayys.numou:numou-workforce-spi` | Worker/employment integration only where an Education use case needs workforce-owned facts | Artifact coordinate verified in POM; exact public consumer contract and lifecycle boundary need inspection |
| Document application | numou-document / `document/numou-document-application` | `tech.kayys.numou:numou-document-application` | Document lifecycle/evidence integration through the supported application contract | Artifact coordinate verified in POM; package publication and API stability not verified |
| Notification application | numou-notification / `notification-application` | `tech.kayys.numou:numou-notification-application` | Publish notification intents through Notification use cases | Artifact coordinate verified in POM; recipient/intent API needs source inspection |
| Finance billing | numou-finance / `billing` | `tech.kayys.numou:finance-billing` is an aggregator; nested core/extensions own implementation artifacts | Financial obligations/invoice workflow through the actual published billing application contract | Aggregator coordinate verified; do not depend on aggregator as an API without finding the application artifact |

## 2. Do not add these as default dependencies

- Identity adapter or persistence modules: Education should use subject contracts and application-facing APIs, not Identity tables/adapters.
- Security adapter, credential persistence, or password hashing modules: host composition owns runtime wiring; Education uses public Security contracts.
- Tenancy persistence/adapter modules: Core owns tenant data and trusted tenant context.
- Workforce persistence modules: Education must not read workforce tables directly.
- Finance accounting/payment adapters: Finance owns financial execution and persistence.
- Document storage provider modules: Education stores Document references, not storage-provider keys or byte persistence.
- Notification provider modules: Education emits intents; Notification owns provider delivery.
- Physical Access Control adapters unless a deployment explicitly includes campus door/controller integration.

## 3. Build/version caveats discovered

- The Core Maven policy distinguishes `numou-parent` (shared build parent), `numou-bom` (platform/composition catalog), and optional capability-specific BOMs.
- Identity, Security, and Workforce POMs inspected inherit `numou-parent:0.1.0-SNAPSHOT` and use Java 21. Identity and Security document Quarkus 4.0.2 as the current runtime baseline.
- Notification documents Quarkus 4.0.2 / Java 21 and inherits the shared parent.
- Some extracted repositories remain inconsistent: Document's inspected reactor uses the `numou-framework` parent coordinate; Finance's root uses `numou-framework` and the billing aggregator POM explicitly overrides Quarkus to 3.15.1 despite the newer root-level direction. Budget's current root POM still uses a relative parent path into a Core checkout.
- These inconsistencies mean Education must not copy one sibling's POM blindly. Confirm the published parent/BOM coordinates, active platform version, and clean-room resolution before creating the Education root POM.
- A declared dependency coordinate is not evidence that the artifact is published, resolvable, API-stable, or safe for a production consumer.

## 4. Required next contract inspection

Before adding any dependency:
1. Read the Java source and tests for the exact candidate public type, not only the POM description.
2. Confirm whether the contract is intended for external capability consumers or only intra-repository adapters.
3. Check tenant and principal provenance, authorization behavior, idempotency, and failure semantics.
4. Verify the artifact is in the owning capability's release/BOM and can be resolved from a clean local Maven repository.
5. Add only the minimum contract artifacts to the module that needs them; do not make the shared education kernel depend on runtime/security adapters.
6. Add consumer contract tests and document optional host wiring.

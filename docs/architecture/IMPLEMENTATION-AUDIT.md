# Numou Education Implementation Audit

**Audit basis:** recursive Git tree and source/POM inspection of `main` at commit `473f48a560c22bc83b0294133778613f8b1eafe6`. The tree response was not truncated. This is a source inspection, not a local Maven build or runtime verification.

## 1. Repository inventory

The inspected tree contains 365 files and 273 tree entries, including:

- Root Maven reactor and Education BOM.
- Five capability areas: school-core, school-management, LMS, school-madrasah and school-pesantren.
- Domain, SPI, application and adapter layers in the bounded contexts.
- Unit-test source files in all five areas.

| Module | Main Java files | Test Java files |
|---|---:|---:|
| school-core | 19 | 1 |
| school-management | 73 | 4 |
| lms | 50 | 4 |
| school-madrasah | 20 | 2 |
| school-pesantren | 81 | 4 |

No `.github/workflows` files, database migration files, or `src/main/resources` files were found in the inspected tree. The school and pesantren adapter examples inspected are in-memory repositories. Do not interpret the presence of tests as evidence that they pass; no local build/test command was run during this audit.

## 2. Confirmed architecture/documentation defects

### 2.1 Stale README and contributor guidance

The previous README described implementation modules and the Education BOM as proposed/deferred, although all are present in the root reactor and repository tree. The previous AGENTS guide also said to defer school-core without acknowledging the existing implementation.

**Required action:** maintain docs as a description of actual code; mark a module as existing, proposed, deprecated, or deferred explicitly. Do not remove an existing module merely because an earlier design document deferred it.

### 2.2 Merge-conflict markers in architecture

The inspected `docs/architecture/EDUCATION-ARCHITECTURE.md` contained literal `<<<<<<< HEAD`, `=======`, and `>>>>>>> ...` markers and two competing versions of the architecture.

**Required action:** resolve the document into one authoritative architecture. A repository-wide scan for conflict markers should be added to CI.

## 3. High-priority ownership and security findings

### 3.1 Financial state is implemented inside Education

Source inspected:

- `school-management/.../FeeInvoice.java` stores invoice amount, outstanding amount, payment entries, paid/partial/void state, and payment events.
- `IssueFeeInvoiceHandler` creates invoices.
- `RecordFeePaymentHandler` records payment directly against the Education invoice aggregate.
- `school-pesantren/.../SantriWallet.java` stores wallet balance, deposit/spend transactions, daily spend limit and wallet events.
- `DepositToWalletHandler` and `SpendFromWalletHandler` mutate that wallet.

These are financial lifecycles, not merely education fee definitions. They conflict with the documented ownership matrix assigning invoices, receivables, payments, wallets and accounting to `numou-finance`.

**Required action:** stop extending these Education-owned financial state machines. Inspect the actual Finance contracts and define an explicit migration/compatibility plan: Education should own fee/service catalog references and education-specific obligations; Finance should own invoices, receivables, payments, wallet balances and financial transactions. Preserve existing data and public APIs until migration and compatibility behavior are tested. Do not simply delete these classes.

### 3.2 Command tenant IDs are not verified by the inspected handlers

The inspected handlers accept `tenantId` from command objects and compare it with loaded aggregate tenant IDs. The handlers inspected do not inject or call the Security verified-principal context or authorization contracts.

This prevents these handlers, by themselves, from proving that the caller is authenticated, authorized, or entitled to act for the supplied tenant. A matching tenant string/ID is not authorization.

**Required action:** establish a trusted application boundary that derives tenant and actor from Security's verified execution context, authorizes the requested resource/action, and passes trusted context to the use case. Keep repository tenant predicates as an independent defense. Add fail-closed tests for absent context, tenant mismatch, unauthorized actions and cross-tenant lookups. Audit every command handler before treating this as a repository-wide conclusion.

### 3.3 Identity/profile duplication needs a deliberate decision

The inspected `Student` aggregate stores name, gender, birth date, birth place and religion. The inspected `Santri` aggregate stores name, gender, birth date, guardian name and guardian phone, while optionally linking a Student ID.

Some attributes may be legitimate education-specific snapshots or historical facts, but canonical person identity and contact/profile ownership belongs to Identity. The current model does not show an explicit canonical Identity subject reference for these people.

**Required action:** inspect the Identity contract and define which attributes are authoritative Identity profile data, which are education-specific facts, and which historical snapshots are necessary. Prefer canonical subject references and explicit guardian relationships; do not copy contact/profile data without a documented purpose and synchronization rule.

### 3.4 Sensitive identifier value object exposes raw value

The inspected `school-core/.../Nik.java` overrides `toString()` to return the full 16-digit value. That makes accidental logging/string interpolation reveal a sensitive national identifier.

**Required action:** redact `toString()` (or remove the override), provide an explicit narrowly scoped reveal method only if needed, and test that generated representations/logging do not expose the raw value. Review other personal identifier value objects similarly.

## 4. Data integrity and production readiness gaps

- In the inspected SIS enrolment handler, duplicate-class membership is checked before classroom mutation/save. The inspected implementation does not show a durable uniqueness constraint or transaction/locking guarantee; concurrent requests may race.
- Fee invoice and santri wallet operations mutate in-memory aggregates and then save through repository ports. No durable transaction, optimistic-lock adapter, idempotency store or outbox integration was found in the inspected files.
- Classroom capacity and one-class-per-academic-year constraints need persistence-level enforcement, not only in-memory domain checks.
- No database migration or production persistence implementation was found in the inspected tree.
- Domain events exist, but their durable publication and transactional outbox wiring were not established by this repository inspection.
- A POM and BOM exist, but artifact publication, package registry access and clean-room dependency resolution have not been verified.
- Root `pom.xml` inherits `numou-framework` through `../core/framework/pom.xml`; this relative path makes the intended workspace layout relevant. A clean checkout build must be tested explicitly.
- No GitHub Actions workflow was found in the inspected tree.

## 5. Recommended sequence

1. **Reconcile the repository truth:** fix README, architecture, module catalog and agent guidance. Add conflict-marker validation.
2. **Security boundary:** inspect all handlers and wire verified principal/tenant context and resource authorization; add fail-closed tests.
3. **Finance boundary:** inspect actual Finance public contracts; design fee obligation, invoice, payment and santri-wallet migration without data loss.
4. **Identity and privacy:** define canonical subject references, guardian relationships, profile ownership and redaction of NIK and other identifiers.
5. **Persistence and integrity:** select durable adapters, migrations, tenant isolation, transaction boundaries, optimistic locking, uniqueness and idempotency.
6. **Events and audit:** integrate public BusinessEvents/outbox and security audit only where required by real consumers.
7. **Build and CI:** prove clean-room Maven resolution; add reproducible build, unit/integration tests, migration checks and architecture checks.

## 6. Explicit non-claims

This audit does not claim that the repository builds, tests pass, packages are published, runtime authorization is wired elsewhere in the application, or the inspected code is the complete deployed system. Findings about individual handlers are limited to the files inspected. Re-audit the full tree before making broad removals or compatibility-breaking changes.

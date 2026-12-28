# Numou Education Implementation Audit

**Audit basis:** recursive Git tree and source/POM inspection of the post-PR-#6 `main` baseline at commit `7e5829ad7775e6b1f57c4cec79a343761ad1b755), followed by the current Security integration branch. The tree responses were not truncated. This is a source inspection, not a local Maven build or runtime verification.

## 1. Repository inventory

The feature-branch tree contains 671 tracked files, including:

- Root Maven reactor and Education BOM.
- Five domain capability areas plus the shared education-security application integration: school-core, school-management, LMS, school-madrasah, school-pesantren and education-security.
- Domain, SPI, application and adapter layers in the bounded contexts.
- Unit-test source files in all five areas.

| Module | Main Java files | Test Java files |
|---|---:|---:|
| school-core | 19 | 1 |
| education-security | 3 | 2 |
| school-management | 73 | 5 |
| lms | 50 | 5 |
| school-madrasah | 20 | 3 |
| school-pesantren | 81 | 5 |

No `.github/workflows` files or database migration files were found. The new education-security module adds a CDI `beans.xml` descriptor for resource-type provider discovery. The school and pesantren adapter examples inspected are in-memory repositories. Do not interpret the presence of tests as evidence that they pass; no local build/test command was run during this audit.

## 2. Confirmed architecture/documentation defects

### 2.1 Stale README and contributor guidance

The previous README described implementation modules and the Education BOM as proposed/deferred, although all are present in the root reactor and repository tree. The previous AGENTS guide also said to defer school-core without acknowledging the existing implementation.

**Addressed in this PR:** README and AGENTS now describe the persisted modules and explicitly state that school-core exists and requires review rather than silent removal.

### 2.2 Merge-conflict markers in architecture

The inspected `docs/architecture/EDUCATION-ARCHITECTURE.md` contained literal `<<<<<<< HEAD`, `=======`, and `>>>>>>> ...` markers and two competing versions of the architecture.

**Addressed in this PR:** replaced the conflicted content with one coherent architecture. A repository-wide scan for conflict markers should still be added to CI.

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

### 3.2 Command tenant IDs were not verified by the initial handler audit

The inspected handlers accept `tenantId` from command objects and compare it with loaded aggregate tenant IDs. The handlers inspected do not inject or call the Security verified-principal context or authorization contracts.

This prevents these handlers, by themselves, from proving that the caller is authenticated, authorized, or entitled to act for the supplied tenant. A matching tenant string/ID is not authorization.

**Implemented Security boundary on `main` plus this increment:** a shared `education-security` module now provides `EducationAuthorizationGuard`, which obtains `VerifiedPrincipalContext` from `CurrentPrincipalContextPort`, requires the command's tenant assertion to match the verified tenant, and invokes `AuthorizationServicePort` with the verified principal and tenant. It fails closed for absent context, tenant mismatch, policy denial, or policy evaluation failure. It does not expose policy details and does not turn downstream repository errors into denials.

The guard initially covered RegisterSchool, CreateCourse, RegisterMadrasahProfile and RegisterPesantren. The SIS increment added RegisterStudent, CreateClassroom, EnrollStudent, MarkAttendance, OpenReportCard, RecordReportCard and FinalizeReportCard. This increment also secures ScheduleLesson, authorizing both the classroom mutation and teacher resource access, and verifies that the teacher belongs to the classroom's school. The LMS increment adds CreateAssignment, CreateQuiz, EnrollStudentInCourse, GradeSubmission, SubmitAssignment and SubmitQuizAttempt. Together, 18 command handlers now use the shared guard. The provider registers stable kebab-case types for school, student, teacher, classroom, report card, course, assignment, quiz, submission, quiz attempt, madrasah profile and pesantren resources. Collection creation supplies a parent resource context; existing-resource mutations authorize the stable resource type and ID. Student-facing LMS flows additionally authorize access to the student resource. Commands derive persisted tenant IDs from `VerifiedPrincipalContext`; command tenant IDs remain consistency assertions. Tests use explicit verified contexts and cover tenant assertion mismatch. This is still not repository-wide protection: SIS fee flows, Madrasah and Pesantren handlers, and any future/current read/query paths still require handler-by-handler review. The LMS application currently exposes command handlers rather than a separate query-handler set; future query handlers must use the same guard. Existing repository tenant checks remain defense in depth. CDI discovery and the configured `ResourceAuthorizationPort`/collection scope evaluator still require runtime verification. Actor attribution/audit persistence is not yet implemented.

### 3.3 Identity/profile duplication needs a deliberate decision

The inspected `Student` aggregate stores name, gender, birth date, birth place and religion. The inspected `Santri` aggregate stores name, gender, birth date, guardian name and guardian phone, while optionally linking a Student ID.

Some attributes may be legitimate education-specific snapshots or historical facts, but canonical person identity and contact/profile ownership belongs to Identity. The current model does not show an explicit canonical Identity subject reference for these people.

**Required action:** inspect the Identity contract and define which attributes are authoritative Identity profile data, which are education-specific facts, and which historical snapshots are necessary. Prefer canonical subject references and explicit guardian relationships; do not copy contact/profile data without a documented purpose and synchronization rule.

### 3.4 Sensitive identifier value object exposed raw value

The inspected `school-core/.../Nik.java` overrode `toString()` to return the full 16-digit value, allowing accidental logging/string interpolation to reveal a sensitive national identifier.

**Addressed in this PR:** `Nik.toString()` now returns `Nik[REDACTED]`, and a unit test asserts that implicit string conversion does not contain the raw value. The explicit `value()` accessor remains available and must be used only at an authorized integration boundary. Review NISN/NUPTK and other personal identifiers similarly; this change does not claim they are fully protected.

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

1. **Complete Security boundary:** extend the guard to remaining SIS fee workflows and Madrasah/Pesantren commands, and review all read/query paths. Define stable resource/action identifiers and policy fixtures, derive actor attribution from verified principal context, and add fail-closed tests. Eighteen command handlers are now guarded; this is not complete repository-wide coverage.
2. **Finance boundary:** inspect actual Finance public contracts; design fee obligation, invoice, payment and santri-wallet migration without data loss.
3. **Identity and privacy:** define canonical subject references, guardian relationships, profile ownership and redaction of NIK and other identifiers.
4. **Persistence and integrity:** select durable adapters, migrations, tenant isolation, transaction boundaries, optimistic locking, uniqueness and idempotency.
5. **Events and audit:** integrate public BusinessEvents/outbox and security audit only where required by real consumers.
6. **Build and CI:** prove clean-room Maven resolution; add reproducible build, unit/integration tests, migration checks and architecture checks.

## 6. Explicit non-claims

This audit does not claim that the repository builds, tests pass, packages are published, all runtime authorization is wired, or the inspected code is the complete deployed system. The merged Security slice and subsequent feature branches add focused guard tests and verified test-context fixtures, but no Maven build or test command has been run. Findings about individual handlers are limited to the files inspected. Re-audit the full tree before making broad removals or compatibility-breaking changes.

# Numou Education Module Catalog

This catalog records the modules present in the repository tree. Presence in the reactor does not imply production-ready persistence, published artifacts, or complete runtime integration.

| Module | Parent/aggregator artifact | Child artifacts | Main ownership | Optionality / notes |
|---|---|---|---|---|
| `school-core` | `numou-education-core` | single JAR | Education value objects and identifiers | Present and consumed by SIS/LMS-related code; audit shared-kernel scope and sensitive identifier behavior. |
| `education-security` | `numou-education-security-application` | single JAR | Shared application integration with Numou Security verified context and authorization SPI | Shared integration module. Wired into 11 command handlers: four initial creation flows plus RegisterStudent, CreateClassroom, EnrollStudent, MarkAttendance, OpenReportCard, RecordReportCard and FinalizeReportCard. Remaining SIS, LMS, Madrasah and Pesantren commands and all query/read paths still need enforcement. Depends on `numou-security-spi` 0.1.0-SNAPSHOT. Depends on `numou-security-spi` 0.1.0-SNAPSHOT. |
| `school-management` | `numou-school` | `numou-school-domain`, `numou-school-spi`, `numou-school-application`, `numou-school-adapter` | SIS school, student, teacher, classroom, attendance and official academic records | Core school capability. Current adapter implementations inspected include in-memory repositories. Fee invoice/payment functionality is an ownership conflict with Finance. |
| `lms` | `numou-lms` | `numou-lms-domain`, `numou-lms-spi`, `numou-lms-application`, `numou-lms-adapter` | Course, lesson, assignment, submission, quiz and learning activity lifecycle | Can be composed independently where school enrolment integration is not required. Current adapter inventory includes in-memory repositories. |
| `school-madrasah` | `numou-madrasah` | `numou-madrasah-domain`, `numou-madrasah-spi`, `numou-madrasah-application`, `numou-madrasah-adapter` | Madrasah-specific profile, curriculum/practice records | Optional extension; should not be a transitive requirement of SIS/LMS. |
| `school-pesantren` | `numou-pesantren` | `numou-pesantren-domain`, `numou-pesantren-spi`, `numou-pesantren-application`, `numou-pesantren-adapter` | Santri, dormitory, halaqah, hafalan, leave permit and residential lifecycle | Optional extension; current santri wallet implementation conflicts with Finance ownership and must not be extended. |
| `bom` | `numou-education-bom` | BOM POM only | Version alignment for Education artifacts | Present. Does not prove package publication or clean-room resolution. |

## Layer convention

- **domain:** aggregates, value objects, invariants and private domain events.
- **spi:** ports owned by the bounded context.
- **application:** commands, queries and use-case orchestration.
- **adapter:** replaceable implementations of ports.

The current feature-branch tree contains 671 tracked files. Java source inventory: school-core 19 main / 1 test; education-security 2 / 2; school-management 73 / 5; LMS 50 / 5; madrasah 20 / 3; pesantren 81 / 5. These are source-file counts, not a test-coverage or test-pass measure.

## Cross-module rules

1. SIS and LMS must not depend on each other's internal aggregates or persistence.
2. Madrasah and Pesantren must remain optional.
3. Identity, Security, Tenancy, Finance, Workforce, Budget, Document, Notification and Access Control remain canonical ecosystem owners.
4. Do not introduce new Education-owned invoice/payment/wallet state.
5. Do not expand school-core without demonstrated reuse across independent contexts.
6. Add persistence/runtime modules only when their contract and deployment role are clear.
7. Update this catalog whenever module ownership, public artifacts, dependencies or optionality changes.

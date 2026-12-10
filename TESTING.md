# EduVault Automated Testing Guide

## 1. Architecture & Scope Verified

EduVault is a Jakarta Servlet 6.0 / JSP / JDBC web application built on Java 17 and Maven (`pom.xml`), targeting Apache Tomcat 10.1 and MySQL 8:

- `com.eduvault.model`: Immutable records and role/scope enums (`Role`, `Scope`, `Assignment`, `Program`, `Option`, `User`).
- `com.eduvault.dao`: JDBC DAOs using `PreparedStatement` queries (`UserDao`, `RoleDao`, `TokenDao`, `PasswordResetDao`, `StructureDao`, `ProgramDao`, `CourseDao`, `ProgramCourseDao`, `CourseOfferingDao`, `CatalogDao`, `MaterialDao`, `MaterialReportDao`, `ReviewDelegationDao`).
- `com.eduvault.service`: Business rules, validation, and RBAC enforcement (`Policy`, `AuthService`, `AccountService`, `StructureService`, `RoleService`, `CatalogService`, `MaterialService`, `StudentService`, `AuthException`).
- `com.eduvault.util`: Infrastructure utilities (`Db`, `Passwords`, `Tokens`, `Mailer`, `MaterialStorage`).
- `com.eduvault.web`: HTTP filters (`CsrfFilter`, `AccessFilter`), `SessionRegistry`, and servlets (`/`, `/login`, `/register`, `/logout`, `/verify`, `/verify/resend`, `/password/forgot`, `/password/reset`, `/home`, `/student/*`, `/roles`, `/structure`, `/courses`, `/materials/*`, `/health`, and area routes).

### Observed Implementation Status & Differences from Assumed Rules
Testing reflects the actual implemented codebase rather than assumed rules:
1. **Students can submit materials (review-gated):** `MaterialsSubmitServlet` and `MaterialService.submit` allow any authenticated user (including `STUDENT`) to submit materials (`OFFICIAL_MODULE`, `THIRD_PARTY_NOTES`, `PAST_MID_EXAM`, `PAST_FINAL_EXAM`, `VIDEO_LINK`), always starting as `PENDING`. Only a `DEPARTMENT_DEAN` (or course-delegated `INSTRUCTOR` for non-`OFFICIAL_MODULE` types) can approve/reject, and reviewers cannot approve their own submissions.
2. **Saved/bookmarked materials & ratings:** `db/schema.sql` contains legacy `folders`, `bookmarks`, `recent_views`, `reviews`, and `resources` tables, but no Java DAO, service, or servlet implements folders/bookmarks/ratings yet. Student "saving" in the current app works via downloading approved files (`GET /materials/download?id=`) or opening `drive_url` / `external_url`.
3. **Administrative area placeholders:** `/instructor/*`, `/dean/*`, `/college/*`, and `/admin/*` currently route to `AreaServlet` (`/WEB-INF/views/area.jsp`), while full management lives in `/roles`, `/structure`, `/courses`, `/materials/review`, and `/student/*`.
4. **Role promotion:** `Policy.canGrant` permits `COLLEGE_ADMIN` (within their college) to promote active, verified users (including students) to `DEPARTMENT_DEAN` or offering-scoped `INSTRUCTOR`, and allows `DEPARTMENT_DEAN` users to also hold `INSTRUCTOR` on offerings.

### Portability Notes Discovered During Testing
- **ANSI SQL `LIKE` Escaping:** Replaced MySQL-specific `ESCAPE '\\'` in `CourseDao.search` and `MaterialDao.searchApproved` with standard SQL `ESCAPE '!'` (escaping `!`, `%`, `_`) so `LIKE` queries behave identically across MySQL and H2.
- **MySQL-Specific Date Interval SQL:** `TokenDao` and `PasswordResetDao` use MySQL-specific `UTC_TIMESTAMP() + INTERVAL ? MINUTE` and `TIMESTAMPDIFF(SECOND, ...)` syntax unsupported by H2's parser. Both DAOs are unit-tested with Mockito (`TokenAndResetDaoUnitTest`).

---

## 2. Testing Stack & Technologies

Configured in `pom.xml` (compatible with Java 17–25; verified on Java 17):
- **JUnit Jupiter `5.11.4`** (`junit-jupiter`)
- **Mockito `5.14.2`** (`mockito-core`, `mockito-junit-jupiter`)
- **H2 `2.3.232`** (`test` scope, `MODE=MySQL;DATABASE_TO_UPPER=FALSE;CASE_INSENSITIVE_IDENTIFIERS=TRUE;IGNORECASE=TRUE`)
- **Maven Surefire `3.5.2`** for isolated `*Test` unit suites
- **Maven Failsafe `3.5.2`** for `*IT` database, service, RBAC, and end-to-end suites
- **JaCoCo `0.8.13`** (`prepare-unit-agent`, `prepare-it-agent`, `merge-results`, `report`)

Browser automation (Selenium) was omitted to keep dependencies lean and because the project does not ship an embedded servlet container or browser driver; full end-to-end HTTP journeys run directly through `CsrfFilter -> AccessFilter -> Servlets -> Services -> DAOs -> MaterialStorage -> H2`.

---

## 3. Directory Layout & Test Categories

```text
src/test/
├── resources/
│   └── sql/
│       └── test-schema-h2.sql                # Idempotent H2 (MODE=MySQL) DDL + FIELD/UTC_TIMESTAMP aliases
└── java/com/eduvault/
    ├── testutil/
    │   ├── TestDatabase.java                 # Safety guard + TRUNCATE reset + test upload cleanup
    │   ├── TestFixtures.java                 # Standard SE baseline seed (COT > SE > BSc-SE + all 5 roles)
    │   └── ServletMocks.java                 # Jakarta HttpServletRequest/Response/Session/ServletContext mocks
    ├── unit/                                 # Maven Surefire (*Test)
    │   ├── dao/TokenAndResetDaoUnitTest.java
    │   ├── model/RoleAndModelTest.java
    │   ├── service/AccountServiceUnitTest.java
    │   ├── service/AuthServiceUnitTest.java
    │   ├── service/PolicyTest.java
    │   ├── util/MaterialStorageTest.java
    │   ├── util/PasswordsTest.java
    │   ├── util/TokensTest.java
    │   └── web/
    │       ├── AccessFilterTest.java
    │       ├── AdminServletsTest.java
    │       ├── AuthAndAccountServletsTest.java
    │       ├── CsrfFilterTest.java
    │       ├── PortalServletsTest.java
    │       └── SessionRegistryTest.java
    └── integration/                          # Maven Failsafe (*IT)
        ├── db/
        │   ├── SchemaAndConstraintsIT.java
        │   ├── StructureAndCatalogDaoIT.java
        │   └── UserAndMaterialDaoIT.java
        ├── service/
        │   ├── AccountAndStudentIntegrationIT.java
        │   ├── MaterialWorkflowIntegrationIT.java
        │   └── RoleAndCatalogIntegrationIT.java
        └── e2e/
            └── EduVaultJourneysIT.java
```

### Coverage by Layer
- **Unit (`40` tests):** `Passwords` PBKDF2 hashing & verification, `Tokens` SHA-256 & URL tokens, `MaterialStorage` extension/MIME matching, size limits, path-traversal prevention, duplicate hashes, `Policy` RBAC rules, `AuthService`, `AccountService`, `TokenDao`, `PasswordResetDao`, `CsrfFilter`, `AccessFilter`, `SessionRegistry`, and all servlets (`Auth`, `Account`, `Portal`, `Material`, `Admin`, `Health`).
- **Database (`10` tests):** FK integrity, unique constraints, transaction/rollback behavior, SQL injection resistance (`%' OR '1'='1`), structure/course/offering CRUD, catalog queries, user/material search and lifecycle DAOs.
- **Service, RBAC & Account Workflows (`7` tests):** Multi-role grant/revoke boundaries across departments/colleges, course placement year/semester bounds, submission/delegation/approval/rejection/official/report/deprecation workflows with `activity_logs` audit assertions, profile updates, password changes, single-use password reset tokens, and email-enumeration prevention.
- **End-to-End Journeys (`1` multi-stage test):** Full HTTP filter-to-database workflow simulating registration validation, verified login, student material browsing/submission, dean-instructed delegation, instructor approval boundaries, dean official approval, student search & download, student report & deprecation, and college admin promoting a student to `INSTRUCTOR`.

---

## 4. Test Data & Production Safety Guarantees

- **Production DB isolation:** `pom.xml` configures Surefire and Failsafe with isolated in-memory H2 JDBC URLs (`jdbc:h2:mem:eduvault_unit...` and `jdbc:h2:mem:eduvault_it...`). Furthermore, `TestDatabase.reset()` inspects `Connection.getMetaData().getURL()` and refuses to run if the target database is not H2 (`jdbc:h2:mem:eduvault_*`).
- **No external emails or stray files:** Tests configure blank `SMTP_USER`/`SMTP_PASSWORD` (triggering `Mailer` DEV MODE logging) and route uploads to `target/test-uploads` (`EDUVAULT_UPLOAD_DIR`), cleaned between integration tests.
- **Repeatable state:** Every integration test starts from `TestDatabase.reset()` (`TRUNCATE TABLE ... RESTART IDENTITY`), ensuring order independence and using synthetic `@test.eduvault.local` / `@edu.local` fixtures.

---

## 5. Maven Commands

Run all commands from the project root (`eduvault-java`):

```powershell
# Full build, unit tests, WAR package, integration/E2E tests, and merged JaCoCo report
mvn clean verify

# Unit tests only (*Test)
mvn test

# Integration & E2E tests only (*IT, requires compiled test classes)
mvn test-compile failsafe:integration-test failsafe:verify

# Single unit test class (quote -D args in PowerShell 5.1)
mvn test "-Dtest=PolicyTest"

# Single integration test class (quote -D args in PowerShell 5.1)
mvn test-compile failsafe:integration-test failsafe:verify "-Dit.test=EduVaultJourneysIT"

# Build WAR without running tests
mvn package -DskipTests
```

---

## 6. Accessing Test & Coverage Reports

After running `mvn clean verify`:
- **JaCoCo HTML Coverage Report:** `target/site/jacoco/index.html`
- **JaCoCo CSV Summary:** `target/site/jacoco/jacoco.csv`
- **Surefire Unit Reports (XML/TXT):** `target/surefire-reports/`
- **Failsafe Integration & E2E Reports (XML/TXT):** `target/failsafe-reports/` (`failsafe-summary.xml`)

---

## 7. Latest Verified Execution Report (`mvn clean verify`)

- **Command:** `mvn clean verify` (Java `17.0.20.1`, Maven `3.10.0`, JaCoCo `0.8.13`)
- **Result:** `BUILD SUCCESS` (total time `05:30 min`)
- **Test Counts:**
  - **Surefire Unit Tests:** `40` run, `0` failures, `0` errors, `0` skipped (`14` test classes, `57.8 s` suite time)
  - **Failsafe Integration & E2E Tests:** `18` run, `0` failures, `0` errors, `0` skipped (`7` test classes, `149.82 s` suite time)
  - **Combined Total:** `58` tests, `0` failures, `0` errors, `0` skipped
- **Merged JaCoCo Coverage (`63` analyzed classes):**
  - **Overall:** Instruction `80.92%` (`11,055/13,661`) | Line `79.82%` (`2,298/2,879`) | Branch `62.43%` (`801/1,283`) | Method `84.38%` (`351/416`)

| Package | Classes | Instruction | Branch | Line | Method |
| --- | ---: | ---: | ---: | ---: | ---: |
| `com.eduvault.model` | 6 | 100.0% (218/218) | 100.0% (4/4) | 100.0% (32/32) | 100.0% (19/19) |
| `com.eduvault.dao` | 13 | 89.7% (3859/4301) | 61.0% (244/400) | 90.0% (838/931) | 93.2% (109/117) |
| `com.eduvault.util` | 7 | 81.2% (791/974) | 70.2% (87/124) | 79.1% (155/196) | 93.1% (27/29) |
| `com.eduvault.service` | 14 | 78.2% (4319/5526) | 60.8% (343/564) | 77.6% (851/1097) | 71.5% (113/158) |
| `com.eduvault.web` | 23 | 70.7% (1868/2642) | 64.4% (123/191) | 67.7% (422/623) | 89.2% (83/93) |

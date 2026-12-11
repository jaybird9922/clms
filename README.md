# Dijla — Clinical Laboratory Management System (CLMS)

SFWE 403 semester project · Team SXFT15 · Sarah Al Janabi, Jay Schraml

A web-based system for a clinical laboratory: staff and portal accounts with password
sign-in and lockout, patient records, test entry, sample collection with one-time barcode
labels, analyzer result import, result validation, inventory with purchase orders and
alerts, point of sale with signatures and receipts, and financial, inventory and
operational reports.

## Run it

**Option A: everything in Docker** (needs Docker Desktop)

```bash
docker compose down -v           # first time after upgrading from MVP 1: wipes the old database
docker compose up --build
```

Open http://localhost:8080 and sign in with one of the demo accounts below.

**Option B: database in Docker, app from your IDE**

```bash
docker compose up -d db          # Postgres on localhost:5434
mvn spring-boot:run              # or run ClmsApplication in IntelliJ / VS Code
```

**Tests** (in-memory H2 database, no Docker needed):

```bash
mvn test
```

Demo data loads automatically the first time the app starts with an empty database.
To reset it: `docker compose down -v`.

### Demo accounts

| Username | Password | Role | Try |
|---|---|---|---|
| `mmanager` | `Manager#1` | Laboratory Manager | Staff accounts and unlock, inventory and purchase orders, notifications, reports, activity log |
| `ccollector` | `Collect#1` | Specimen Collector | Collect samples: check stock, print barcode |
| `ttech` | `Tech#1` | Laboratory Technician | Analyzer results import, validate results, operational report |
| `ccashier` | `Cashier#1` | Cashier | Point of sale, receipts |
| `drlee` | `Provider#1` | Healthcare Provider | Results inbox, review with a note, order a test |
| `agarcia` | `Patient#1` | Patient | My results, billing |

New accounts get a temporary password and must create their own at first sign-in.
Five wrong passwords lock an account; only the manager can unlock it.

### Database login

| Database | Host / URL | Database name | Username | Password |
|---|---|---|---|---|
| PostgreSQL (Docker) | `localhost:5434` from your machine; `db:5432` inside Docker | `clmsdb` | `clms` | `clms` |
| H2 (tests only) | `jdbc:h2:mem:clmstest` (in memory) | `clmstest` | `sa` | *(empty)* |

To open the Postgres database from a terminal: `docker compose exec db psql -U clms -d clmsdb`.
The app reads `DB_URL`, `DB_USER` and `DB_PASSWORD` from the environment and falls back
to the values above.

## Architecture

Client-server web application with a three-layer backend.

```
Browser (HTML/CSS, small JS for the signature pad)
   │  HTTP
   ▼
Presentation   Spring MVC controllers (web/) + Thymeleaf templates
   │           SessionAuthInterceptor: signed-in, active, unlocked user on every page;
   │           temporary passwords must be replaced first
   ▼
Business       Services (service/): AuthService, TestOrderService, InventoryService,
   │           SaleService, ReportService, ...
   │           AccessPolicy + Permission: role-based access control (RBAC)
   │           ActivityLogService: transaction and test activity log
   │           util/: HL7 result parser, Code 39 barcode, PBKDF2 password hashing
   ▼
Data           Spring Data JPA repositories (repository/) → Hibernate
   │
   ▼
PostgreSQL 16  (Docker container)
```

**Patterns:** MVC, layered architecture, Repository, Dependency Injection,
Front Controller (Spring DispatcherServlet), Interceptor (sign-in check),
RBAC permission table (`Permission` enum maps each SRS rule to the roles allowed).

**Modules:** Accounts and sign-in · Patients · Tests and samples · Analyzer results ·
Inventory and purchasing · Point of sale · Reports · Provider portal · Patient portal ·
Activity log · Lab info

## Technology

| Area | Choice |
|---|---|
| Language | Java 17 or newer |
| Framework | Spring Boot 3.5 (Spring MVC, Spring Data JPA, Bean Validation) |
| UI | Thymeleaf server-rendered HTML, custom CSS (Dijla style), Nunito / Gowun Batang / Jua |
| Database | PostgreSQL 16 (H2 in-memory for tests) |
| ORM | Hibernate / JPA |
| Security | Salted PBKDF2-SHA256 password hashes, session sign-in, lockout after 5 failures |
| Build | Maven |
| Containers | Docker, Docker Compose |
| Tests | JUnit 5, Spring MockMvc |
| Tools | GitHub, Jira, IntelliJ / VS Code |

## Visual design

Carried over from the Dijla front-end demo: a cherry and pink stationery palette, a pink
top bar with a scalloped edge and the "dijla" blood-drop logo, hand-drawn menu icons,
rounded panels, pill-shaped "jelly" buttons, and colored status pills (pending, collected,
completed, validated; normal or outside the range; ready, expiring, low, expired).
Type: Nunito for text, Gowun Batang for headings, Jua for the logo and big numbers.
All fonts are self-hosted (SIL OFL) so the app works offline.

## Requirements (ConOps section 6)

| SRS | Requirement | Where |
|---|---|---|
| 6.1.1 | Store lab info | Lab information (manager edits) |
| 6.1.2 | GUI | Whole app |
| 6.1.3 | User types | Six roles in `UserRole` |
| 6.1.4 | Patient accounts with insurance | Patients › New / Edit (all lab staff) |
| 6.1.5 | Patient deletion | Patient page › Delete (collector, manager) |
| 6.2.1 | Manager creates staff accounts | Staff accounts › New account |
| 6.2.2 | Log in with the manager-created account | Sign-in page |
| 6.2.3 | Create a password at first sign-in | Forced after signing in with a temporary password |
| 6.2.4 | Change password | Change password (left menu) |
| 6.2.5 | Authentication for all users | Username and password for staff, providers and patients |
| 6.2.6 | Lock out after 5 attempts, email manager | Lockout + manager notification and email record |
| 6.2.7 | Only the manager unlocks | Staff accounts › Unlock |
| 6.3.1 | Accept walk-in tests | Tests › Enter a test › Brought in by patient |
| 6.3.2 | Enter phoned-in tests with all Oct 1 fields | Tests › Enter a test; test report page shows every field |
| 6.3.3 | Collectors check availability | Collect samples › Check stock; Check availability |
| 6.3.4 | Collectors print the barcode once | Collect samples › Print barcode |
| 6.3.5 | Track samples per patient, read analyzer .txt files | Patient page history; Analyzer results › Import |
| 6.3.6 | Activity log for every test | Activity log: SAMPLE_COLLECTED and RESULT_IMPORTED entries |
| 6.3.7 | Block expired reagents, kits, consumables | Collection and result import refuse expired items |
| 6.4.1 | Update inventory when a test is filled | Collection uses one reagent and one tube |
| 6.4.2 | Notify manager of low stock (< 20%) by machine | Manager worklist |
| 6.4.3 | Only the manager orders supplies | Inventory › Order more |
| 6.4.4 | Update inventory when supplies arrive | Purchase orders › Mark received; Receive |
| 6.4.5 | Manager records usage | Inventory › Use |
| 6.4.6 | Notify manager of items expiring within 30 days | Manager worklist |
| 6.4.7 | Remove inventory and log it | Inventory › Remove stock (reason required) |
| 6.5.1 | Log logins, logouts, purchases, inventory updates | Activity log |
| 6.5.2 | Financial reports for a period | Reports › Financial |
| 6.5.3 | Inventory reports for a period | Reports › Inventory |
| 6.5.4 | Turnaround, machine performance, maintenance | Reports › Operational (technicians) |
| 6.6.1 | Process test purchases | Point of sale |
| 6.6.2 | Customer signature for all samples | Signature pad or paper-slip checkbox, required |
| 6.6.3 | Generate and print receipts | Receipt page › Print receipt |
| 6.6.4 | Cash, debit and credit | Point of sale › Payment method |

## AI assistance

Parts of this codebase were generated with **Claude (Anthropic)**, an AI coding assistant.

- **What was AI-generated:** most of the Java source (`src/main/java`), the JUnit tests
  (`src/test/java`), the Thymeleaf templates, `app.css`, `pos.js`, and this README were
  drafted with Claude, working from the team's ConOps/SRS requirements and the Dijla
  front-end demo.
- **How it is marked:** every Java file starts with a header comment noting AI
  generation; `app.css` and `pos.js` carry a one-line note. Every commit made with
  Claude's help has a `Co-Authored-By: Claude` trailer in the Git history.
- **Team responsibility:** the team set the requirements, architecture and visual
  direction, reviewed the generated code, and ran the tests.

The lockout email (6.2.6) is recorded with the manager's address and shown on the manager's
worklist; connecting a mail server would only change `NotificationService.emailManagers`.

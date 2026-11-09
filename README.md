# CLMS — Clinical Laboratory Management System (MVP 1)

SFWE 403 semester project · Team SXFT15 · Sarah Al Janabi, Jay Schraml

A web-based system for a clinical laboratory: lab information, staff accounts by role,
patient accounts with insurance, and reagent / test kit / consumable inventory with
low-stock and expiration alerts.

## Run it

**Option A: everything in Docker** (needs Docker Desktop)

```bash
docker compose up --build
```

Open http://localhost:8080 and pick an account on the sign-in page.

**Option B: database in Docker, app from your IDE**

```bash
docker compose up -d db          # Postgres on localhost:5434
mvn spring-boot:run              # or run ClmsApplication in IntelliJ / VS Code
```

**Tests** (use an in-memory H2 database, no Docker needed):

```bash
mvn test
```

Demo data loads automatically the first time the app starts with an empty database.
To reset it: `docker compose down -v`.

### Demo accounts

| Account | Role | What to show |
|---|---|---|
| Maria Manager | Laboratory Manager | Staff accounts, lab info edit, inventory actions, alerts, activity log |
| Carlos Collector | Specimen Collector | Check availability, create/delete patients |
| Tara Technician | Laboratory Technician | Edit patients, view inventory; delete is blocked |
| Chris Cashier | Cashier | Patients only |

## Visual design

Colors follow blood-collection tube caps, the color code lab staff already know:
lavender for primary actions, red for expired or destructive, gold for low stock or
expiring, green for ready. Status markers are drawn as small tube caps. The typeface is
Atkinson Hyperlegible (self-hosted, SIL OFL), chosen because it keeps 0/O and 1/l/I
distinct in patient IDs and lot numbers.

## Architecture

Client-server web application with a three-layer backend.

```
Browser (HTML/CSS)
   │  HTTP
   ▼
Presentation   Spring MVC controllers (web/) + Thymeleaf templates
   │           SessionAuthInterceptor: requires a signed-in user on every page
   ▼
Business       Services (service/): PatientService, InventoryService, ...
   │           AccessPolicy + Permission: role-based access control (RBAC)
   │           ActivityLogService: transaction log
   ▼
Data           Spring Data JPA repositories (repository/) → Hibernate
   │
   ▼
PostgreSQL 16  (Docker container)
```

**Patterns:** MVC, layered architecture, Repository, Dependency Injection,
Front Controller (Spring DispatcherServlet), Interceptor (session sign-in check),
RBAC permission table (`Permission` enum maps each SRS rule to the roles allowed).

**Modules:** Lab Info · User Accounts · Patients · Inventory · Activity Log

## Technology

| Area | Choice |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.5 (Spring MVC, Spring Data JPA, Bean Validation) |
| UI | Thymeleaf server-rendered HTML, custom CSS |
| Database | PostgreSQL 16 (H2 in-memory for tests) |
| ORM | Hibernate / JPA |
| Build | Maven |
| Containers | Docker, Docker Compose |
| Tests | JUnit 5, Spring MockMvc |
| Tools | GitHub, Jira, IntelliJ / VS Code |
| OS | Developed on Windows/macOS, runs in Linux containers |

## MVP 1 scope (SRS requirements)

| SRS | Requirement | Status |
|---|---|---|
| 6.1.1 | Store lab info | Done |
| 6.1.2 | GUI | Done |
| 6.1.3 | User types | Done |
| 6.1.4 | Patient accounts (with insurance) | Done |
| 6.1.5 | Patient deletion (collector / manager only) | Done |
| 6.2.1 | Only manager creates staff accounts | Done |
| 6.2.2 | User log in | Simplified: account selection, no password |
| 6.3.3 | Reagent availability (collector) | Done |
| 6.3.7 | Block use of expired items | Done for inventory use |
| 6.4.2 | Low-stock (< 20%) notification | Done (dashboard) |
| 6.4.4 | New supply received | Done |
| 6.4.5 | Update inventory on use | Done |
| 6.4.6 | Expiring within 30 days notification | Done (dashboard) |
| 6.4.7 | Remove inventory + log | Done |
| 6.5.1 | Transaction logging | Done for logins, patients, staff, inventory |

**Planned for MVP 2:** passwords and authentication (6.2.3–6.2.7), test entry and
machine result file import (6.3.1, 6.3.2, 6.3.5, 6.3.6), inventory update when a test
is filled (6.4.1), chemical orders (6.4.3), reports (6.5.2–6.5.4), purchasing and POS (6.6).

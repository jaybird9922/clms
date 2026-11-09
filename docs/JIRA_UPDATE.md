# Jira update for MVP 1 (project SXFT15)

Match these to your existing issue keys; titles may differ slightly from what's on the board.
Story points are suggestions. Keep the ones you already estimated.

## 1. Mark as Done (fix version: MVP 1)

| Story | SRS | Pts | Notes for the ticket |
|---|---|---|---|
| Store laboratory information | 6.1.1 | 2 | View for everyone, edit for manager |
| Web GUI + navigation shell | 6.1.2 | 3 | Left-side menu by role, worklist home page |
| Support user types | 6.1.3 | 1 | 6 roles in `UserRole` |
| Manager creates staff accounts | 6.2.1 | 3 | Create + activate/deactivate, unique username |
| User log in / log out | 6.2.2 | 2 | **MVP 1 version**: pick account, session-based. Add comment: "Passwords deferred to MVP 2" |
| Create / update patient accounts | 6.1.4 | 5 | Validation, insurance required, search |
| Delete patient (collector/manager) | 6.1.5 | 2 | 403 for other roles |
| Inventory list + add item | 6.4 (base) | 3 | Lot, machine, qty, full-stock level, expiry |
| Receive new supply | 6.4.4 | 1 | |
| Record inventory usage (manager) | 6.4.5 | 1 | Blocks expired lots |
| Remove inventory with reason | 6.4.7 | 2 | Logged |
| Low-stock notification (< 20%) | 6.4.2 | 2 | Worklist alert for manager |
| Expiring-soon notification (30 days) | 6.4.6 | 2 | Worklist alert for manager |
| Reagent availability check (collector) | 6.3.3 | 2 | |
| Activity / transaction log | 6.5.1 | 3 | Logins, patients, staff, inventory |

**Done total: 34 pts** (adjust to your real estimates)

### Tasks/sub-tasks to add and close (show the engineering work)
- Set up Spring Boot project, Maven, Git repo
- Docker Compose with PostgreSQL
- JPA entities and repositories
- RBAC `Permission` table + `AccessPolicy`
- Demo seed data
- Unit tests (inventory rules, permissions) and MockMvc tests (login, patients, staff, inventory)
- Record MVP 1 demo video

## 2. Move to MVP 2 (change fix version, back to backlog)

| Story | SRS | Reason |
|---|---|---|
| Create password on first login | 6.2.3 | Auth deferred (MVP scope decision) |
| Change password | 6.2.4 | Auth deferred |
| User authentication | 6.2.5 | Auth deferred |
| Lock out after 5 attempts + email manager | 6.2.6 | Auth deferred |
| Manager unlocks account | 6.2.7 | Auth deferred |
| SXFT15-15 Read machine result files (split into 3) | 6.3.5 | Not started, see recovery plan |
| Accept walk-in tests / manual test entry | 6.3.1, 6.3.2 | Depends on test model |

**Split SXFT15-15** into: *Parse HL7-style result .txt file* (3), *Match barcode to sample/test and store result* (3), *Show test history on patient* (2).

## 3. Housekeeping
- Delete placeholder issue **SXFT15-1 "test"**.
- Fix sprint dates: Sprint 1 Oct 18 – Nov 1, Sprint 2 Nov 1 – Nov 15.
- Project settings → **URL**: paste the GitHub repo link.
- Every Done story: assignee set, story points set, linked to fix version **MVP 1**.
- Log hours on the hours sheet and compare to the COCOMO estimate (~3.5 PM).

## 4. Metrics to check before submitting
- **Velocity chart** (Reports → Velocity): committed vs. completed per sprint.
- **Burndown** for the active sprint: should step down as stories move to Done.
- **Release report** for MVP 1: % done; remaining issues should be only the ones moved to MVP 2.

---

## Written plan: getting back on track

MVP 1 delivered lab information, user types and staff account creation, patient accounts,
and the inventory basics (availability checks, receiving, usage, removal, and low-stock
and expiration alerts). Two areas planned for MVP 1 were not finished: secure sign-on
(passwords, lockout and unlock) and reading machine result files.

**Secure sign-on.** We made a deliberate scope decision to replace password login with
account selection for MVP 1, so the core lab workflows could be built and demonstrated
first. The sign-in check is isolated in one interceptor and one controller, so adding
Spring Security with passwords, first-login password creation, the 5-attempt lockout,
the manager email and manager unlock will not require changes to the other modules.
These five stories (6.2.3–6.2.7) move to the first sprint of MVP 2.

**Machine result files.** SXFT15-15 was an 8-point story that was too large and risky.
We are splitting it into three smaller stories: parsing the result file, matching each
result to its sample and test, and showing test history on the patient. We will build a
set of sample result files in the SRS format first so the parser can be tested against them.

**Process changes.**
- Sprint 3 (Nov 15 – Nov 29): authentication stories + result file parser.
- Sprint 4 (Nov 29 – Dec 13): test entry, test tracking, inventory update on test, reports.
- Work split evenly by points each sprint, with each member reviewing the other's pull requests.
- Mid-sprint check-in every Wednesday on Discord. Anything at risk gets re-scoped then, not at sprint end.
- Hours logged weekly against the COCOMO estimate.

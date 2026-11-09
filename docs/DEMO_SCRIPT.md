# MVP 1 demo video script (target 4:30)

Before recording: `docker compose down -v && docker compose up --build` so the demo data
is fresh. Have the 3 intro slides ready (content below). Narrator on camera
(webcam overlay in OBS / Zoom / Teams recording is fine).

## 0:00 – 1:00 · Intro (on camera + slides)

**Slide 1: Team.** "We're team SXFT15, Sarah Al Janabi and Jay Schraml. This is MVP 1 of
our Clinical Laboratory Management System."

**Slide 2: Architecture.** "It's a client-server web app in three layers. Spring MVC
controllers and Thymeleaf pages in the presentation layer. Services in the business
layer, including a role-based permission table that maps each SRS rule to the roles
allowed. Spring Data JPA repositories in the data layer, backed by PostgreSQL. Patterns
are MVC, layered architecture, repository, dependency injection, and an interceptor
that checks sign-in on every request. The modules are lab info, user accounts, patients,
inventory, and the activity log."

**Slide 3: Technology.** "Java 21, Spring Boot 3.5, Thymeleaf, Hibernate, PostgreSQL 16,
Maven, and Docker Compose. Tests use JUnit 5 and MockMvc. Code is on GitHub and work is
tracked in Jira."

## 1:00 – 1:30 · Sign in + worklist (Maria Manager)
- Sign-in page: "MVP 1 uses account selection. Passwords and lockout come in MVP 2."
- Sign in as **Maria Manager**. Worklist: point at "inventory items need attention" (expired, expiring, low stock) and the patient search.

## 1:30 – 2:15 · Lab info + staff accounts (Manager)
- Lab information → Edit → change working hours → Save.
- Staff accounts → New account → create a Specimen Collector → show it in the list.
- Try submitting a duplicate username to show validation.

## 2:15 – 3:15 · Inventory (Manager)
- Inventory list: stock counts with percentages, and the Status column (Ready, Low stock, Expiring, Expired).
- **Receive** 50 on Glucose Reagent → its status changes from Low stock to Ready.
- **Use** 2 on Rapid Strep Test Kit → error: expired, cannot be used.
- Open **Remove lot** on the expired Rapid Strep kit, enter reason "expired", Remove.
- Add item → fill the form quickly (speed up in editing).
- Activity Log → show the entries just created.

## 3:15 – 4:00 · Patients (Collector, then Technician)
- Sign out, sign in as **Carlos Collector**.
- Check Availability → search "glucose".
- Patients → New patient → submit empty once to show validation → fill in and save.
- Edit the patient's phone → save. Delete a patient (collector is allowed).
- Sign in as **Tara Technician** → open a patient → no Delete button. Try `/staff` in the address bar → Access denied.

## 4:00 – 4:30 · Wrap-up (on camera)
"That's MVP 1: lab info, user types and staff accounts, patient accounts, and inventory
with alerts and an activity log. Unit and MockMvc tests cover the permission and inventory
rules. In MVP 2 we'll add password authentication with lockout, test entry, machine result
file import, and reports."

## Editing checklist
- Auto-captions: Clipchamp, CapCut, or upload unlisted to YouTube and fix the auto captions. Fix "CLMS", "Thymeleaf", "PostgreSQL".
- Cut any pause over 3 seconds (page loads, typing).
- Speed up form filling to 2x.
- Final length 4:00 – 5:00.

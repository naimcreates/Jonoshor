# JONOSHOR (জনস্বর)

JONOSHOR is a public issue tracking system for Bangladesh. Citizens submit
issues, an admin approves them, and everyone can follow the issue status and
timeline. Citizens can also submit claims, and verifiers check those claims
and give a verdict with evidence. All demo data in this project is fictional.

The interface is available in Bangla and English.

## What is done

**Phase 1 — Issue core**

- Register, login, and JWT-based security
- Submit, edit, search, filter, and sort issues (district, type, status)
- Admin approval queue: approve or reject with a reason
- Issue status flow with a public timeline
- Roles: CITIZEN, VERIFIER, OFFICIAL, ADMIN

**Phase 2 — Trust and evidence**

- Claims: submit a claim, optionally linked to an issue
- Verification: a verifier starts the review, then gives a verdict
  (VERIFIED, FALSE, or MISLEADING) with level, reason, and source links
- Verdict history and a public correction log when a verdict changes
- Evidence upload (file up to 10 MB) for claims and issues
- Sources with a reliability score that changes with verdicts
- Reports and moderation: users can report content, admin can hide it

Phase 3 and Phase 4 are not part of this build.

## Tech stack

- Java 25, Spring Boot 4.2, Maven
- Spring MVC, Spring Data JPA, Spring Security, Jakarta Validation
- MySQL, BCrypt password hashing, stateless JWT
- React 19 + TypeScript (Vite), Bootstrap 5
- The built frontend is served by Spring Boot, so one jar runs everything

## Run the full system

You need JDK 25 and MySQL.

1. Start MySQL and create the database (tables are created by the app):

   ```sql
   CREATE DATABASE jonoshor CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. Run the app from the project folder.

   Ubuntu / Linux:

   ```bash
   sudo systemctl start mysql
   DB_PASSWORD=your-mysql-password ./mvnw spring-boot:run
   ```

   Windows PowerShell:

   ```powershell
   $env:DB_PASSWORD="your-mysql-password"; .\mvnw.cmd spring-boot:run
   ```

   If your MySQL root user has no password, just run `./mvnw spring-boot:run`
   (Windows: `.\mvnw.cmd spring-boot:run`). The default DB user is `root`;
   set `DB_USERNAME` if yours is different.

3. When the console shows `Started JonossorApplication`, open
   http://localhost:8080

In VS Code: install the Extension Pack for Java, open the project folder,
open a terminal (Terminal → New Terminal), and run the same command.

## Run only the frontend

You need Node.js. If it is missing:

- Ubuntu: `curl -fsSL https://deb.nodesource.com/setup_lts.x | sudo -E bash -`
  then `sudo apt install -y nodejs`
- Windows: `winget install OpenJS.NodeJS.LTS`, then reopen the terminal

Then, in both systems:

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. The page updates live when you change code.
Login and data need the backend running on port 8080; for design-only work
the frontend can run alone.

After frontend changes, build it into the backend so the jar serves the
new version:

```bash
cd frontend
npm run build
```

Then copy everything from `frontend/dist/` into
`src/main/resources/static/` (replace the old files).

## Demo accounts

On first run with an empty database, the app creates demo users and demo
data. Passwords are stored as BCrypt hashes.

| Email | Password | Role |
| --- | --- | --- |
| admin@jonoshor.com | Admin@12345 | ADMIN |
| verifier@jonoshor.com | Verifier@12345 | VERIFIER |
| citizen@jonoshor.com | Citizen@12345 | CITIZEN |

Demo issues, organisations, and source links are fictional.

## Database file

`database/jonoshor.sql` contains the full Phase 1 + Phase 2 schema
(9 tables). You can import it with phpMyAdmin if you want to create the
tables yourself. This is optional — the app also creates the tables on
first run, and demo data comes from the seeder, not from the SQL file.

## API summary

All endpoints are under `/api` and use JSON. Send the JWT as
`Authorization: Bearer <token>` for protected endpoints.

| Method | Path | Access | Purpose |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | Public | Register a citizen, returns token |
| POST | `/api/auth/login` | Public | Login, returns token |
| GET | `/api/auth/me` | Logged in | Current user |
| GET | `/api/issues` | Public | Search, filter, sort, paginate issues |
| GET | `/api/issues/{id}` | Public / owner / admin | Issue details |
| POST | `/api/issues` | Logged in | Submit issue (starts as PENDING_APPROVAL) |
| PUT | `/api/issues/{id}` | Owner / admin | Edit issue |
| DELETE | `/api/issues/{id}` | Admin | Delete issue |
| GET | `/api/issues/my` | Logged in | My submitted issues |
| GET | `/api/issues/{id}/timeline` | Public / authorised | Issue timeline |
| POST | `/api/issues/{id}/timeline` | Verifier / admin | Add timeline entry |
| GET | `/api/admin/issues/pending` | Admin | Approval queue |
| PUT | `/api/admin/issues/{id}/approve` | Admin | Publish issue |
| PUT | `/api/admin/issues/{id}/reject` | Admin | Reject with a reason |
| PUT | `/api/admin/issues/{id}/status` | Admin / verifier | Change issue status |
| GET | `/api/admin/stats` | Admin | Counts by status and type |
| GET | `/api/meta/districts` | Public | 64 districts (Bangla + English) |
| GET | `/api/meta/issue-types` | Public | Issue types |
| POST | `/api/claims` | Logged in | Submit a claim (starts UNVERIFIED) |
| GET | `/api/claims` | Public | List claims, filter and paginate |
| GET | `/api/claims/{id}` | Public | Claim details |
| GET | `/api/claims/my` | Logged in | My claims |
| PUT | `/api/claims/{id}` | Owner / admin | Edit claim (owner only while UNVERIFIED) |
| GET | `/api/verifier/claims/queue` | Verifier / admin | Claims waiting for review |
| PUT | `/api/verifier/claims/{id}/start-review` | Verifier / admin | UNVERIFIED → UNDER_REVIEW |
| PUT | `/api/verifier/claims/{id}/verdict` | Verifier / admin | Give verdict with reason and sources |
| GET | `/api/claims/{id}/verifications` | Public | Verdict history |
| GET | `/api/claims/{id}/corrections` | Public | Correction history |
| POST | `/api/evidence` | Logged in | Upload evidence file (max 10 MB) |
| GET | `/api/evidence?claimId=` or `?issueId=` | Public | List evidence |
| GET | `/api/evidence/{id}/download` | Public | Download evidence file |
| DELETE | `/api/evidence/{id}` | Uploader / admin | Delete evidence |
| POST | `/api/sources` | Logged in | Add a source |
| GET | `/api/sources` | Public | Sources sorted by reliability score |
| POST | `/api/reports` | Logged in | Report an issue or claim |
| GET | `/api/admin/reports` | Admin | Report list |
| PUT | `/api/admin/reports/{id}/resolve` | Admin | Dismiss, hide, or restore content |

Rules worth knowing:

- A citizen can submit at most 5 issues in 24 hours.
- A verdict can only be given after review starts; wrong order returns 409.
- Source score starts at 50. A cited source gains +5 for VERIFIED,
  loses 5 for MISLEADING, and loses 10 for FALSE. Score stays within 0–100.
- Hidden issues and claims do not appear in public lists or details.
- Errors return `{ timestamp, status, error, message, path, fieldErrors? }`.

## Project structure

```text
src/main/java/com/example/Jonossor/
  config/       app configuration
  security/     JWT filter, user details, rate limit
  controller/   REST endpoints
  service/      business logic
  repository/   Spring Data JPA repositories
  model/        entities and enums
  factory/      issue factory by category
  state/        verification state pattern
  dto/          request and response objects
  mapper/       entity to DTO mapping
  exception/    custom exceptions and error handling
frontend/src/
  features/     issues, claims, verification, admin, auth, sources
  shared/       api client, components, i18n, types
  routes.tsx    all routes in one place (Phase 3/4 section is marked)
database/       jonoshor.sql schema file
docs/           architecture notes and diagrams
```

Team rules for branches, merging, and where new code goes are in
`CONTRIBUTING.md`. Package layout details are in `docs/ARCHITECTURE.md`.

## Configuration

Two profiles: `dev` (default, for local work) and `prod`.

- Dev: DB defaults to `root` with empty password (override with
  `DB_USERNAME` / `DB_PASSWORD`); Hibernate creates and updates the schema.
- Prod: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET` must be
  set in the environment — the app will not start without them.
  `JWT_SECRET` must be at least 32 bytes. Schema is created by Flyway
  migrations in `src/main/resources/db/migration/` (V1 = Phase 1,
  V2 = Phase 2; V3 and V4 are reserved for Phase 3 and Phase 4), and
  Hibernate only validates it.
- Evidence files are stored on disk in `./uploads`
  (change with the `UPLOAD_DIR` environment variable).
- Health check: `GET /actuator/health` is public.
- CORS origins can be set with `CORS_ALLOWED_ORIGINS`
  (default `http://localhost:5173` for the Vite dev server).
- Login and register are limited to 10 attempts per minute per IP.

## Tests

```bash
./mvnw test
```

38 tests cover the services and a full flow: register → issue → approve →
claim → review → verdict → evidence → report → hide.

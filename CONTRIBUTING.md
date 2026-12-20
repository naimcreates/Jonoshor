# Team guidelines

Jonoshor is built in four phases (see the roadmap). Phase 1 and Phase 2 are done.
This file is how we work together so parts merge without pain.

## Who does what

- Phase 1 (done): auth, issues, timeline, admin, basic UI
- Phase 2 (done): claims, verification, evidence, sources, correction log, reports
- Phase 3: promise tracker, public questions, official portal, notifications, issue revival
- Phase 4: heatmap, issue network, AI summary, dashboard, PWA, final polish

Pick a phase or a module inside a phase and say so in the group chat before starting,
so two people don't build the same thing.

## Branches

- `main` always runs. Never push broken code to `main`.
- Work on your own branch: `phase3/promise-tracker`, `phase3/notifications`,
  `fix/login-redirect`, `docs/readme` — phase or type, slash, short name.
- Merge to `main` through a pull request. One teammate reviews before merge.
- After each phase is merged, tag it: `v0.25`, `v0.50`, `v0.75`, `v1.00`.

## Where code goes

Backend (`src/main/java/com/example/Jonossor/`), layered like Phase 1/2:

- `model/` entities, `model/enums/` enums
- `repository/` Spring Data repositories
- `dto/` request and response records
- `service/` business logic
- `controller/` REST endpoints only, no logic
- `exception/` new exception types, handled in `GlobalExceptionHandler`
- `config/` and `security/` only when your module really needs it

Frontend (`frontend/src/`), feature-based:

- New pages go in `features/<your-feature>/` (for example `features/promises/`)
- API calls go in `shared/api/<resource>.ts`, never raw fetch inside a page
- Routes are added in the marked Phase 3 / Phase 4 section of `src/routes.tsx`
- Text goes in `shared/i18n/` under your feature namespace (`promises.*`),
  both Bangla and English
- Reuse `shared/components/` (badges, pagination, layout) before making new ones

Full map: `docs/ARCHITECTURE.md` and `frontend/README.md`.

## Database

- Schema changes are Flyway migrations in `src/main/resources/db/migration/`.
- Phase 1 = `V1`, Phase 2 = `V2`, Phase 3 = `V3`, Phase 4 = `V4`.
  Inside a phase use `V3_1`, `V3_2` and so on if you need more than one file.
- Never edit a migration that is already merged. Add a new one.
- `database/jonoshor.sql` is the full current schema for phpMyAdmin import.
  Update it when your migration changes the schema.
- Demo data comes from `config/DataSeeder.java` (only runs on empty tables).
  Add your demo rows there in your own method, don't edit other phases' seed data.

## API rules

- Endpoints under `/api/...`, JSON in and out.
- Errors use the standard shape: `{timestamp, status, error, message, path, fieldErrors?}`.
- Lists that can grow use pagination (`page`, `size`) and return the same
  page shape as `/api/issues`.
- Roles: CITIZEN, VERIFIER, OFFICIAL, ADMIN. Add your route rules in
  `SecurityConfig` in your own marked block.
- Don't change an existing endpoint's path or response fields without telling
  the team — the frontend depends on them.

## Commits

- Small commits, one thing per commit.
- Message style: `phase3: add promise entity and repository`,
  `fix: claim list pagination`, `docs: update run steps`.
- Don't commit `target/`, `node_modules/`, `uploads/`, `.env`, or IDE files.
  The `.gitignore` already covers these.

## Before you merge

1. Backend: `./mvnw test` passes.
2. Frontend: `cd frontend && npm run build` passes, then copy `dist/` into
   `src/main/resources/static/` (commands in `frontend/README.md`).
3. App starts and your feature works by hand: login, use it, check Bangla and English.
4. README updated if you added endpoints or setup steps.

## Running the project

See `README.md` — MySQL setup, demo accounts, Docker option, production env vars.

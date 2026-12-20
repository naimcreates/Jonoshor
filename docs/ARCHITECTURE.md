# Architecture and merge guide

This file is for the team. Phase 1 and 2 are in the code now. Phase 3 and 4
will be merged later, so please follow the same layout. If everyone adds new
files in the same places and touches shared files as little as possible,
merging stays easy.

## Package map

Backend code is in `src/main/java/com/example/Jonossor/`.

- `controller/` — REST endpoints. One controller per module
  (`IssueController`, `ClaimController`, `VerifierController`, ...).
- `service/` — business logic. Controllers stay thin and call services.
- `repository/` — Spring Data JPA interfaces, one per entity.
- `model/` — JPA entities. Enums go in `model/enums/`.
- `dto/` — request and response objects. Entities are never returned
  directly from a controller.
- `mapper/` — entity to DTO conversion. Phase 1 uses `IssueMapper`,
  Phase 2 uses `TrustMapper`. Add your own mapper for your phase instead
  of editing these.
- `exception/` — custom exceptions. `GlobalExceptionHandler` turns them
  into the common error JSON.
- `config/` — security, CORS, seeder, SPA fallback.
- `security/` — JWT filter, rate limit filter, login handlers.
- `factory/` — `IssueFactory` (Phase 1).
- `state/` — claim verification states (Phase 2, State pattern).

Frontend is in `frontend/` (React + Vite + TypeScript). The production
build is copied into `src/main/resources/static/` and served by Spring Boot.
Do not edit files in `static/` by hand, they come from the frontend build.

## Adding a new module

Example: Promise Tracker in Phase 3.

1. Entity: `model/Promise.java`, enums in `model/enums/`.
2. Repository: `repository/PromiseRepository.java`.
3. DTOs: `dto/PromiseRequest.java`, `dto/PromiseResponse.java`.
4. Mapper: add methods to your own mapper class, for example
   `mapper/Phase3Mapper.java`. Do not edit `IssueMapper` or `TrustMapper`.
5. Service: `service/PromiseService.java`. Put the rules here, not in the
   controller. For the current user, use `CurrentUserService`.
6. Controller: `controller/PromiseController.java` with paths under `/api`.
7. Security: add your route rules in `SecurityConfig`, in one block with a
   comment like `// Phase 3 routes`. Public GET routes must be listed
   before the `/api/**` authenticated rule.
8. Migration: add `src/main/resources/db/migration/V3__phase3_....sql`.
   Phase 3 uses V3, Phase 4 uses V4. Never reuse a number and never edit
   an old migration file after it has run anywhere.
9. Tests: `src/test/java/com/example/Jonossor/service/PromiseServiceTest.java`.
   Run `./mvnw test` before merging. Tests use H2, no MySQL needed.
10. Demo data: if you add seed data, put it in its own method in
    `DataSeeder` (like `seedPhase2`) and call it from `run()`.

## API conventions

- All endpoints are under `/api` and speak JSON.
- Auth is a JWT: `Authorization: Bearer <token>`. Roles are CITIZEN,
  VERIFIER, OFFICIAL, ADMIN.
- Error shape is always:
  `{ "timestamp", "status", "error", "message", "path", "fieldErrors?" }`.
  Throw the exceptions from `exception/` package and the handler does the
  rest. Invalid state transitions return 409, duplicates return 409,
  validation errors return 400 with `fieldErrors`.
- Lists that can grow use pagination: `?page=0&size=10` and the response is
  `{ content, page, size, totalElements, totalPages }` (`PageResponse`).
  Small fixed lists (my issues, my claims, timeline, sources) return a
  plain JSON array.
- Dates are `LocalDateTime` in Asia/Dhaka time, sent as ISO strings.

## Merge rules

- Each phase lives in its own classes. Avoid editing another phase's files.
- Shared files that everyone may need to touch: `SecurityConfig` (route
  rules only), `DataSeeder` (your own seed method), `pom.xml` (new
  dependencies), `README.md` (your own section). Keep edits small and in
  one place so conflicts are easy to resolve.
- Never commit `target/`, `uploads/`, `frontend/node_modules/`,
  `frontend/dist/`, `.env`, or IDE files. `.gitignore` already covers them.
- Tag releases like the roadmap says: `v0.25` after Phase 1, `v0.50` after
  Phase 2, and so on. If a merge goes wrong we can go back to a tag.
- Before merging, run `./mvnw test` and make sure it is green.

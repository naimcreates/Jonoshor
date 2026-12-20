# Jonoshor Frontend (React)

Vite + React + TypeScript single-page app. It replaces the old static
HTML/JS pages. In production the built files are copied into Spring Boot's
`src/main/resources/static/` folder, so one jar serves both the site and
the `/api` backend. Bangla is the default language; the toggle in the
header switches to English and is remembered in localStorage.
User-submitted content always stays in its original language.

## Commands

```bash
npm install        # once
npm run dev        # dev server on http://localhost:5173
                   # /api is proxied to Spring Boot on http://localhost:8080
npm run build      # type-check (tsc) + production build into dist/
npm run preview    # preview the production build locally
```

## Publishing the build into the backend

After `npm run build`, copy `dist/` over the backend static folder
(this removes the old static pages):

```bash
rm -rf ../src/main/resources/static/*
cp -r dist/* ../src/main/resources/static/
```

Spring Boot forwards non-`/api` routes to `index.html`, so React Router
URLs like `/claims/3` work when the page is refreshed.

## Folder map

```
frontend/
  index.html              page shell (title, favicon)
  public/                 files copied as-is (site icon)
  src/
    main.tsx              entry point (Bootstrap CSS + styles.css)
    App.tsx               providers: i18n, router, auth
    routes.tsx            ALL routes in one file (see below)
    styles.css            site-wide styles (colours, cards, badges)
    features/             one folder per feature area
      issues/             Home, issue details, submit, my issues, IssueCard
      claims/             claim list, claim details, submit, my claims, ClaimCard
      verification/       verifier dashboard (queue + verdict form)
      admin/              admin panel (approval, status, stats, reports)
      auth/               login, register
      sources/            source list + add source
    shared/               code every feature uses
      api/                one module per API resource (see below)
      components/         Layout (header/footer), badges, pagination,
                          loading/error/empty states, report button,
                          evidence list + upload section
      context/            AuthContext (JWT in localStorage, /api/auth/me)
      i18n/               Bangla/English strings + useI18n() hook
      types/              TypeScript types mirroring backend DTOs
      utils/              date/number formatting, safe URL check
```

## Rules that keep merging easy

1. **API calls only through `src/shared/api/`** — one file per resource
   (`issues.ts`, `claims.ts`, `evidence.ts`, `sources.ts`, `reports.ts`,
   `auth.ts`, `admin.ts`, `meta.ts`). Never call `fetch()` from a page.
   New endpoint? Add a function to the matching module (or a new module
   for a new resource) and export it from `shared/api/index.ts`.
2. **Routes only in `src/routes.tsx`** — add your import with the other
   feature imports and one `<Route>` line in the marked
   "Phase 3 / Phase 4 routes go here" section.
3. **Text only through i18n** — add strings to `src/shared/i18n/index.tsx`
   under your feature's namespace (`promises.*`, `heatmap.*`, ...) in both
   `bn` and `en`, then use `const { t } = useI18n()`.
4. **Types in `src/shared/types/index.ts`** — mirror the backend DTO field
   names exactly.
5. Reuse shared components (`Loading`, `ErrorAlert`, `EmptyState`,
   `Pagination`, badges) instead of copying markup.

## Adding a new feature page (step by step)

Example: Phase 3 Promise Tracker.

1. Create `src/features/promises/PromisesPage.tsx` (and any small
   components only that feature needs, in the same folder).
2. Add API functions in `src/shared/api/promises.ts` using `apiRequest`
   from `./client`, and export them from `src/shared/api/index.ts`.
3. Add types (`Promise`, ...) to `src/shared/types/index.ts`.
4. Add `promises.*` strings (bn + en) in `src/shared/i18n/index.tsx`.
5. In `src/routes.tsx`: import the page and add
   `<Route path="promises" element={<PromisesPage />} />` in the marked
   section. Wrap in `<RequireAuth>` or `<RequireRole roles={[...]}>` if
   the page needs login or a specific role.
6. If it belongs in the header menu, add one `<NavLink>` in
   `src/shared/components/Layout.tsx` with a `nav.*` i18n key.
7. Run `npm run build` — it must pass with no TypeScript errors.

## Where Phase 3 / Phase 4 pages should go

| Roadmap item | Folder | Suggested route |
| --- | --- | --- |
| Promise Tracker | `features/promises/` | `/promises` |
| Public Question + Official Portal | `features/questions/` | `/questions`, `/official` |
| Notifications / Follow | `features/notifications/` | `/notifications` |
| Issue Revival / Forgotten Issues | `features/issues/` (new page) | `/forgotten` |
| Risk Heatmap | `features/heatmap/` | `/heatmap` |
| Connected Issue Network | `features/network/` | `/network` |
| Dashboard / Analytics | `features/dashboard/` | `/dashboard` |

## Auth notes

- JWT is stored in localStorage (`jonoshor_token`) and sent as
  `Authorization: Bearer <token>` by the API client.
- On load, `AuthContext` calls `GET /api/auth/me` to restore the session.
- Any `401` response clears the token and sends the user to `/login`.
- Role guards: `/verifier` needs VERIFIER or ADMIN, `/admin` needs ADMIN.

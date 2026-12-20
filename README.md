# জনস্বর (JONOSHOR)

জনস্বর Bangladesh public-interest issues-এর একটি দীর্ঘমেয়াদি নথি। নাগরিকরা ইস্যু জমা দেন; প্রশাসক অনুমোদন করলে সেটি প্রকাশিত হয়; অনুমোদিত ইস্যুর অবস্থা ও টাইমলাইন পরে হালনাগাদ করা যায়। এই প্রকল্পের demo records সব কাল্পনিক।

## প্রযুক্তি

- Java 25, Spring Boot 4.2.0, Maven
- Spring MVC, Spring Data JPA, Spring Security 7, Jakarta Validation
- MySQL, BCrypt, stateless JWT (JJWT 0.12.x)
- React 19 + TypeScript (Vite), Bootstrap 5 CSS; build করা frontend Spring Boot-ই serve করে

ইন্টারফেসে বাংলা ও ইংরেজি বেছে নেওয়া যায়। ভাষা বদলালে user-submitted title, description, timeline text ও নাম মূল ভাষাতেই থাকে।

## চালু করা

আগে MySQL চালু করে database তৈরি করুন। Table নিজে বানাতে হবে না, app প্রথম run-এ তৈরি করে নেবে।

```sql
CREATE DATABASE jonoshor CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

ডিফল্ট DB username `root`, password খালি। আপনার MySQL-এ password থাকলে run করার আগে environment variable দিন:

```text
DB_USERNAME=root
DB_PASSWORD=your-mysql-password
```

### VS Code দিয়ে

1. VS Code-এ **Extension Pack for Java** (Microsoft) install করুন। JDK 25 না থাকলে extension download করতে বলবে।
2. Project folder VS Code-এ খুলুন, তারপর Terminal → New Terminal।
3. Backend চালান (React frontend-এর build করা file এর ভিতরেই আছে):

   Windows PowerShell:

   ```powershell
   $env:DB_PASSWORD="your-mysql-password"; .\mvnw.cmd spring-boot:run
   ```

   Mac/Linux:

   ```bash
   DB_PASSWORD=your-mysql-password ./mvnw spring-boot:run
   ```

   MySQL password না থাকলে শুধু `.\mvnw.cmd spring-boot:run` (Windows) বা `./mvnw spring-boot:run` (Mac/Linux) চালালেই হবে।
4. Console-এ `Started JonossorApplication` এলে browser-এ খুলুন `http://localhost:8080`।

শুধু frontend-এ কাজ করতে চাইলে Node.js লাগবে। Backend 8080-তে চালু রেখে আরেকটা terminal-এ:

```bash
cd frontend
npm install
npm run dev
```

তারপর খুলুন `http://localhost:5173`। Code বদলালে page নিজে update হবে, API call backend-এ যাবে।

### IntelliJ IDEA দিয়ে

Project IntelliJ-তে খুলুন, Maven tool window-তে `spring-boot:run` goal চালান, তারপর খুলুন `http://localhost:8080`। Unit test-এর জন্য `test` goal।

Application configuration: `src/main/resources/application.properties`। Database URL-এ `useSSL=false`, `serverTimezone=Asia/Dhaka`, এবং `characterEncoding=utf8` আছে।

## কাল্পনিক ডেমো অ্যাকাউন্ট

Seeder কেবল user, issue, এবং timeline table-গুলো একসঙ্গে খালি থাকলে demo data যোগ করে। Password database-এ BCrypt hash হিসেবে রাখা হয়।

| ইমেইল | পাসওয়ার্ড | ভূমিকা |
| --- | --- | --- |
| `admin@jonoshor.com` | `Admin@12345` | ADMIN |
| `verifier@jonoshor.com` | `Verifier@12345` | VERIFIER |
| `citizen@jonoshor.com` | `Citizen@12345` | CITIZEN |

ডেমো issue ও organization নাম কাল্পনিক; demo source link `example.invalid` domain ব্যবহার করে।

## API

সব endpoint `/api`-এর নিচে JSON গ্রহণ/ফেরত দেয়। JWT প্রয়োজন এমন request-এ `Authorization: Bearer <token>` পাঠান।

| Method | Path | Access | কাজ |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | Public | Citizen নিবন্ধন; token ফেরত দেয় |
| POST | `/api/auth/login` | Public | Login; token ফেরত দেয় |
| GET | `/api/auth/me` | Authenticated | বর্তমান user |
| GET | `/api/issues?keyword=&district=&status=&type=&sort=newest&page=0&size=10` | Public | দৃশ্যমান ইস্যু খোঁজা ও pagination; sort `newest`, `oldest`, `longestUnresolved` |
| GET | `/api/issues/{id}` | Public/owner/admin | Issue details; pending/rejected issue-গুলো public নয় |
| POST | `/api/issues` | Authenticated | ইস্যু জমা; status `PENDING_APPROVAL` |
| PUT | `/api/issues/{id}` | Owner/admin | ইস্যু সম্পাদনা; owner কেবল pending/rejected অবস্থায় |
| DELETE | `/api/issues/{id}` | Admin | ইস্যু মুছে ফেলা; `204` |
| GET | `/api/issues/my` | Authenticated | বর্তমান user-এর জমা ইস্যু |
| GET | `/api/issues/{id}/timeline` | Public/authorized | Timeline entries |
| POST | `/api/issues/{id}/timeline` | Verifier/admin | অনুমোদিত ইস্যুতে manual timeline entry |
| GET | `/api/admin/issues/pending` | Admin | অনুমোদনের অপেক্ষায় থাকা ইস্যু |
| PUT | `/api/admin/issues/{id}/approve` | Admin | ইস্যু প্রকাশ |
| PUT | `/api/admin/issues/{id}/reject` | Admin | `{ "reason": "..." }` দিয়ে প্রত্যাখ্যান |
| PUT | `/api/admin/issues/{id}/status` | Admin/verifier | `{ "status": "UNDER_INVESTIGATION", "note": "..." }` দিয়ে বৈধ transition |
| GET | `/api/admin/stats` | Admin | Status ও type অনুযায়ী সংখ্যা |
| GET | `/api/meta/districts` | Public | 64 জেলার Bangla/English label ও সংরক্ষণের value |
| GET | `/api/meta/issue-types` | Public | চার issue type ও Bangla label |

সাধারণ error response: `{ "timestamp", "status", "error", "message", "path", "fieldErrors?" }`। Rate-limit হলে `429`, duplicate email হলে `409`, unauthenticated/unauthorized হলে JSON `401`/`403` ফেরত আসে। Citizen user 24 ঘণ্টায় সর্বোচ্চ 5টি ইস্যু জমা দিতে পারে।

## বর্তমান manual check list

এটি Phase 1 API ও UI-র manual check list; Phase 2-র claim/verification/evidence check নিচের Phase 2 অংশে আছে। Notifications, heatmap ও AI summary Phase 3/4-এর কাজ, এখনো করা হয়নি।

1. Database তৈরি করে অ্যাপ চালান; database খালি থাকলে তিনটি demo user, 12টি fictional issue এবং প্রতিটি issue-তে 2–5টি timeline entry দেখুন। আবার restart করে duplicate seed হচ্ছে কি না দেখুন।
2. Guest হিসেবে home page খুলুন: search, জেলা/status/type filter, sort, pagination, public issue details এবং timeline দেখুন। Pending/rejected issue public results-এ না থাকার বিষয়টি নিশ্চিত করুন।
3. Register করুন: invalid email, 8 অক্ষরের কম password, duplicate email এবং সফল CITIZEN account response পরীক্ষা করুন। Login ও `GET /api/auth/me` চালান; logout-এর পর protected page-এ গেলে login-এ ফেরত যাওয়া দেখুন।
4. Citizen হিসেবে valid issue জমা দিন: response `201` ও `PENDING_APPROVAL` হবে। `My Issues`-এ এটি দেখুন। Owner হিসেবে pending issue edit করুন; rejected issue edit করলে সেটি আবার approval queue-তে যায়। 24 ঘণ্টায় 5টি issue জমা দিয়ে 6-য় `429` পরীক্ষা করুন.
5. Admin হিসেবে pending issue approve করুন; status `REPORTED` ও auto timeline entry দেখুন. অন্য issue-কে কমপক্ষে 10-character reason দিয়ে reject করুন; My Issues-এ rejection reason দেখুন.
6. Verifier হিসেবে approved issue-তে manual timeline entry যোগ করুন. `REPORTED -> UNDER_INVESTIGATION`, `UNDER_INVESTIGATION -> IN_COURT/RESOLVED/STALLED`, `IN_COURT -> RESOLVED/STALLED`, এবং `STALLED -> UNDER_INVESTIGATION/IN_COURT` transition পরীক্ষা করুন; invalid transition `400` এবং resolved final থাকা নিশ্চিত করুন.
7. Admin হিসেবে pending queue, approve/reject modal, status/type stats, এবং admin-only delete API পরীক্ষা করুন. Verifier-এর admin-only route access `403`; unauthenticated protected request `401` JSON ফেরত দেয়.
8. Issue details page-এ category-specific fields, severity, unresolved days, chronological timeline, source links ও system tag দেখুন. Verifier/admin-এর timeline/status controls, citizen/guest-এর controls অনুপস্থিত থাকা নিশ্চিত করুন.
9. `javascript:`-এর মতো link এবং HTML-সদৃশ user text দিয়ে দেখুন যে link গ্রহণ/রেন্ডার নিরাপদ থাকে এবং user text markup হিসেবে কার্যকর হয় না.

Issue category edit করা হয় না: JPA SINGLE_TABLE entity-র discriminator subclass স্থির থাকে, তাই অন্য type-এ পরিবর্তন `400` দেয়।

## Project layout

Java source `src/main/java/com/example/Jonossor/`-এ `config`, `security`, `controller`, `service`, `repository`, `model`, `factory`, `state`, `dto`, `mapper`, এবং `exception` package-এ সাজানো। React frontend `frontend/`-এ; তার build `src/main/resources/static/`-এ রাখা হয়, যাতে এক jar-এই পুরো app চলে। Diagrams `docs/`-এ।

## Phase 2: যাচাই ও প্রমাণ (Trust & Evidence)

নাগরিকরা দাবি (claim) জমা দিতে পারেন। Verifier দাবি পর্যালোচনা করে
VERIFIED / FALSE / MISLEADING রায় দেন, সঙ্গে level (COMMUNITY / EXPERT /
OFFICIAL), কারণ ও সোর্স লিঙ্ক থাকে। রায় বদলালে পুরোনো রায় মুছে যায় না,
নতুন রেকর্ড যোগ হয় এবং correction log-এ লেখা থাকে।

| Method | Path | Access | কাজ |
| --- | --- | --- | --- |
| POST | `/api/claims` | Authenticated | দাবি জমা; status `UNVERIFIED`, চাইলে `issueId` দিয়ে ইস্যুর সঙ্গে যুক্ত |
| GET | `/api/claims?keyword=&status=&issueId=&page=0&size=10` | Public | দাবির তালিকা ও pagination |
| GET | `/api/claims/{id}` | Public | দাবির বিবরণ; hidden দাবি public নয় |
| GET | `/api/claims/my` | Authenticated | নিজের জমা দেওয়া দাবি |
| PUT | `/api/claims/{id}` | Owner/admin | সম্পাদনা; owner কেবল `UNVERIFIED` অবস্থায় |
| GET | `/api/verifier/claims/queue` | Verifier/admin | যাচাইয়ের অপেক্ষায় থাকা দাবি, পুরোনো আগে |
| PUT | `/api/verifier/claims/{id}/start-review` | Verifier/admin | `UNVERIFIED -> UNDER_REVIEW` |
| PUT | `/api/verifier/claims/{id}/verdict` | Verifier/admin | `{verdict, level, rationale, sourceLinks[]}` দিয়ে রায় |
| GET | `/api/claims/{id}/verifications` | Public | রায়ের ইতিহাস, নতুন আগে |
| GET | `/api/claims/{id}/corrections` | Public | সংশোধনীর ইতিহাস |
| POST | `/api/evidence` | Authenticated | multipart ফাইল আপলোড (`file`, `claimId` বা `issueId`, `description`); সর্বোচ্চ 10 MB; jpg/png/webp/gif/pdf/doc/docx/txt |
| GET | `/api/evidence?claimId=` বা `?issueId=` | Public | প্রমাণের তালিকা |
| GET | `/api/evidence/{id}/download` | Public | ফাইল ডাউনলোড |
| DELETE | `/api/evidence/{id}` | Uploader/admin | প্রমাণ মুছে ফেলা |
| POST | `/api/sources` | Authenticated | সোর্স যোগ করা; একই URL আবার দিলে `409` |
| GET | `/api/sources` | Public | সোর্সের তালিকা, reliability score অনুযায়ী সাজানো |
| POST | `/api/reports` | Authenticated | ইস্যু বা দাবির বিরুদ্ধে রিপোর্ট; একই বিষয়ে খোলা রিপোর্ট থাকলে `409` |
| GET | `/api/admin/reports?status=` | Admin | রিপোর্টের তালিকা |
| PUT | `/api/admin/reports/{id}/resolve` | Admin | `{action: DISMISS/HIDE_CONTENT/RESTORE_CONTENT, note}` |

ভুল transition (যেমন review শুরুর আগেই রায়) দিলে `409` আসে। Hidden করা
ইস্যু/দাবি public তালিকা ও বিবরণে দেখা যায় না।

Source reliability score: প্রতিটি সোর্স 50 থেকে শুরু হয়। কোনো রায়ে সেই
সোর্সের লিঙ্ক (একই URL বা একই host) থাকলে score বদলায় — VERIFIED হলে
+5, MISLEADING হলে -5, FALSE হলে -10। Score 0 থেকে 100-এর মধ্যে থাকে।

Evidence ফাইল disk-এ থাকে `app.upload-dir` ফোল্ডারে (ডিফল্ট `./uploads`,
env `UPLOAD_DIR` দিয়ে বদলানো যায়)। ফাইলের নাম random হয়, আসল নাম শুধু
metadata হিসেবে থাকে।

## Production

দুটি profile আছে: `dev` (ডিফল্ট, লোকাল কাজের জন্য) আর `prod`।

Prod-এ সব secret environment থেকে আসে, কোনো default নেই। `DB_URL`,
`DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` না দিলে অ্যাপ চালু হবে না।
`JWT_SECRET` কমপক্ষে 32 byte হতে হবে। Prod-এ schema Flyway migration
দিয়ে তৈরি হয় (`src/main/resources/db/migration/`, V1 = Phase 1,
V2 = Phase 2; Phase 3-এর জন্য V3, Phase 4-এর জন্য V4 রাখা আছে) এবং
Hibernate `ddl-auto=validate` থাকে। Dev-এ Flyway বন্ধ, Hibernate
`ddl-auto=update` দিয়ে schema বানায়।

Docker দিয়ে চালানো:

```bash
cp .env.example .env   # .env-এ আসল password ও JWT_SECRET বসান
docker compose up --build
```

তারপর খুলুন `http://localhost:8080`। React frontend build করা অবস্থায়
jar-এর ভেতর থেকেই serve হয়, আলাদা server লাগে না। Database খালি থাকলে
demo account ও demo data নিজে থেকে তৈরি হয় (উপরে demo account-এর
তালিকা আছে)। আসল ব্যবহারের আগে demo password বদলে নিন বা seeder বন্ধ
করে নিজের admin বানান — seeder কেবল user/issue/timeline table একসঙ্গে
খালি থাকলেই চলে।

অন্যান্য production বিষয়:

- Health check: `GET /actuator/health` public, বাকি actuator admin-only।
- CORS: `CORS_ALLOWED_ORIGINS` env দিয়ে ঠিক করা যায় (comma দিয়ে আলাদা
  করে একাধিক origin)। ডিফল্ট `http://localhost:5173` (Vite dev server)।
- Login/register-এ প্রতি IP থেকে মিনিটে সর্বোচ্চ 10 বার চেষ্টা করা যায়,
  বেশি হলে `429` আসে।
- টিমের জন্য package layout ও merge নিয়ম `docs/ARCHITECTURE.md`-তে আছে।

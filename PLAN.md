# Habit App: Project Plan

A habit app with small-group accountability: you and a few friends do a challenge together, and everyone sees who checked in today.

**Goal:** learn backend and system design by building a real, deployed app, and share what I learned on LinkedIn.
No store launch: the finish line is a live server, a public GitHub repo with a README, a demo video and posts.
**Stack:** Ktor server + Compose Multiplatform (Android + iOS), with shared DTOs in `core/`.

## How we work

- **Vertical slices:** each milestone goes backend endpoint → tests → app screen → working on both phones.
- **The backend stays one step ahead:** build and test the endpoint first, then the screen.
- **`core/` holds only what both sides need:** DTOs, validation rules and API route constants. Database tables stay in `server/`; UI and ViewModels stay in `app/shared/`.
- **Old app versions stay alive:** installed apps update slowly, so the server must keep supporting older app versions when a shared DTO changes.

## Modules

| Module | Purpose |
|---|---|
| `server/` | Ktor backend |
| `core/` | Shared by the app and the server (Android, iOS, JVM) |
| `app/shared/` | CMP UI: screens and ViewModels |
| `app/androidApp/` | Android entry point |
| `app/iosApp/` | iOS entry point (Xcode) |

## Decisions (v1)

**Product**
- **Languages:** English + Arabic, with full RTL support from the start
- **Login:** email + password. Google and Apple login come later (if Google is added, Sign in with Apple is required too)
- **Habits:** daily only. Weekday schedules and fixed-length challenges come later
- **Design:** made in Claude Design from [`docs/DESIGN_BRIEF.md`](docs/DESIGN_BRIEF.md), then built in Compose

**Tech**

| Area | Server | App |
|---|---|---|
| Architecture | Per feature: `api` (routes) → `domain` (services, pure Kotlin) ← `data` (Exposed); guarded by `ArchitectureTest` | MVI + Clean Architecture, use cases between repository and ViewModel |
| Dependency injection | By hand in `Application.module()` for now; Koin when it grows | Koin |
| Database | PostgreSQL + Exposed + Flyway | Local cache later: Room KMP |
| Networking | — | Ktor client, with DTOs from `core` |
| Navigation | — | Compose Navigation (multiplatform) |
| Storage | — | DataStore; auth token in Keychain (iOS) and encrypted storage (Android) |
| Auth | JWT + argon2 password hashing | — |
| Logging | Logback | Kermit |
| Tests | Ktor test host + Testcontainers | kotlin.test + fakes |
| CI | GitHub Actions: tests + Docker image build on every push | same (Android host tests) |
| Hosting | Railway: Docker container + managed PostgreSQL | Server chosen at build time (`hayya.apiUrl`) |

**API conventions**
- All routes under `/api/v1` (except `/health`)
- IDs are UUIDs
- Times are UTC, in ISO-8601 format
- One error format everywhere: `{ "code": "HABIT_NOT_FOUND", "message": "..." }`
- The server sends error **codes**; the app shows the translated message (English or Arabic)

---

## D0: Design (alongside M0)

- [x] Write the design brief: [`docs/DESIGN_BRIEF.md`](docs/DESIGN_BRIEF.md)
- [x] User flows, wireframes, design system and prototype in Claude Design (project "Hayya")
- [x] Turn the design system into `AppTheme` in `app/shared` (v1 is light mode only, as the design decided)

## M0: Setup

- [x] Move the project to `~/IdeaProjects/habit-app` and start git
- [x] Rename the package to `os.abuyahya.habit`
- [x] Remove the unused `jvmMain` and `jvmTest` folders from `app/shared`
- [x] Add kotlinx.serialization (server + `core`) and `ContentNegotiation`
- [x] `GET /health` with a shared `HealthResponse` DTO, plus a test
- [x] Install Docker (OrbStack) and run PostgreSQL locally (`docker-compose.yml`)
- [x] Connect the server to PostgreSQL (HikariCP + Exposed + Flyway migrations)
- [x] `/health` checks the database and answers `DOWN` (503) quickly when it is unreachable
- [x] Server tests run against a real PostgreSQL with Testcontainers
- [x] Load config from `application.yaml`, with environment variables overriding local defaults
- [x] First commit

## M1: Auth

- [x] `users` table (`V1__create_users.sql`)
- [x] Shared DTOs, error codes and sign-up rules in `core`
- [x] `POST /api/v1/auth/register`: validation, password hashing (argon2id)
- [x] `POST /api/v1/auth/login`: returns a JWT
- [x] Protected routes with the Ktor `Authentication` plugin (`GET /api/v1/me`)
- [x] Error format for the whole API (`StatusPages`)
- [x] Tests: register, login, wrong password, duplicate email, invalid and missing token
- [x] App: `AppTheme` from the Hayya design (colors, Readex Pro, spacing, shapes), English + Arabic with RTL
- [x] App: Welcome, sign-up and login screens (MVI + Koin), with loading, offline and error states
- [x] App: Ktor client using the shared DTOs and error codes from `core`
- [x] App: token in secure storage (Android Keystore, iOS Keychain)
- [x] App: stay logged in after restart (checks the token with `/me` in the background; works offline)
- [x] Shared rule: passwords need a number (design requirement), enforced by app and server
- [x] App tests: repository (fake server), both ViewModels, password meter; on Android and iOS
- [x] Tried on the Android emulator and the iOS simulator (English and Arabic)
- [x] Texts in string resources (`values/`, `values-ar/`) with in-app language switching

## M2: Habits

- [x] `habits` table (`V2__create_habits.sql`): owner, name, emoji, color, reminder time
- [x] Shared `HabitDto`, `HabitRequest` and `HabitRules` in `core`
- [x] `GET/POST /api/v1/habits`, `GET/PUT/DELETE /api/v1/habits/{id}`
- [x] Authorization: every query is limited to the caller's habits; another user's habit returns 404
- [x] `habits/` feature in `api` / `domain` / `data`
- [x] Tests: CRUD, validation, "user A cannot see or change user B's habit", service unit tests
- [x] App: Today screen (habit list, empty, loading and error states)
- [x] App: create and edit habit (name, icon, color, reminder time), delete with confirmation
- [x] App: Profile screen (name, email, language, log out) and bottom navigation (Today + Profile)
- [x] App tests: repository, use cases, Today, form and Profile ViewModels (Android and iOS)
- [x] Tried on the Android emulator and the iOS simulator

## M3: Check-ins and streaks

- [x] `checkins` table, with one check-in per habit per day enforced by the database
- [x] `POST /habits/{id}/checkins` and `DELETE /habits/{id}/checkins/today` (idempotent)
- [x] Streak logic: current and best streak
- [x] Time zones: the app sends `X-Time-Zone`; the server saves the user's local date
- [x] Tests for streak edge cases: a missed day, a time zone change, midnight
- [x] App: check-in button (pop animation, undo), 🔥 streaks, summary and "All done" cards
- [x] App: sends the phone's time zone with every request; refreshes when coming back to the app
- [x] Tried on device

## M4: Groups

- [x] `groups` and `group_members` tables (many-to-many)
- [x] `POST /groups`, and `POST /groups/join` with an invite code (7 random letters, ~27 billion codes)
- [x] 8-member limit, safe when people join at the same moment (row lock, tested with 10 parallel joins)
- [x] Leave a group; the last member leaving deletes it
- [x] Share a habit with a group (one per person per group: partial unique index)
- [x] Who checked in today, each member on their own today (stored time zones)
- [x] Group streak ("everyone who was a member that day") and this week
- [x] Permissions: only members can see a group; sharing needs membership
- [x] Pagination for group history (cursor / keyset)
- [x] Group progress in one JOIN query, not one per member (no N+1)
- [x] App: Groups tab, group screen (streak, this week, members), create and join with code, leave
- [x] App: share a habit with a group from the habit form
- [x] Tried on the emulator

## M5: Reminders (optional, later)

- [ ] Firebase Cloud Messaging (Android) and APNs (iOS), with device tokens saved on the server
- [ ] Background job: daily reminder at each user's local time
- [ ] Push when a friend checks in (optional)
- [ ] App: notification permission, and reminder time in settings

## M6: Deploy

- [x] What production means: same code, different settings
- [x] Config and secrets: environment variables; the server refuses to start in production with a weak `JWT_SECRET`
- [x] Dockerfile: first a simple one, then two stages (build inside Docker, small Alpine runtime, not root)
- [x] Production rehearsal on the Mac: fail fast, stateless containers, restart after a crash
- [x] CI with GitHub Actions: all tests and the Docker build on every push
- [x] Railway: server + managed PostgreSQL, HTTPS domain, health check, guide in [`docs/DEPLOY.md`](docs/DEPLOY.md)
- [x] App: server chosen at build time (`hayya.apiUrl`, https only); tried on a real phone against Railway

## M7: Showcase

- [ ] Architecture diagram (app, Railway, server layers)
- [ ] README: what Hayya is, screenshots, diagram, stack, what I learned, how to run it, CI badge
- [ ] Screenshots (English and Arabic)
- [ ] Check the whole Git history for secrets, then make the repo public
- [ ] Demo video (30–60 seconds)
- [ ] LinkedIn posts: the deploy journey, the race condition, time zones, N+1, full-stack Kotlin

---

## Later (v2 ideas)

- Store launch: `DELETE /me` and a delete-account screen, privacy policy, icon and screenshots, TestFlight and Play testing
- Logging and basic metrics in production
- Home-screen widgets: Glance on Android, SwiftUI + WidgetKit on iOS
- Photo proof check-ins (image upload, storage, CDN)
- Caching with Redis, and rate limiting
- API versioning
- Offline check-ins with sync

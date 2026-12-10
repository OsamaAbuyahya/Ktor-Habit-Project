# Hayya · حيّا

**Daily habits, done together.** Pick a habit, check in each day, and see which friends showed up today.

[![CI](https://github.com/OsamaAbuyahya/Ktor-Habit-Project/actions/workflows/ci.yml/badge.svg)](https://github.com/OsamaAbuyahya/Ktor-Habit-Project/actions/workflows/ci.yml)

A full-stack Kotlin project: a **Ktor** server on **PostgreSQL**, and a **Compose Multiplatform** app for Android and iOS,
in English and Arabic. I'm a mobile engineer, and I built it to learn backend and system design by shipping something real,
from the database to the phone.

<p align="center">
  <img src="docs/screenshots/1-today.png" width="200" alt="Today: habits with streaks and one-tap check-in">
  <img src="docs/screenshots/2-groups.png" width="200" alt="Groups: who checked in today">
  <img src="docs/screenshots/3-group-detail.png" width="200" alt="Group: group streak, this week, members">
  <img src="docs/screenshots/4-habit-form.png" width="200" alt="Edit habit: icon, color, share with a group">
</p>
<p align="center">
  <img src="docs/screenshots/5-today-ar.png" width="200" alt="Today in Arabic, right to left">
  <img src="docs/screenshots/6-group-detail-ar.png" width="200" alt="Group in Arabic, right to left">
  <br><sub>English and Arabic, right to left</sub>
</p>

## Features

- **Habits** with an emoji and a color, and one tap to check in. 🔥 Current and best streaks.
- **Groups** of up to 8 friends, joined with a 7-letter invite code. See who checked in today, the group streak and the week.
- **Group history** in the API, page by page (the app screen for it comes later).
- **English and Arabic**, with full right-to-left layout and in-app language switching.
- **Each person's own "today"**: a check-in at 11 pm in Amman counts for Amman's date, not the server's.

## Architecture

```mermaid
flowchart LR
    subgraph phone["📱 Phone"]
        app["Hayya app<br/>Compose Multiplatform<br/>Android + iOS"]
    end

    subgraph railway["☁️ Railway"]
        server["Ktor server<br/>Docker container"]
        db[("PostgreSQL<br/>managed")]
    end

    subgraph github["GitHub"]
        repo["Repository"]
        ci["GitHub Actions<br/>tests + Docker build"]
    end

    app -- "HTTPS + JSON<br/>JWT, X-Time-Zone" --> server
    server -- "private network" --> db
    repo -- "every push" --> ci
    repo -- "push with server changes:<br/>build Dockerfile, deploy" --> server
```

One repository, three modules:

| Module | What it is |
|---|---|
| [`server/`](server) | Ktor backend. Each feature has `api` → `domain` (pure Kotlin) ← `data` (Exposed) |
| [`core/`](core) | Shared by app and server: DTOs, API routes, error codes, validation rules |
| [`app/`](app) | Compose Multiplatform app: MVI, use cases, repositories, Koin |

More diagrams, including the server and app layers and one request end to end: **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)**.

## Tech stack

| | |
|---|---|
| **Server** | Kotlin, Ktor 3, Exposed, PostgreSQL 18, Flyway, HikariCP, JWT, argon2id |
| **App** | Compose Multiplatform (Android + iOS), Ktor client, Koin, Navigation Compose, kotlinx-datetime |
| **Shared** | Kotlin Multiplatform `core` module, kotlinx.serialization |
| **Tests** | kotlin.test, Ktor test host, Testcontainers (real PostgreSQL), fakes; about 225 tests |
| **Delivery** | Docker (multi-stage), GitHub Actions, Railway |

## What I learned

The parts that taught me the most, each with the code that does it:

**🏁 A race condition, made visible.** Groups have a limit of 8 members. "Count the members, then insert" looks correct,
but when 10 people join at the same moment, they can all count 7 and all get in. A test that joins 10 users in parallel
ended with **10–11 members** without a lock. `SELECT … FOR UPDATE` on the group row makes joins wait in line, and the
same test now always ends at 8.
→ [`ExposedGroupRepository.kt`](server/src/main/kotlin/os/abuyahya/habit/groups/data/ExposedGroupRepository.kt)

**🌍 "Today" depends on where you are.** The server runs in UTC, but your habit day doesn't. The app sends its time zone
with every request (`X-Time-Zone`), the server saves each check-in on **your** local date, and it stores each member's
time zone so a group can show who's done "today" for everyone at once.
→ [`time/`](server/src/main/kotlin/os/abuyahya/habit/time)

**🔁 Idempotent check-ins.** A double tap or a network retry must never count twice. The database enforces it with
`PRIMARY KEY (habit_id, date)`, and the insert ignores duplicates. The answer is `201` the first time and `200` after.

**🐢 N+1 queries.** Showing a group's progress one member at a time means one query per member. It's now **one JOIN
query** for the whole group.

**📜 Pagination that doesn't break.** Group history uses **keyset (cursor)** pagination (`?before=…&limit=…`), not
`OFFSET`, so new check-ins don't shift pages and old pages stay fast.

**🔒 Authorization in the query.** Every habit query includes the owner (`WHERE id = ? AND user_id = ?`). Another
user's habit answers **404**, not 403, so the API doesn't even confirm it exists.

**🚦 Fail fast in production.** Secrets come from environment variables, never from code. If `APP_ENV=production` and
the JWT secret is missing or weak, the server **refuses to start**, instead of quietly running with an unsafe default.

**🧱 Clean layers, checked by a test.** The server's `domain` code is pure Kotlin, so business rules (streaks, group
progress) are tested without a database. `ArchitectureTest` fails the build if `domain` imports Ktor or Exposed.

**📦 Shipping it.** A two-stage Docker image (build inside Docker, run on a small Alpine image as a non-root user),
CI on every push, and Railway deploys that switch traffic only after `/health` answers `UP`.
→ [`Dockerfile`](Dockerfile), [`ci.yml`](.github/workflows/ci.yml), [docs/DEPLOY.md](docs/DEPLOY.md)

## Run it locally

You need **JDK 21** and **Docker** (I use [OrbStack](https://orbstack.dev) on macOS).

```bash
# 1. Start PostgreSQL
docker compose up -d

# 2. Start the server on http://localhost:8080 (it creates the tables on first start)
./gradlew :server:run

# 3. Check it
curl http://localhost:8080/health      # {"status":"UP"}
```

**The app**: run `androidApp` from Android Studio (the emulator reaches your Mac at `10.0.2.2:8080`), or open
[`app/iosApp`](app/iosApp) in Xcode (the simulator uses `localhost:8080`).

To use a deployed server instead, add this line to `local.properties` (it must be `https://`):

```properties
hayya.apiUrl=https://your-server.up.railway.app
```

### Tests

```bash
./gradlew :core:jvmTest :server:test :app:shared:testAndroidHostTest   # what CI runs
./gradlew :app:shared:iosSimulatorArm64Test                            # iOS, on a Mac
```

Server tests start a real PostgreSQL in Docker with Testcontainers, so Docker must be running.

## Deploy

The server runs on Railway as a Docker container with a managed PostgreSQL database.
Step by step, with the variables to set: **[docs/DEPLOY.md](docs/DEPLOY.md)**.

## API

All routes are under `/api/v1` and need a JWT, except `/health`, `register` and `login`.

| Route | What it does |
|---|---|
| `POST /auth/register`, `POST /auth/login` | Sign up and log in (returns a JWT) |
| `GET /me` | The current user |
| `GET, POST /habits` · `GET, PUT, DELETE /habits/{id}` | Habits |
| `POST /habits/{id}/checkins` · `DELETE /habits/{id}/checkins/today` | Check in, undo |
| `GET, POST /groups` · `POST /groups/join` · `GET /groups/{id}` | Groups |
| `DELETE /groups/{id}/members/me` | Leave a group |
| `GET /groups/{id}/history?before=&limit=` | Group history, paginated |

Errors always look like `{ "code": "HABIT_NOT_FOUND", "message": "…" }`; the app shows a translated message for each code.

---

Design made with Claude Design. Font: [Readex Pro](docs/readex-pro-OFL.txt) (SIL Open Font License).

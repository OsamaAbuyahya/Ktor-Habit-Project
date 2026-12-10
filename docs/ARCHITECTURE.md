# Architecture

Hayya is one Kotlin repository with three parts: a Ktor server, a Compose Multiplatform app (Android and iOS),
and a small `core` module that both use.

## 1. The big picture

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

- The app talks to the server over **HTTPS** only. Every request carries a **JWT** (who you are) and the phone's
  **time zone** (what "today" means for you).
- The database is **not public**: only the server reaches it, over Railway's private network.
- Every push is tested by **CI**. Railway redeploys only when server files change, and switches traffic to the new
  version only after `/health` answers `UP`.

## 2. Shared code: `core`

```mermaid
flowchart LR
    core["core<br/>DTOs · API routes · error codes · validation rules"]
    app["app/shared"] --> core
    server["server"] --> core
```

The app and the server use **the same** request and response classes, route paths and validation rules
(for example "a password needs a number"). A change in one place shows up on both sides at compile time.
Database tables stay in `server`; screens stay in `app`.

## 3. Inside the server

Each feature (`auth`, `users`, `habits`, `groups`) has the same three layers:

```mermaid
flowchart TD
    request(["HTTP request"]) --> plugins["Ktor plugins<br/>JSON · JWT auth · time zone · error mapping"]
    plugins --> api

    subgraph feature["One feature, e.g. habits/"]
        api["api<br/>routes, DTO ↔ domain mapping"]
        domain["domain<br/>services, rules, streaks<br/>pure Kotlin"]
        data["data<br/>Exposed repositories"]
        api --> domain
        data -- "implements interfaces from" --> domain
    end

    domain -.-> ports["ports: Clock · PasswordHasher · TokenIssuer"]
    data --> db[("PostgreSQL<br/>Flyway migrations V1–V5")]
```

- **`domain` is pure Kotlin**: no Ktor, no database. That makes the important logic (streaks, group progress,
  the 8-member limit) easy to test with fakes. A test (`ArchitectureTest`) fails the build if someone imports
  Ktor or Exposed there.
- **`data`** implements the repository interfaces that `domain` defines, like the Repository pattern on Android.
- **Errors**: `domain` throws domain exceptions; each feature maps them to an HTTP status and an error **code**.
  The app shows the translated message for that code.

## 4. Inside the app

```mermaid
flowchart TD
    screen["Compose screen"] -- "Intent" --> vm["ViewModel (MVI)"]
    vm -- "State" --> screen
    vm -- "Effect<br/>navigate, snackbar" --> screen
    vm --> uc["Use cases"]
    uc --> repo["Repository<br/>shared StateFlow"]
    repo --> api["Ktor client<br/>bearer token + X-Time-Zone"]
    repo -.-> store["Secure storage<br/>Keystore / Keychain"]
    api -- "HTTPS" --> server(["Server"])
```

- Each feature (`auth`, `habits`, `groups`, `profile`) has `data` / `domain` / `presentation`.
- **Koin** wires everything; **Navigation Compose** with type-safe routes moves between screens.
- English and Arabic, with full right-to-left layout and in-app language switching.

## 5. One request, end to end: checking in

```mermaid
sequenceDiagram
    participant A as App
    participant S as Server
    participant D as PostgreSQL

    A->>S: POST /api/v1/habits/{id}/checkins<br/>Authorization: Bearer JWT<br/>X-Time-Zone: Asia/Amman
    S->>S: Check the JWT → user id
    S->>S: "Today" in the user's time zone
    S->>D: Insert (habit, date), ignore if it exists
    Note over D: PRIMARY KEY (habit_id, date):<br/>tapping twice = still one check-in
    S->>D: Read the habit (only if owned by this user)
    S-->>A: 201 first time, 200 if already done<br/>doneToday: true · currentStreak: 5
```

The check-in is **idempotent**: a double tap, or a retry on a bad network, can never count twice.
The status code still tells the two cases apart: **201** created, **200** it was already there.
And the habit query always includes the owner, so another user's habit answers **404**, not 403.

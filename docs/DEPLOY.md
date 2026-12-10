# Deploying the server to Railway

The server runs on [Railway](https://railway.com) as a Docker container, next to a PostgreSQL database that Railway manages.
Railway builds the image from our `Dockerfile` and follows the settings in `railway.json`.

```
Phone (Hayya app) ──HTTPS──► Railway: server container ──private network──► Railway: PostgreSQL
```

## Cost
New Railway accounts get a **free trial: $5 of credit for 30 days**, enough for this server and database for about a month.
After that, keep it with the Hobby plan ($5/month) or **delete the project** (free).

## One-time setup

### 1. Create the project from GitHub
1. Go to [railway.com](https://railway.com) and sign in **with GitHub**.
2. **New Project → Deploy from GitHub repo** → choose `Ktor-Habit-Project`.
   (If Railway asks, allow it to see that repository.)
3. Railway starts a first build right away. **It will fail, and that's expected**: the server has no database
   and no secret yet. Step 4 fixes that.

### 2. Add the database
In the same project: **+ Create → Database → PostgreSQL**.
You now have two boxes (services): your server, and **Postgres**.

### 3. Make a secret
On your Mac:
```
openssl rand -base64 48
```
Copy the result. It's your `JWT_SECRET`: **never put it in the code, never share it, and don't change it later**
(changing it logs every user out).

### 4. Set the server's variables
Click your **server** service → **Variables** → add these:

| Variable | Value |
|---|---|
| `APP_ENV` | `production` |
| `JWT_SECRET` | the secret from step 3 |
| `DB_URL` | `jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}` |
| `DB_USER` | `${{Postgres.PGUSER}}` |
| `DB_PASSWORD` | `${{Postgres.PGPASSWORD}}` |

`${{Postgres.X}}` is a Railway **reference**: Railway fills in the database's real values, so the password is never
copied by hand. If your database service has a different name than `Postgres`, use that name.

**Don't add `PORT`**: Railway sets it, and the server reads it.

After saving, Railway **redeploys** on its own.

### 5. Give the server a public address
Server service → **Settings → Networking → Generate Domain**.
You get an HTTPS address like `https://ktor-habit-project-production.up.railway.app`. Railway handles HTTPS.

### 6. Check it
Open `https://<your-domain>/health` in a browser. You should see:
```
{"status":"UP"}
```

## What happens on every push

1. You push to GitHub. CI tests it (GitHub Actions tab).
2. Railway sees the push and rebuilds **only if server files changed** (`watchPatterns` in `railway.json`).
3. The new container starts and **Flyway** applies any new migrations to the database.
4. Railway calls `/health`. Only when it answers `UP` does traffic move to the new version.
   If the new version fails, the old one keeps running.

## When something goes wrong

| You see | Likely cause |
|---|---|
| Deploy logs: `JWT_SECRET must be set…` | `JWT_SECRET` missing, too short, or `APP_ENV` set before the secret |
| Deploy logs: `Connection refused` / `UnknownHost` for the database | A `DB_*` variable is wrong, or the database service has another name |
| `/health` shows `DOWN` | The server runs but can't reach the database |
| The domain shows "Application failed to respond" | The server isn't running: check **Deployments → View logs** |

## Useful places
- **Logs**: server service → **Deployments → View logs**.
- **Data**: Postgres service → **Data** shows your tables.
- **Usage and cost**: your account → **Usage**.
- **Turning it off**: project → **Settings → Danger → Delete project**.

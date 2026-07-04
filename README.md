# Simple ERP — Base Model

A minimal, runnable Spring Boot starter. No Docker, no Postgres setup, no
refresh tokens, no account lockout — just the core pattern:

```
Controller → Service → Repository → Database
```

Uses an in-memory H2 database so it runs immediately with zero setup.

## What's inside

- `User` entity + JWT login (1-hour token, no refresh)
- `Product` entity as an example CRUD resource (Create, Read, Update, Delete)
- BCrypt password hashing
- Basic Spring Security: public `/api/auth/**`, everything else needs a Bearer token
- One global exception handler
- A seeded admin user on startup

## Run it

```bash
mvn spring-boot:run
```

Backend starts at `http://localhost:8080`.
H2 console (to peek at the data): `http://localhost:8080/h2-console`
(JDBC URL: `jdbc:h2:mem:erp`, user `sa`, blank password)

## Try it

**Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```
Returns `{ "token": "...", "username": "admin", "role": "ADMIN" }`

**Create a product** (use the token from login):
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Notebook","sku":"NB-001","price":49.99,"quantity":100}'
```

**List products:**
```bash
curl http://localhost:8080/api/products -H "Authorization: Bearer <token>"
```

## Folder structure

```
src/main/java/com/erp/
  entity/        User, Product
  dto/           LoginRequest/Response, ProductRequest/Response
  repository/    UserRepository, ProductRepository
  service/       AuthService, ProductService
  controller/    AuthController, ProductController
  security/      JwtUtil, JwtFilter
  config/        SecurityConfig, DataSeeder
  exception/     GlobalExceptionHandler
```

Swap `Product` for whatever your real first entity is (Ledger, Customer,
Stock Item...) — the pattern stays the same.

## Deploying to Render or Railway

The project now ships with a `Dockerfile` and a `prod` profile
(`application-prod.yml`) that switches from in-memory H2 to a real
Postgres database via environment variables, and turns off the H2 console.

### 1. Push this project to a GitHub repo
Both Render and Railway deploy from a connected repo.

### 2. Create a Postgres database
- **Render**: New → PostgreSQL. Note the host, port, database name, user, password it gives you.
- **Railway**: New Project → Add a Postgres plugin. It gives you the same details (or a single `DATABASE_URL` — split it into host/port/db/user/password for the env vars below).

### 3. Create the web service from your repo
- **Render**: New → Web Service → connect the repo → Render detects the `Dockerfile` automatically.
- **Railway**: New Project → Deploy from GitHub repo → it detects the `Dockerfile` automatically.

### 4. Set these environment variables on the web service
| Variable      | Value                                  |
|---------------|-----------------------------------------|
| `DB_HOST`     | from your Postgres instance              |
| `DB_PORT`     | usually `5432`                           |
| `DB_NAME`     | your database name                       |
| `DB_USER`     | your database user                       |
| `DB_PASSWORD` | your database password                   |
| `JWT_SECRET`  | a long random string (not the dev default!) |

Generate a real secret locally, e.g.:
```bash
openssl rand -base64 48
```

### 5. Deploy
The Dockerfile builds the jar and runs it with `--spring.profiles.active=prod`,
which picks up `application-prod.yml` (real Postgres, no H2 console) instead
of the local defaults. The platform sets `PORT` automatically — the app
already reads it via `server.port: ${PORT:8080}`.

### 6. Change the seeded admin password
`DataSeeder` still creates `admin` / `admin123` on first boot against
whatever database you connect it to. Log in once it's live and either add
a "change password" endpoint or update the row directly, before treating
this as a real deployment.

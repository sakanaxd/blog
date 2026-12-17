# Blog

A personal blog: one Author writes Posts that anyone can read. See `GLOSSARY.md` for the domain language and `docs/adr/` for key decisions.

- `frontend/`: React + TypeScript single-page app (Vite)
- `backend/`: one Spring Boot 4 application, Java 21 (ADR-0001). The spec (#1) said Spring Boot 3; 3.x is past open-source support, so the project starts on 4.x.
- `docker-compose.yml`: PostgreSQL, backend, and nginx serving the frontend and proxying `/api`

## Run the whole stack

Requires Docker with Compose.

```sh
docker compose up -d --build
```

Open http://localhost:8080; `/api/health` shows the backend is up and which schema version is applied. Data lives in the `db-data` volume and survives `docker compose down` (but not `down -v`).

Settings (environment variables or a `.env` file next to `docker-compose.yml`):

| Variable       | Default | Meaning                                       |
| -------------- | ------- | --------------------------------------------- |
| `WEB_PORT`     | `8080`  | Host port for the site                        |
| `DB_HOST_PORT` | `5433`  | Host port for PostgreSQL (bound to localhost) |
| `DB_USER`      | `blog`  | Database user                                 |
| `DB_PASSWORD`  | `blog`  | Database password (change it in production)   |

## Develop

Run the parts outside Docker for fast reloads:

```sh
docker compose up -d db                  # PostgreSQL on localhost:5433
cd backend && ./mvnw spring-boot:run     # API on localhost:8080
cd frontend && npm install && npm run dev  # Vite proxies /api to localhost:8080
```

Set `API_URL` to point the Vite proxy elsewhere. Stop the full Compose stack first, or set `WEB_PORT`, since both default to port 8080.

Alternatively, `TestBlogApplication` (in the backend's test sources) runs the backend against a throwaway Testcontainers PostgreSQL.

Database schema changes are Flyway migrations in `backend/src/main/resources/db/migration`.

## Test

Backend tests need Docker (Testcontainers starts PostgreSQL):

```sh
cd backend && ./mvnw test
```

Frontend:

```sh
cd frontend && npm test          # Vitest, once
cd frontend && npm run typecheck
```

### Test seams

- **Backend: the HTTP API.** Tests extend `ApiTest`: the full app on a random port against real PostgreSQL, called over HTTP. "Now" comes from the app's `Clock` bean; tests control it through `TestClock` (`setTo`, `advance`). Production code must read time only through that bean (ADR-0002).
- **Frontend: whole pages.** Vitest + React Testing Library render a page; the HTTP layer is faked with MSW (`src/test/server.ts`). Each test registers its handlers with `server.use(...)`, and any request without a handler fails the test.

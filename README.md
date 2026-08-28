# match_assessment

Match Management REST API (Spring Boot 4, Java 21, PostgreSQL).

## Requirements
- Java 21
- Maven (or use the `./mvnw` wrapper)
- Docker (optional, for the compose stack)

## Build & test
```bash
./mvnw clean package
./mvnw clean test
```

## Run locally
```bash
docker compose up --build          # API on :8080, Postgres on :5432 (see below)
```

If `5432`/`8080` are already in use on your machine:
```bash
DB_PORT=5433 API_PORT=8081 docker compose up --build
```

After startup:
- Swagger UI: `http://localhost:<API_PORT>/swagger-ui.html`
- OpenAPI spec: `http://localhost:<API_PORT>/v3/api-docs`

Sample data (OSFP-PAO match + odds) is seeded on first boot; set `APP_SEED_ENABLED=false` to skip.
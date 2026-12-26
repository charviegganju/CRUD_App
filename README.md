# Job Tracker API

A REST API for keeping track of job applications: which companies you applied to, for which role, and what stage each application is at.

**Stack:** Java 17, Spring Boot 3, Spring Data JPA (Hibernate), H2 / MySQL, JUnit 5, Mockito, Maven

## Run it

You need Java 17 or newer. The default database is in-memory H2, so there is nothing else to install.

```bash
./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
```

The API is then at `http://localhost:8080`. To use MySQL, set `DB_USER` and `DB_PASSWORD` and run:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

Run the tests with `./mvnw test`.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| GET, POST | `/api/companies` | List or add companies |
| GET, PUT, DELETE | `/api/companies/{id}` | Read, change or remove one |
| GET, POST | `/api/applications` | List or add applications |
| GET, PUT, DELETE | `/api/applications/{id}` | Read, change or remove one |
| PATCH | `/api/applications/{id}/status` | Move to the next stage |
| GET | `/api/applications/summary` | Count per status |

The application list accepts `status`, `page`, `size` and `sort`, for example `/api/applications?status=INTERVIEW&sort=appliedOn,desc`.

```bash
curl -X POST localhost:8080/api/companies -H "Content-Type: application/json" \
  -d '{"name":"Acme","location":"Pune"}'

curl -X POST localhost:8080/api/applications -H "Content-Type: application/json" \
  -d '{"companyId":1,"roleTitle":"Java Developer","appliedOn":"2026-01-05"}'

curl -X PATCH localhost:8080/api/applications/1/status -H "Content-Type: application/json" \
  -d '{"status":"INTERVIEW"}'
```

## Status rules

```
APPLIED -> INTERVIEW -> OFFER
```

An application can be `REJECTED` from `APPLIED` or `INTERVIEW`, and `WITHDRAWN` from any open stage. Any other move returns `409 Conflict`.

## Design notes

- Each feature has a controller (HTTP), service (rules and transactions) and repository (database).
- Requests and responses are Java records, so entities are never exposed directly.
- Lists load each application's company in the same query, which avoids the N+1 select problem.
- Errors are returned as problem-detail JSON; validation errors name each invalid field.

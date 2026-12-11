# Digital Banking Service

A **Spring Boot microservice** for core digital-banking operations — customer **accounts** and **payments (transfers)** — secured with **JWT**, exposing both a **REST API** and a **GraphQL API**, and backed by **JPA** persistence (H2 for local dev, **Microsoft SQL Server (MSSQL)** for production).

> Portfolio project built to practise production-style backend engineering. All data is demo/simulated. AI-assisted during development, then structured and tested by me.

---

## Why this project

Built to mirror the kind of systems a digital bank runs: small, independently deployable, stateless, secured services with clear APIs and automated tests. It demonstrates the backend skills a software engineering co-op would use day to day.

## Tech stack

| Area | Technology |
|------|------------|
| Language | Java 21 |
| Framework | Spring Boot 3.3 |
| APIs | REST (Spring Web) + GraphQL (Spring for GraphQL) |
| Security | Spring Security + JWT (HS256) |
| Persistence | Spring Data JPA / Hibernate |
| Databases | H2 (dev/test), Microsoft SQL Server (prod profile) |
| Docs | OpenAPI / Swagger UI (springdoc) |
| Testing | JUnit 5, Mockito, Spring Boot integration tests (MockMvc) |
| Build / CI | Maven, GitHub Actions |
| Container | Docker (multi-stage build) |

## Architecture

Organised by feature (bounded contexts), each with its own controller / service / repository:

```
auth      -> issues JWT access tokens
account   -> open & query accounts (REST + GraphQL)
payment   -> transfer money between accounts (REST + GraphQL read)
security  -> JwtService + JwtAuthFilter (stateless auth)
common    -> error handling (404 / 400 / validation)
```

The service is **stateless** (no server-side sessions — every request carries a JWT), so it scales horizontally and is container-ready, following microservice patterns.

## Running locally

Requires JDK 21. From the project root:

```bash
mvn spring-boot:run
```

The service starts on `http://localhost:8080` with an in-memory H2 database seeded with two demo accounts. No database setup needed.

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- GraphiQL (GraphQL playground): `http://localhost:8080/graphiql`

### Get a token, then call a secured endpoint

```bash
# 1) Log in (demo user)
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demo","password":"demo123"}'

# 2) Use the returned token
TOKEN=... # paste the "token" value
curl -s http://localhost:8080/api/v1/accounts -H "Authorization: Bearer $TOKEN"
```

Seeded users: `demo/demo123` (USER) and `admin/admin123` (USER, ADMIN).

## REST API

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/v1/auth/login` | Exchange username/password for a JWT |
| GET | `/api/v1/accounts` | List accounts |
| GET | `/api/v1/accounts/{id}` | Get one account |
| POST | `/api/v1/accounts` | Open a new account |
| GET | `/api/v1/payments` | List payments |
| POST | `/api/v1/payments` | Transfer money between two accounts |

Example transfer:

```bash
curl -s -X POST http://localhost:8080/api/v1/payments \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"fromAccount":"CA1000000001","toAccount":"CA1000000002","amount":250.00,"reference":"rent"}'
```

## GraphQL API

Endpoint: `POST /graphql`. Example query:

```graphql
query {
  accounts {
    accountNumber
    ownerName
    balance
  }
}
```

## Tests

```bash
mvn test
```

- `PaymentServiceTest` — unit tests for transfer logic (success + insufficient funds), repositories mocked.
- `JwtServiceTest` — JWT generation / validation / tamper detection.
- `AuthFlowIntegrationTest` — boots the app, logs in for a real JWT, and calls a secured endpoint through the JWT filter (plus a 401-without-token check).

CI runs `mvn verify` on every push via GitHub Actions (`.github/workflows/ci.yml`).

## Production database (MSSQL)

Run with the `prod` profile and provide connection settings via environment variables:

```bash
export DB_URL="jdbc:sqlserver://<host>:1433;databaseName=banking;encrypt=true;trustServerCertificate=true"
export DB_USERNAME="<user>"
export DB_PASSWORD="<password>"
export SECURITY_JWT_SECRET="<base64-encoded secret>"
java -jar target/digital-banking-service-1.0.0.jar --spring.profiles.active=prod
```

## Docker

```bash
docker build -t digital-banking-service .
docker run -p 8080:8080 digital-banking-service
```

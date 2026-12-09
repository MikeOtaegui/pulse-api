# Pulse API

REST API for restaurant orders. Java 21 · Spring Boot 3 · PostgreSQL · Flyway · Spring Security · OpenAPI.
Portfolio project by Mike — fictional menu and data.

> **Honest status.** This code was written alongside the portfolio site in an environment
> that could not download Maven dependencies, so it has **not been compiled or run yet**.
> First thing to do on your machine: `mvn test`. If something fails, fix it and commit —
> that's part of the project now.

## Run it

**With Docker (recommended)**

```bash
cp .env.example .env          # set real passwords
docker compose up --build
```

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

**Without Docker** — needs Java 21, Maven 3.9 and a PostgreSQL database:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/pulse DB_USER=pulse DB_PASSWORD=pulse
export ADMIN_PASSWORD=... STAFF_PASSWORD=...
mvn spring-boot:run
```

## Test

```bash
mvn test
```

Unit tests (domain + service with Mockito) and integration tests (MockMvc + H2 in PostgreSQL
mode, migrated by the same Flyway scripts). No database needed.

## Endpoints

| Method | Path                              | Role         | Notes                                 |
|--------|-----------------------------------|--------------|---------------------------------------|
| GET    | `/api/v1/products`                | public       | active products                       |
| GET    | `/api/v1/products/{id}`           | public       |                                       |
| POST   | `/api/v1/products`                | ADMIN        | 201 + Location                        |
| DELETE | `/api/v1/products/{id}`           | ADMIN        | soft delete (deactivate)              |
| POST   | `/api/v1/orders`                  | STAFF, ADMIN | 201; 404 unknown product; 422 inactive |
| GET    | `/api/v1/orders?status=PENDING`   | STAFF, ADMIN |                                       |
| GET    | `/api/v1/orders/{id}`             | STAFF, ADMIN |                                       |
| PATCH  | `/api/v1/orders/{id}/status`      | STAFF, ADMIN | 409 if the transition is illegal      |

Errors use RFC 7807 Problem Details:

```json
{ "type": "about:blank", "title": "Invalid status transition", "status": 409,
  "detail": "Order 42 cannot go from PENDING to PAID" }
```

## Architecture

```
web (controllers, DTO records)  →  service (use cases, @Transactional)
        →  domain (entities + rules: OrderStatus transitions)  →  repository (Spring Data JPA)
error/GlobalExceptionHandler maps exceptions → Problem Details
```

- **Layered, not hexagonal** — for a service this size, layers are easier to read and test. The
  domain has no Spring dependencies besides JPA annotations, so moving to ports/adapters later is cheap.
- **Rules in the domain** — `OrderStatus.canTransitionTo` and `Order.changeStatus` own the lifecycle;
  the service can't skip them.
- **Price snapshot** — `order_items.unit_price_cents` copies the price at order time, so editing the
  menu never rewrites past orders.
- **Schema owned by Flyway** — Hibernate only validates (`ddl-auto: validate`).
- **Security** — stateless HTTP Basic, BCrypt, roles ADMIN / STAFF, passwords from environment variables.

## Status

| Part | State |
|------|-------|
| Products & orders endpoints, validation, error handling | written |
| Security (Basic + roles), OpenAPI, Flyway migrations | written |
| Unit + integration tests, Dockerfile, docker-compose | written |
| Compiled and tests passing | **pending — run `mvn test`** |
| JWT auth, pagination metadata, CI (GitHub Actions) | pending |
| Deployment | pending (Railway / Fly.io / Render all work with the Dockerfile) |

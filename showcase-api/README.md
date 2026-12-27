# SmartOMS Showcase API

A single Spring Boot 3 service for the public SmartOMS shopping demo. This service is separate from the original Auth, Product, Order, Gateway, and Eureka microservices; it does not use Kafka, Eureka, or those services.

## Requirements and local run

- Java 17 or newer
- Gradle 8.14.5 or newer (or use the included container build)

From this directory, run `gradle bootRun`. The API starts on port 8086 with a preloaded catalogue and an in-memory H2 database. The Angular app uses `http://localhost:8086` in its development environment.

Build a deployable JAR with `gradle clean test bootJar`. Build a container with `docker build -t smartoms-showcase-api .`; the container listens on port 8086 and honors the platform `PORT` variable through Spring Boot.

## Public API

- `GET /actuator/health` — platform health check
- `GET /api/products?search=...&category=...` — seeded catalogue and filters
- `GET /api/products/{id}` — product details
- `GET /api/cart/{cartId}` — create/read an anonymous demo bag
- `POST /api/cart/{cartId}/items` — body: `productId`, `quantity`
- `PUT /api/cart/{cartId}/items/{productId}` — body: `quantity`
- `DELETE /api/cart/{cartId}/items/{productId}` — remove an item
- `DELETE /api/cart/{cartId}` — empty a bag
- `POST /api/orders` — body: `cartId`; the demo intentionally collects no customer address or email
- `GET /api/orders/{id}` — retrieve the resulting demo order

All order operations are simulations: no payment, fulfilment, shipping, or email is performed. The public demo intentionally stores no customer name, email, or address. Order references are random UUIDs. The cart identifier is an opaque browser-generated ID, not an account or authentication mechanism.

## Configuration

| Variable | Default | Purpose |
| --- | --- | --- |
| `PORT` | `8086` | HTTP port |
| `DEMO_CORS_ALLOWED_ORIGINS` | `http://localhost:4200` | Comma-separated frontend origins; set to the deployed HTTPS frontend origin(s) |
| `DEMO_DB_URL` | in-memory H2 | JDBC URL for persistent PostgreSQL or another configured JDBC database |
| `DEMO_DB_USERNAME` | `sa` | Database user |
| `DEMO_DB_PASSWORD` | empty | Database password; supply through the host secret manager |
| `DEMO_JPA_DDL_AUTO` | `update` | Hibernate schema mode; use migrations and `validate` for production |

H2 in-memory storage is intentionally the zero-setup default. Products are seeded at startup, while carts and orders disappear when the instance restarts. For persistence, supply a PostgreSQL JDBC URL and credentials. A free database may have sleeping, storage, or retention limits; verify current provider terms before relying on it.

## Frontend API origin

Set `apiBaseUrl` in `frontend/src/environments/environment.prod.ts` to the public API origin before building the Angular static bundle, or leave it empty and route `/api` to this service with a same-origin reverse proxy. This URL is public configuration, not a secret.

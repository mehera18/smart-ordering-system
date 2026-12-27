# SmartOMS — Smart Order Management System

SmartOMS is a microservices order-management project with a separate, lightweight public shopping demo. The demo reuses the existing Angular application and adds a standalone Spring Boot showcase API; it does not replace or simplify the original microservices.

## Public shopping demo

The recruiter-facing storefront includes a searchable/filterable product catalogue, product detail pages, a browser-associated demo bag, checkout, order confirmation, and the explicitly disclosed **SmartOMS AI Shopping Assistant**. The assistant is predefined catalogue/recommendation logic only—it does not call an LLM or an external AI API. Checkout creates a sample order without collecting customer contact or payment information; nothing is shipped.

### Local run

1. Start the showcase backend in `showcase-api` with `gradle bootRun` using Java 17+ and Gradle 8.14.5+.
2. In another terminal, run `npm ci` and `npm start` from `frontend`.
3. Open `http://localhost:4200`.

See [the showcase API guide](showcase-api/README.md) and [the frontend guide](frontend/README.md) for routes, environment configuration, and deployment notes. The API health check is `/actuator/health` on port 8086 by default.

## Original microservices

The original Auth, Product, Order, API Gateway, and Eureka projects remain in their existing folders and retain their service boundaries. Their distributed deployment still requires its configured database, Kafka, and service-discovery infrastructure; the public demo API intentionally does not depend on those components.

## Demo data and privacy

The showcase API seeds sample catalogue data at startup. Its default H2 database is in-memory, so demo carts and orders are temporary and reset when the service restarts. A persistent JDBC database can be configured with environment variables documented in the API guide. No credentials or API keys belong in the Angular bundle. The demo stores order-line summaries only, not customer contact details.

## Deployment status

This repository contains deployment-oriented application configuration and a container build for the showcase API, but no cloud deployment has been performed. Verify the current free-tier limits, database durability, cold-start behavior, and image-asset licensing/availability for the chosen provider before publishing.
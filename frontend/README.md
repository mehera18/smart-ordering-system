# SmartOMS public demo storefront

This is the existing Angular 14 frontend extended into the SmartOMS recruiter-facing demo. It connects to the standalone `showcase-api` service and does not call the original secured Product/Order APIs directly.

## Local development

1. Start the showcase API from `showcase-api` with `gradle bootRun` (Java 17+, Gradle 8.14.5+).
2. Run `npm ci` and `npm start` in this directory.
3. Visit `http://localhost:4200`.

The assistant is explicitly a predefined, catalogue-driven demo; it does not use an LLM or external AI API. Checkout creates a simulated order and collects no customer contact or payment information.

For a production static build, set `apiBaseUrl` in `src/environments/environment.prod.ts` to the public API origin, or use a same-origin proxy for `/api`, then run `npm run build`. The API URL is public configuration; no API key is placed in the browser bundle.

# FoodHub quality audit — 2026-12-07

## Result

The Spring Boot API and React/Vite frontend now build, and the backend integration suite passes on H2. The exercised HTTP workflow covers registration, login/JWT profile, public catalog, order creation, mock payment, owner order state changes, delivery assignment/status, customer tracking/review, and admin listing. This is an integration-test result against H2, not a claim that MySQL, Docker Compose, a production deployment, or browser automation has been verified.

## Executed checks

| Check | Result | Evidence / scope |
|---|---|---|
| `mvn test` (`backend/`) | PASS — 4 tests, 0 failures/errors | Spring Boot tests with MockMvc and H2 configured in MySQL compatibility mode; includes full customer→owner→delivery→review→admin journey. |
| `npm ci && npm run build` (`frontend/`) | PASS | Vite 6.0.7 production bundle built (76 modules). |
| Dependency audit from `npm ci` | NOTICE — 6 reported vulnerabilities (1 moderate, 5 high) | npm recommended `npm audit fix --force`; dependency upgrades were not applied because forced upgrades could introduce breaking changes. Review with `npm audit` before deployment. |
| JWT and role restrictions | PASS within integration coverage | Authenticated `/auth/me`, unauthenticated protected-route rejection, customer denial from admin route, and admin route under admin token. |
| Catalog search/pagination/sort | PASS within integration coverage | Seeded restaurant search and paged/sorted catalog requests. Menu supports name/price sort and query/category/vegetarian/price filters; vegetarian filtering is wired to restaurant listing. |
| Order/payment/delivery/review/admin workflow | PASS within integration coverage | Server-calculated total; mock payment and status changes observed by customer; review after delivery; admin inventories queried. |
| Persistence | PARTIALLY VERIFIED | Persistence is exercised within the H2-backed application test context. Live MySQL restart/durability was not tested. |
| Docker Compose | NOT RUN | Docker CLI/runtime unavailable for this audit. Dockerfiles/Compose are included as configuration, not reported as verified. |
| Swagger/Postman | INCLUDED, not end-to-end executed | OpenAPI describes implemented API routes; Postman collection supplies request templates. |
| Browser/UI end-to-end | NOT RUN | Frontend production build was verified, but no browser automation against a live API was performed. |

## Implemented safeguards and limitations

- Passwords are BCrypt-hashed; JWT bearer authentication and role-based method guards are used. Admin role cannot be selected during public registration.
- Pagination sizes are clamped and sort keys are allowlisted. Catalog and customer/owner/admin order query filtering is supported.
- Owner changes follow `PLACED → CONFIRMED → PREPARING → READY_FOR_PICKUP`; cancellation is allowed early. Delivery advances `ASSIGNED → OUT_FOR_DELIVERY → DELIVERED` and is restricted to the assigned partner.
- Order lines, totals and restaurant/item ownership are checked on order creation. Duplicate reviews and reviews for non-delivered/non-owned orders are rejected. Mock payment is not a payment processor.
- Logs omit passwords, JWTs and payment credentials. Demo credentials and local secrets are development examples only.
- SQL schema is reference DDL while application startup currently uses Hibernate schema update. Production use needs versioned migrations and security, privacy, load and deployment reviews.

## Remaining verification before production

Run Compose in an environment with Docker, verify MySQL startup/schema and restart durability, exercise the React UI against the API in a browser, review and remediate npm audit findings, and conduct a deployment-grade security review. No deployed URL or live MySQL test is claimed here.

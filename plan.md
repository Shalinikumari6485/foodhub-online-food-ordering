# FoodHub — Implementation Plan

## Implementation approach

Build the requested technologies as a portable, source-first full-stack repository. The backend is the first implementation milestone: Java 21, Spring Boot 3, Maven, Spring Security, stateless JWT authentication, Spring Data JPA, MySQL 8, Bean Validation, springdoc OpenAPI, and JUnit 5/Mockito. The React/Vite frontend uses JavaScript, Bootstrap 5, Axios, React Router, and Context API. The frontend reads its API base URL from an environment variable and runs independently from the Java API. Docker Compose starts MySQL and the backend; local commands and `.env.example` support development. Payment processing is intentionally a deterministic mock adapter, not a real payment provider.

REST APIs use `/api/v1` and DTOs rather than exposing persistence entities. Roles are `CUSTOMER`, `RESTAURANT_OWNER`, `DELIVERY_PARTNER`, and `ADMIN`. JWT filters authenticate requests; explicit authorities guard management, fulfillment, and administration operations. Passwords use BCrypt. Validation and a centralized exception response standardize malformed input and domain failures. Orders retain item/price snapshots, support status transitions and delivery assignment, and link customer, restaurant, payment, and delivery records. Reviews are associated with completed orders and menu/restaurant targets. Search, sort and pagination are provided on browse/history/list endpoints. Seed data includes realistic restaurants, categories, menu items, and role-specific sample users using development-only credentials clearly called out in README.

## Project structure

- `backend/`: Maven application, configuration, security, REST controllers, request/response DTOs, services, repositories, entities, validation, exceptions, seed runner, tests, and schema documentation.
- `frontend/`: Vite/React application, Bootstrap styles, routing, API client, authentication/cart contexts, customer browsing/cart/checkout/order tracking, and role-aware owner/delivery/admin screens.
- `docs/`: ER diagram, schema reference, API notes, and local run guide.
- `postman/`: importable collection and environment template.
- Root: `docker-compose.yml`, `.gitignore`, `.env.example`, README, and this plan.

## Design

Three possible visual directions: **Warm editorial food market** (probability 0.06); **Playful neon street-food arcade** (probability 0.03); **Quiet premium restaurant concierge** (probability 0.08). Selected: warm editorial food market.

- **Design Movement:** Contemporary editorial food-magazine design, with tactile paper-like surfaces and market-signage accents.
- **Core Principles:** Appetite-led imagery, readable hierarchy, friendly utility, and consistent role-aware navigation.
- **Color Philosophy:** Cream and ink create a calm menu canvas; tomato red signals action and appetite; herb green marks freshness and successful states.
- **Layout Paradigm:** A broad discovery masthead leads into an asymmetric restaurant rail and compact category strip, followed by a responsive card field; management screens favor clear operational tables and status lanes.
- **Signature Elements:** Oversized serif food headlines, pill-shaped cuisine/filter tags, and tiny herb-green status markers.
- **Interaction Philosophy:** Fast, obvious actions with cart feedback, clear order progress, and no hidden operational state.
- **Animation:** Restrained 160–220ms transitions; subtle card lift and image scale on hover; progress and cart changes animate briefly; honor reduced-motion preferences.
- **Typography System:** Georgia-style expressive serif for major food headlines, system sans for navigation and interface text; strong, compact numeric treatment for price and order state.
- **Brand Essence:** Local favorites, ordered without friction; personality: warm, capable, appetizing.
- **Brand Voice:** Direct, neighborly, specific. Example: “Tonight, sorted.” and “Good food is closer than you think.”
- **Wordmark & Logo:** A custom wordmark paired with a simple plate-and-leaf line mark, implemented as text/vector CSS rather than a default logo font.
- **Signature Brand Color:** Tomato red, used sparingly for the primary order action and key highlights.

## Scope and constraints

Implement the requested customer, restaurant owner, delivery partner and admin role flows. Build and test the backend before frontend work. Do not include live credentials or generated folders in the delivered ZIP. Mock payments only; no real card data is collected. The managed project is the frontend preview/source workspace; it does not run or host the Java backend. Deployment credentials and a production target are not specified, so delivery will be a buildable source repository plus local Docker instructions, not a claimed production deployment.

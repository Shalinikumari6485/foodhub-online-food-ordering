# FoodHub — food ordering marketplace

FoodHub is a full-stack food-ordering and restaurant-management project with a React/Vite client and a Spring Boot REST API. Frontend and backend are kept in separate folders. The API uses Spring Security with JWT, BCrypt password hashing, Spring Data JPA, MySQL for normal local use, and H2 for integration tests. A mock payment adapter is included; it does not process real payments.

## Requirements

- Java 21 and Maven 3.8+
- Node.js 20+ and npm
- MySQL 8+ for local persistent development (optional for frontend-only work)
- Docker Compose for the bundled MySQL/API/frontend stack (Docker runtime was not available during this audit, so the Compose stack is provided but not claimed as executed)

## Quick start: local processes

1. Start MySQL and create a database/user, or use `docker compose up -d mysql` from this directory.
2. Copy `.env.example` to `.env` and set unique local values for `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `DB_PASSWORD`, `DEMO_PASSWORD`, and a random `JWT_SECRET` (at least 32 characters). Local defaults are development examples only.
3. Start the API:

   ```bash
   cd backend
   export DB_URL='jdbc:mysql://localhost:3306/foodhub?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
   export DB_USERNAME=foodhub DB_PASSWORD='your-local-password'
   export JWT_SECRET='replace-with-a-random-secret-of-at-least-32-characters'
   export DEMO_PASSWORD='choose-a-unique-local-demo-password'
   mvn spring-boot:run
   ```

   The API defaults to `http://localhost:8080/api/v1`. Hibernate updates the schema (`DDL_AUTO=update`) and demo data is seeded by default. Set `DEMO_PASSWORD` explicitly to a unique local value for the seeded accounts (`owner@foodhub.local`, `delivery@foodhub.local`, `admin@foodhub.local`, and the demo customer). No reusable seed password or JWT signing key is provided by the production application configuration. Disable seeding using `SEED_DEMO_DATA=false` outside local development. Test-only fixtures use isolated H2 credentials and a test JWT key.

4. In another terminal start the frontend:

   ```bash
   cd frontend
   npm ci
   cp ../.env.example .env.local
   npm run dev
   ```

   Vite serves the application at `http://localhost:5173`. The client reads `VITE_API_URL` (default `http://localhost:8080/api/v1`). The UI supports customer discovery/search/filter/sorting, menu and cart, order placement, mock payment, order tracking/history, and role workspaces for owner, delivery partner, and admin. Data-driven views use API responses rather than hard-coded restaurant/order fixtures.

## Docker Compose

From the project root, set secure local values in `.env` and run:

```bash
docker compose up --build
```

Compose provides MySQL, the Spring Boot API, and the frontend served through Nginx. Open `http://localhost:8081`; the Nginx `/api/` reverse proxy forwards requests to the API. Compose has not been executed in this audit environment; verify the images and database connectivity in your Docker-enabled environment.

## API, data and tests

- Swagger UI when API is running: `http://localhost:8080/swagger-ui.html`.
- API routes and query parameters: [OpenAPI documentation](docs/openapi.yaml).
- Importable request collection: [Postman collection](postman/foodhub.postman_collection.json).
- Database tables and relationships: [schema notes](docs/database-schema.md), [SQL schema](backend/src/main/resources/schema.sql), and [ER diagram](docs/foodhub-erd.mmd) (PNG preview is alongside it).
- Full audit evidence and scope limitations: [quality audit](docs/quality-audit.md).

Run backend tests (they use an isolated H2 database in MySQL compatibility mode):

```bash
cd backend
mvn test
```

Run the frontend production build:

```bash
cd frontend
npm ci
npm run build
```

The integration suite covers registration/login/profile, protected-role denial, public catalog pagination, and a customer → mock payment → restaurant owner → delivery partner → review → admin workflow. It does not establish live MySQL durability, Docker startup, browser-level UI behavior, or production readiness. No deployment is claimed.

## Security and operating notes

Never commit `.env` or use the sample credentials/secrets outside an isolated local environment. The mock payment endpoint accepts an order ID only and must not be used for real transactions. JWT authentication is stateless; role endpoints are protected. Request logs avoid passwords, tokens, and payment credentials. The schema SQL documents the relational model; application startup currently uses Hibernate `ddl-auto` rather than automatically applying that SQL file as a migration. For production, use migrations, managed secrets, HTTPS, rate limiting, operational monitoring, and a real payment provider integration after a security review.

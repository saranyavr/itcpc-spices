# ITCPC Spices - Cardamom Trade Platform

Cardamom (elakkai) auction and trading app.
Daily flow: **Price update -> Auction -> Goods tons -> Billing -> Report**

## Tech and versions (everyone uses the SAME versions)

| Tool | Version |
|---|---|
| JDK (Temurin) | 21 |
| Spring Boot | 4.0.9 |
| Spring Modulith | 2.0.6 |
| PostgreSQL | 17 |
| Node.js (frontend, later) | 24 LTS |
| Angular CLI (later) | 22 |

springdoc 3.0.x and jjwt 0.12.x are set in `backend/pom.xml`.

## First-time setup (backend)

1. Install JDK 21, PostgreSQL 17, Git, IntelliJ IDEA.
2. Create the database (`psql -U postgres -c "CREATE DATABASE spices_db;"` or pgAdmin).
3. Copy `backend/src/main/resources/application-example.yml` to `application-local.yml`
   (same folder). Set your DB password and a JWT secret (`openssl rand -base64 48`).
   This file is gitignored. Never commit it.
4. Open the `backend` folder in IntelliJ (it uses its own Maven). Wait for dependencies.
5. Run `SpicesApplication`. Flyway creates all tables automatically.
6. Check http://localhost:8080/api/ping and http://localhost:8080/actuator/health
7. Swagger: http://localhost:8080/swagger-ui.html
   - `POST /api/auth/login` with `admin` / `Admin@123` (local profile only)
   - Copy the token, click **Authorize**, paste it.
   - `POST /api/auth/register` creates a pending trader; an admin must activate the account before login.
   - `GET /api/auth/me` returns the authenticated user and roles.
   - `GET /api/users/{userId}` is restricted to that user or an admin.
   - `PATCH /api/users/{userId}/status` is admin-only.

Tests (no database needed): in IntelliJ right-click `src/test/java` -> Run, or `cd backend && mvn verify` if Maven is installed.

## Project structure

```
backend/src/main/java/com/itcpc/spices/
  common/        OPEN shared module: security (JWT), config, exception handler, ApiResponse
  user/          auth, profiles, roles, account status
  pricing/       market price, open/close
  auction/       auctions, lots, bids, visit records
  inventory/     stock, goods tons
  billing/       bills
  notification/  alerts
  reporting/     reports and charts
backend/src/main/resources/db/migration/   Flyway SQL (V1__init.sql ...)
```

Each module uses the same sub-folders: `controller / service / repository / entity / dto`.

## Module rules (enforced by Spring Modulith, see ModularityTests)

Every folder directly under `com.itcpc.spices` is a **module**.

- Sub-packages (`controller`, `service`, `repository`, `entity`, `dto`) are **internal**. Another module cannot import them. The build fails if it does.
- If module B needs something from module A, A exposes it in A's **root package** (example: `com.itcpc.spices.auction.AuctionApi`, a public interface or small public class). B uses only that.
- Modules talk to each other through that API, or through events (Spring `ApplicationEventPublisher` + `@ApplicationModuleListener`), for example `PriceChangedEvent` -> notification module.
- Modules must not depend on each other in a circle.
- `common` is the only open module. Everyone may use it. Keep business logic out of it.
- Why: later any module (example `notification`) can be split into its own service without a rewrite.

## Team rules

- Branches: `main` (stable), `develop` (integration), `feature/<name>` (your work).
- Never push to `main` or `develop` directly. Open a Pull Request, 1 approval needed.
- CI (GitHub Actions) runs the tests on every PR. Do not merge a red PR.
- Daily: `git checkout develop && git pull origin develop`, then branch from it.
- DB change = NEW Flyway file (`V2__add_xyz.sql`). Never edit a file that is already pushed.
- Never return an entity from an API. Use a DTO.
- Never commit passwords or keys.

## Phases

1. Phase 1: Price, Auction, Tons, Billing, Report
2. Phase 2: Payment, Shipping, Mobile app (Docker added here for deployment)
3. Phase 3: AI features

## Frontend

Not added yet. When the backend APIs are ready, from the repo root:

```
ng new frontend --routing --style=scss
```

# Logistics & Transport Management System

A monolithic logistics/transport management system: vehicle, driver and customer masters,
trip lifecycle with location checkpoints and expenses, GST-aware invoicing, driver salary
settlement, and reporting.

**Stack:** Java 21, Spring Boot 3.3, PostgreSQL 16, Flyway, Thymeleaf + Bootstrap 5, Spring
Security 6 (session auth, RBAC), OpenPDF, Apache POI.

## Modules

| Area | Highlights |
|---|---|
| Security & RBAC | Session-based login, BCrypt, roles ADMIN / MANAGER / OPERATOR / ACCOUNTANT |
| Vehicles, Drivers, Customers | CRUD masters, document/license expiry alerts, GST state master |
| Trips | LR-numbered trips, Planned→In Transit→Delivered→POD Received→Closed workflow, checkpoints, expenses, per-trip P&L |
| Invoicing | Gap-free FY-scoped invoice numbers (`INV/2026-27/0001`), CGST+SGST / IGST / RCM, payments with TDS, PDF, customer ledger |
| Salary | Fixed / per-trip / per-km structures, advance register auto-adjusted into monthly settlements, PDF/Excel export |
| Reports | Trip profitability, vehicle P&L, customer aging (30/60/90), diesel consumption, driver earnings - all Excel/PDF exportable |

## Prerequisites

- Java 21 (`JAVA_HOME` pointing at a JDK 21 install)
- Maven 3.9+
- Docker (for Postgres locally, or the full containerized stack)

## Local development

```bash
# 1. Start Postgres only
docker compose up -d postgres

# 2. Run the app against it (dev profile - see application-dev.yml for defaults)
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

App: http://localhost:8080 — default login `admin` / `Admin@123` (change this immediately
outside a throwaway dev environment; it's seeded by `V2__seed_data.sql`).

Run tests: `mvn test`

## Configuration

Profiles: `dev`, `uat`, `prod` (`application-{profile}.yml`), selected via
`SPRING_PROFILES_ACTIVE`. No secrets are hardcoded — everything below is read from
environment variables at runtime.

| Variable | Purpose | Default |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` / `uat` / `prod` | `dev` |
| `DB_HOST`, `DB_PORT`, `DB_NAME` | Postgres connection | `localhost`, `5432`, `logistics_dev` |
| `DB_USERNAME`, `DB_PASSWORD` | Postgres credentials | `logistics` / `logistics` (dev only — override in uat/prod) |
| `UPLOADS_DIR` | Where uploaded files (receipts, PODs, photos, logos) are stored, outside the webroot | `./uploads` |

`prod`/`uat` set `server.servlet.session.cookie.secure=true`, so the app must sit behind
HTTPS (the bundled nginx config, or your own) — a plain-HTTP browser won't send the
session cookie back and logins will appear to silently fail.

## Docker deployment

```bash
# One-time: generate a TLS cert for nginx (see nginx/certs/README.md for a real-cert option)
openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
  -keyout nginx/certs/privkey.pem -out nginx/certs/fullchain.pem -subj "/CN=localhost"

# Build and start everything: Postgres, the app, and nginx as a TLS-terminating reverse proxy
docker compose up -d --build

# Watch it come up
docker compose logs -f app
```

- App is reachable directly on `:8080` and via nginx on `:443` (self-signed cert warning
  is expected until you swap in a real one).
- Override any variable from the table above with a `.env` file next to `docker-compose.yml`
  or `-e` flags; `docker-compose.yml` only has non-secret defaults inline.
- The Dockerfile is multi-stage (Maven build → slim JRE runtime, non-root user) so the
  shipped image doesn't carry the JDK or build tooling.

## Backup strategy

All durable state lives in exactly two places, so backing up the system means backing up
both, consistently:

1. **PostgreSQL** — logical dump, e.g.:
   ```bash
   docker compose exec postgres pg_dump -U logistics logistics_dev | gzip > backup-$(date +%F).sql.gz
   ```
   Restore with `gunzip -c backup-*.sql.gz | docker compose exec -T postgres psql -U logistics logistics_dev`.
2. **Uploads volume** (`logistics_uploads` — receipts, PODs, driver photos, document scans,
   company logo): back up the Docker volume or bind-mounted directory alongside the DB dump,
   e.g. `docker run --rm -v logistics_uploads:/data -v $(pwd):/backup alpine tar czf /backup/uploads-$(date +%F).tar.gz -C /data .`

Take both backups in the same run so they stay point-in-time consistent (a DB row
referencing a file that doesn't exist yet in an out-of-sync uploads backup is the failure
mode to avoid). Schedule via cron/systemd timer; retention and off-site copy are an
operational decision for whoever runs this in production.

## Health & metrics

`GET /actuator/health` is public (used by the Docker healthcheck); other actuator endpoints
require the `ADMIN` role.

## Notable trade-offs

- **Trip LR numbers** use a plain Postgres `SEQUENCE` (gaps on rollback are acceptable —
  uniqueness is what matters). **Invoice numbers** use a locked per-financial-year counter
  row instead (`UPDATE ... RETURNING`), because they're a GST legal document that must never
  have gaps or duplicates.
- **Trip P&L**'s "driver cost allocation" term is a manually-entered placeholder until it
  can be auto-computed from the driver's salary structure (Phase 5) on a per-trip basis —
  the salary module settles monthly, not per trip, so wiring it in isn't a straight line.

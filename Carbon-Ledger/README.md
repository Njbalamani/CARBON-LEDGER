# CarbonLedger deployment folder

Self-contained Docker Compose deployment for **CarbonLedger**. It contains the
full project source (backend + frontend) and runs everything together with
PostgreSQL and Redis. Copy this folder to any server with Docker and deploy.

## Layout

```
Carbon-Ledger/            <- you are here (self-contained deployable project)
├── docker-compose.yml    <- production-style stack
├── deploy.env.example    <- copy to .env and edit secrets
├── deploy.ps1            <- Windows helper
├── deploy.sh             <- Linux/macOS helper
├── README.md
├── backend/              <- Spring Boot API source + Dockerfile
└── frontend/             <- React/Vite source + Dockerfile + nginx.conf
```

## Deploy

```powershell
# Windows
./deploy.ps1 -Build
```

```bash
# Linux/macOS
./deploy.sh --build
```

Or manually:

```bash
cp deploy.env.example .env      # then edit .env secrets
docker compose up -d --build
docker compose ps
```

## Access

| Service  | URL                                  |
|----------|--------------------------------------|
| Frontend | http://localhost/                    |
| Backend  | http://localhost:8080                |
| API docs | http://localhost:8080/api/docs       |
| Health   | http://localhost:8080/actuator/health |

Demo login (when `DEMO_DATA=true`): `admin@carbonledger.local` / `ChangeMe@123`.

## Common commands

```bash
docker compose logs -f backend    # follow backend logs
docker compose down               # stop stack
docker compose down -v            # stop and delete data volumes
```

## Notes

- **Secrets:** change `DB_PASSWORD`, `JWT_SECRET`, and `ENCRYPTION_KEY` in `.env`.
- **Schema:** the project has no migration tool yet, so the first run uses
  `DDL_AUTO=update`. Switch to `validate` once the schema is established.
- **Demo data:** set `DEMO_DATA=false` for a real production deployment.
- Promote to a real server by copying **this folder only** to that host and
  running `deploy.sh --build` (Docker + Docker Compose required).

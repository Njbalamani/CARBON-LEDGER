<div align="center">

# CarbonLedger

### Enterprise Carbon Accounting & ESG Compliance Platform

Measure, calculate, audit, and report greenhouse gas emissions across **Scope 1, 2, and 3** with traceable calculations and version-controlled emission factors.

[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6?logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

**Repository:** [Njbalamani/CARBON-LEDGER](https://github.com/Njbalamani/CARBON-LEDGER) &nbsp;|&nbsp; **Folder:** `Carbon-Ledger`

</div>

---

## Table of Contents
- [Overview](#overview)
- [Key Features](#key-features)
- [Architecture](#architecture)
- [Calculation Flow](#calculation-flow)
- [Report Workflow](#report-workflow)
- [Data Model (ER Diagram)](#data-model-er-diagram)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [Environment Configuration](#environment-configuration)
- [Run Commands](#run-commands)
- [Demo Accounts (Local Dev)](#demo-accounts-local-dev)
- [API & Documentation](#api--documentation)
- [Testing](#testing)
- [Security & Data Integrity](#security--data-integrity)
- [Deployment Notes](#deployment-notes)
- [License](#license)

## Overview
**CarbonLedger** is a full-stack enterprise sustainability platform that helps organizations capture activity data, apply governed emission factors, produce reproducible CO2e calculations, and generate audit-ready ESG reports. Every calculation is traceable to its inputs, factor version, method, timestamp, and actor.

## Key Features
- **Organization Management** — Organizations, business units, departments, facilities, reporting periods, role-based users.
- **Scope 1 / 2 / 3 Accounting** — Direct emissions, purchased energy, and configurable value-chain categories.
- **Emission Factor Library** — Versioned factors, source/region/year metadata, approval workflow, sample-data labeling.
- **Transparent Calculation Engine** — `Emissions = Activity Data × Emission Factor` with unit conversion and stored provenance.
- **Supplier Management** — Supplier profiles, emission submissions, evidence notes, verification status.
- **Reduction Planning** — Targets, initiatives, progress tracking, and labeled scenario projections (not measured values).
- **ESG Reporting** — Scope summaries, CSV/PDF exports, report records with Draft → In Review → Approved → Published workflow.
- **Audit & Verification** — Evidence uploads, verification workflows, immutable audit trail, calculation traceability.
- **Dashboards & Comparisons** — Scope split, facility/BU/category trends, year/scope/facility comparisons.
- **Security** — JWT auth, RBAC, org-level data isolation, BCrypt passwords, validated inputs.

## Architecture

```mermaid
flowchart LR
    U[Users / Roles] --> FE[React + TypeScript Frontend]
    FE -->|REST / JSON + JWT| BE[Spring Boot API]
    BE --> SEC[Security\nJWT + RBAC + Org Isolation]
    BE --> ENG[Calculation Engine\nUnit Conversion + CO2e]
    BE --> SVC[Domain Services\nOrg/Factors/Reporting/Audit]
    SVC --> DB[(PostgreSQL / H2 Dev)]
    SVC --> FS[(Document Storage)]
    SVC --> CACHE[(Redis Cache\nOptional)]
    BE --> DOC[Swagger / OpenAPI]
```

## Calculation Flow

```mermaid
flowchart TD
    A[Record Activity Data\nScope, Qty, Unit, Facility, Period] --> B[Select Emission Factor]
    B --> C{Factor approved?\nNon-sample}
    C -- No --> X[Reject / Use only labeled sample in dev]
    C -- Yes --> D[Normalize Units]
    D --> E[CO2e = Normalized Qty x Factor Value]
    E --> F[Persist Calculation Result]
    F --> G[Store Provenance\nactivity, factor version, method,\ntimestamp, actor, notes]
    G --> H[Audit Log Entry]
    H --> I[Dashboards / Reports / Exports]
```

## Report Workflow

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> IN_REVIEW: Submit for review
    IN_REVIEW --> APPROVED: Approve
    IN_REVIEW --> DRAFT: Return for correction
    APPROVED --> PUBLISHED: Publish
    APPROVED --> DRAFT: Revise (new version)
    PUBLISHED --> DRAFT: New revision cycle
```

## Data Model (ER Diagram)

```mermaid
erDiagram
    ORGANIZATIONS ||--o{ BUSINESS_UNITS : has
    ORGANIZATIONS ||--o{ FACILITIES : has
    ORGANIZATIONS ||--o{ DEPARTMENTS : has
    ORGANIZATIONS ||--o{ REPORTING_PERIODS : defines
    ORGANIZATIONS ||--o{ USERS : manages
    ORGANIZATIONS ||--o{ EMISSION_ACTIVITIES : owns
    ORGANIZATIONS ||--o{ EMISSION_FACTORS : owns
    ORGANIZATIONS ||--o{ SUPPLIERS : manages
    ORGANIZATIONS ||--o{ REDUCTION_TARGETS : sets
    ORGANIZATIONS ||--o{ REPORT_RECORDS : generates
    EMISSION_FACTORS ||--o{ EMISSION_FACTOR_VERSIONS : versions
    EMISSION_ACTIVITIES ||--o{ EMISSION_CALCULATIONS : produces
    EMISSION_FACTOR_VERSIONS ||--o{ EMISSION_CALCULATIONS : pinned_to
    SUPPLIERS ||--o{ SUPPLIER_SUBMISSIONS : submits
    REDUCTION_TARGETS ||--o{ REDUCTION_INITIATIVES : tracks
    ORGANIZATIONS ||--o{ AUDIT_RECORDS : logs
    ORGANIZATIONS ||--o{ VERIFICATION_WORKFLOWS : reviews
```

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.4, Spring Security, Spring Data JPA, Hibernate, Validation |
| Frontend | React 19, TypeScript, Vite, Tailwind CSS, Recharts, Lucide Icons |
| Database | PostgreSQL (prod), H2 file DB (dev) |
| Cache | Redis (optional) / Spring simple cache |
| API | REST, Swagger / OpenAPI |
| Auth | JWT (stateless), BCrypt, RBAC |
| Reports | CSV export, PDF (OpenPDF) |

## Project Structure

```text
Carbon-Ledger/
├── backend/                 # Spring Boot API
│   ├── src/main/java/com/carbonledger/
│   │   ├── calculation/     # Calculation engine + results
│   │   ├── factors/         # Emission factors & versions
│   │   ├── emissions/       # Activity data
│   │   ├── organization/    # Org/BU/Dept/Period
│   │   ├── facility/        # Facilities
│   │   ├── supplier/        # Suppliers & submissions
│   │   ├── reduction/       # Targets, initiatives, scenarios
│   │   ├── reporting/       # Reports, exports, comparisons
│   │   ├── audit/           # Audit trail & verification
│   │   ├── documents/       # Evidence uploads
│   │   ├── security/        # JWT/RBAC
│   │   └── dashboard/       # Aggregated metrics
│   └── src/test/java/       # Engine/calculation tests
├── frontend/                # React + Vite app
│   └── src/pages/           # Dashboard, Scopes, Factors, Reports, Audit, etc.
├── docs/                    # Architecture, ERD, API, methodology, testing
├── .env.example
├── docker-compose.yml       # Optional local stack
└── README.md
```

## Prerequisites
- **Java 21+** (JDK)
- **Maven 3.9+**
- **Node.js 20+** and **npm**
- **PostgreSQL 15+** (for production profile)
- **Redis** (optional, when `CACHE_PROVIDER=redis`)

## Installation & Setup

### 1. Clone the repository
```bash
git clone https://github.com/Njbalamani/CARBON-LEDGER.git
cd CARBON-LEDGER
```

### 2. Backend setup
```bash
cd backend
mvn clean install
```

### 3. Frontend setup
```bash
cd frontend
npm install
```

### 4. Configure environment
```bash
# from project root
cp .env.example .env
# update values (JWT_SECRET, DB credentials, etc.)
```

## Environment Configuration

| Variable | Description | Example |
|---|---|---|
| `PORT` | Backend port | `8080` |
| `SPRING_PROFILES_ACTIVE` | `dev` or `prod` | `dev` |
| `JWT_SECRET` | JWT signing secret (>=32 chars) | `replace-with-long-random-secret` |
| `JWT_EXPIRATION_MINUTES` | Token expiry | `480` |
| `DB_URL` | JDBC URL (prod) | `jdbc:postgresql://localhost:5432/carbonledger` |
| `DB_USERNAME` / `DB_PASSWORD` | DB credentials | `carbonledger` / `change-me` |
| `CACHE_PROVIDER` | `simple` or `redis` | `simple` |
| `REDIS_URL` | Redis URL | `redis://localhost:6379` |
| `CORS_ORIGINS` | Allowed frontend origins | `http://localhost:5173` |
| `UPLOAD_DIR` | Document storage path | `uploads` |
| `DEMO_DATA` | Seed local demo data | `true` (dev only) |

## Run Commands

### Backend (development)
```bash
cd backend
mvn spring-boot:run
```
Backend: `http://localhost:8080`  
Swagger: `http://localhost:8080/api/docs`

### Backend (production profile)
```bash
cd backend
mvn clean package -DskipTests
java -jar target/carbonledger.jar --spring.profiles.active=prod
```

### Frontend (development)
```bash
cd frontend
npm run dev
```
Frontend: `http://localhost:5173` (proxies `/api` to backend)

### Frontend (production build)
```bash
cd frontend
npm run build
npm run preview
```

### Docker (optional)
```bash
docker compose up --build
```

## Demo Accounts (Local Dev)
> Available only when `DEMO_DATA=true`. For local development/testing only.

| Role | Email | Password |
|---|---|---|
| Super Admin | `admin@carbonledger.local` | `ChangeMe@123` |
| Sustainability Manager | `manager@carbonledger.local` | `ChangeMe@123` |
| ESG Analyst | `analyst@carbonledger.local` | `ChangeMe@123` |
| Auditor | `auditor@carbonledger.local` | `ChangeMe@123` |
| Executive Viewer | `executive@carbonledger.local` | `ChangeMe@123` |

## API & Documentation
- Swagger UI: `http://localhost:8080/api/docs`
- OpenAPI JSON: `http://localhost:8080/api/schema`
- Docs: [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md), [`docs/API.md`](docs/API.md), [`docs/ERD.md`](docs/ERD.md), [`docs/CALCULATION_METHODOLOGY.md`](docs/CALCULATION_METHODOLOGY.md), [`docs/INSTALLATION.md`](docs/INSTALLATION.md), [`docs/TESTING.md`](docs/TESTING.md)

## Testing

```bash
cd backend
mvn test
```

Includes:
- `EmissionCalculationEngineTest` — formula, unit conversion, validation.
- `CalculationEngineTraceabilityTest` — reproducibility and stable rounding.

Frontend build check:
```bash
cd frontend
npm run build
```

## Security & Data Integrity
- Emission calculations store factor version, normalized inputs, method, timestamp, and actor for reproducibility.
- Sample emission factors are labeled **SAMPLE ONLY** and must be replaced with verified official sources before real reporting.
- No hardcoded dashboard/report totals; values are computed from stored calculation records.
- JWT + RBAC + organization-level isolation enforced server-side.
- Do not commit secrets; use environment variables.

## Deployment Notes
This project is prepared for GitHub and standard deployment.

```bash
# initial push (example)
git init
git add .
git commit -m "Initial commit: CarbonLedger platform"
git branch -M main
git remote add origin https://github.com/Njbalamani/CARBON-LEDGER.git
git push -u origin main
```

For production: set `DEMO_DATA=false`, use strong `JWT_SECRET`/DB credentials, configure PostgreSQL/Redis, and serve frontend behind HTTPS.

## License

This project is licensed under the **MIT License**. See the [LICENSE](LICENSE) file for details.

**Copyright (c) 2026 N J Bala Manikantan**

---
<div align="center">
Built with care for transparent, auditable, and sustainable enterprise reporting.
</div>

# CarbonLedger Architecture

## Overview
CarbonLedger is a layered enterprise application:
- **Frontend (React/TS)**: role-aware SPA for data capture, calculation, reporting, audit, and dashboards.
- **Backend (Spring Boot)**: REST API with JWT auth, RBAC, org-level isolation, validation, and audit logging.
- **Data (PostgreSQL/H2 dev)**: normalized entities for org structure, activities, factors/versions, calculations, suppliers, reductions, documents, workflows, reports.
- **Cache (Redis optional)**: Spring cache abstraction (`simple` dev / `redis` prod).

## Key design decisions
1. **Calculation engine separated from controllers**
   - `calculation/EmissionCalculationEngine` is pure calculation/unit-conversion logic.
   - `CalculationService` orchestrates persistence, provenance, and audit.
2. **Provenance & reproducibility**
   - `EmissionCalculation` stores activity input, normalized quantity/unit, factor value/unit, factor version reference, method, GWP reference, timestamp, actor, notes.
   - Factors are versioned (`EmissionFactorVersion`); calculations reference the exact version used.
3. **Data integrity / governance**
   - Factor approval workflow; non-sample factors must be APPROVED before use.
   - Sample factors are explicitly labeled and blocked from approval-as-official.
   - Report workflow states: DRAFT -> IN_REVIEW -> APPROVED -> PUBLISHED (revision returns to DRAFT and increments version).
4. **Security**
   - Stateless JWT + BCrypt passwords.
   - Role-based access (Spring Security) + service-level organization isolation.
   - No secrets committed; env-based config.
5. **Auditability**
   - Audit records for key actions (calculations, factor lifecycle, verifications).
   - Verification workflows and supporting document metadata/storage.

## Module map (backend)
- `organization`, `facility`, `emissions` (activity data)
- `factors` (factor + versions)
- `calculation` (engine + persisted results)
- `supplier`, `reduction`, `reporting`, `dashboard`
- `audit`, `documents`
- `security`, `user`, `config`, `common`

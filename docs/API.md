# API Overview

Base URL: `/api` (Swagger UI: `/api/docs`)

## Auth
- `POST /api/auth/login` — JWT login
- `POST /api/auth/register` — register (controlled use)
- `GET /api/auth/me`

## Organization
- `POST/GET /api/organizations`, `GET /api/organizations/{id}`
- `POST /api/organizations/business-units`, `GET /api/organizations/{orgId}/business-units`
- `POST /api/organizations/departments`, `GET /api/organizations/{orgId}/departments`
- `POST /api/organizations/periods`, `GET /api/organizations/{orgId}/periods`

## Facilities
- `POST /api/facilities`, `GET /api/facilities/organization/{orgId}`, `GET/PUT /api/facilities/{id}`

## Activities (Scope 1/2/3)
- `POST /api/activities`, `GET /api/activities/organization/{orgId}?scope=`, `GET /api/activities/{id}`

## Emission factors (versioned)
- `POST /api/factors?organizationId=`
- `PUT /api/factors/{id}`
- `POST /api/factors/{id}/approve`
- `GET /api/factors/organization/{orgId}`
- `GET /api/factors/{id}/versions`

## Calculations (traceable)
- `POST /api/calculations`
- `GET /api/calculations/organization/{orgId}`
- `GET /api/calculations/{id}`

## Suppliers
- `POST/GET /api/suppliers...` (org scoped) + submissions + review

## Reductions
- `POST/GET /api/reductions/targets` / initiatives (org scoped)
- `POST /api/reductions/scenario` (labeled projection)
- `GET /api/reductions/organization/{orgId}/measured-total`

## Reporting
- `GET /api/reports/organization/{orgId}/summary`
- `POST /api/reports` (create draft record)
- `GET /api/reports/organization/{orgId}/records`
- `POST /api/reports/{id}/status` (workflow)
- `GET /api/reports/organization/{orgId}/export.csv|.pdf`

## Audit & documents
- `GET /api/audit/organization/{orgId}/records`
- `GET/POST /api/audit/organization/{orgId}/workflows` (+ decision)
- `POST /api/documents/upload`, `GET /api/documents/organization/{orgId}`, `GET /api/documents/{id}/download`

## Users / Dashboard
- `GET/POST /api/users` (org-scoped; admin constraints)
- `GET /api/dashboard/organization/{orgId}`

All org-scoped endpoints enforce organization isolation for non-super-admin users.

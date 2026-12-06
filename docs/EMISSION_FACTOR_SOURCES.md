# Emission Factor Source Documentation

## Policy
CarbonLedger does **not** ship official emission factors as authoritative data. Official factors vary by jurisdiction, year, methodology, and scope boundary.

## Demo/seed data
The local dev seed (`DemoDataConfig`, enabled when `app.demo-data=true`) inserts a small set of factors clearly marked:
- `sampleData=true`
- name includes `SAMPLE`
- notes: "SAMPLE ONLY - not an official emission factor. Replace with a verified source before production reporting."
- status APPROVED only for local demo convenience; the system blocks approving sample-marked factors as official via the approval API.

**Do not use seeded sample factors for external reporting.**

## Recommended official sources (configure per organization/jurisdiction)
Use verified, versioned sources appropriate to reporting boundary and period:
- **US EPA** — Emission Factors Hub / eGRID (electricity, fuels)
- **UK DEFRA / DESNZ** — UK Government GHG Conversion Factors (annual)
- **IEA** — electricity/energy factors (licensed)
- **IPCC** — AR6/AR5 GWP values and national inventory guidelines
- **National inventories/regulators** — e.g., India CEA/BEE grid factors, EU EEA, etc.
- **Supplier-specific** — verified EPD/PCF/LCA documents (Scope 3)

## Required metadata when registering a factor
- Name/category/scope
- Region and applicability
- Source organization + publication year + reference/document link (in notes)
- Activity unit and result unit (e.g., kgCO2e/kWh)
- Factor value and version/change note
- Review/expiry date
- Approval status and approver (workflow)

## Versioning rule
When a factor changes, create/update to a new factor version. Existing calculations remain linked to the prior `factor_version_id` and stay reproducible.

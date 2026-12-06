# Verification & Testing Guide

## Automated tests (backend)
From `backend/`:
```bash
mvn test
```

Included tests:
- `EmissionCalculationEngineTest` — core formula, unit conversion, incompatible units, negative input rejection.
- `CalculationEngineTraceabilityTest` — reproducibility (same inputs => same result) and stable rounding.

## Manual smoke test (local)
1. Start backend (`mvn spring-boot:run`) and frontend (`npm run dev`).
2. Login as `manager@carbonledger.local` / `ChangeMe@123`.
3. Confirm dashboard shows non-hardcoded totals computed from seeded calculations.
4. Add an activity (Scope 1/2/3) in Activity Data.
5. Add/choose an emission factor (note SAMPLE label) and run a calculation.
6. Open Calculations: verify result shows factor version, normalized qty, method, actor, timestamp.
7. Create a report record and move Draft -> In Review -> Approved -> Published.
8. Export CSV/PDF from Reports and confirm line items match calculations.
9. Upload a supporting document and create/decide a verification workflow; confirm audit trail records appear.
10. Create a reduction target and run a scenario (projection labeled as not measured).

## Security checks
- Confirm a non-super-admin cannot access another org's IDs (service-level enforcement).
- Confirm JWT required for `/api/**` except auth/docs/health.
- Confirm uploaded filenames are sanitized and stored under org folder.

## Known environment limitation
This workspace session could not execute Maven/npm builds because Maven is not installed and PowerShell script execution for npm.ps1 is restricted; source and tests were added and should be run in a normal dev shell.

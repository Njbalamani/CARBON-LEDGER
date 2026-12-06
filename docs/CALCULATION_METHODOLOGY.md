# Calculation Methodology

## Core formula
**Emissions (kgCO2e) = Normalized Activity Data × Emission Factor**

- Activity data is captured as `quantity + unit` (e.g., litres, kWh, km).
- Emission factor is stored as `factorValue + resultUnit/activityUnit` (e.g., kgCO2e/kWh).
- The engine normalizes activity quantity into the factor's activity unit when units are compatible.

## Unit handling
Supported conversion families (base-normalized):
- Mass: g, kg, t/tonne
- Volume: l/litre, m3
- Energy: kWh, MWh, GWh
- Distance: km, mile
- Transport work: tkm; passenger-km/pkm

Incompatible conversions (e.g., kg -> kWh) are rejected. Unknown units are rejected.

## Provenance (stored per calculation)
Each `EmissionCalculation` stores:
- activity reference (scope/category/facility/period/org context)
- input quantity/unit
- normalized quantity/unit
- factor reference + **factor version reference/number**
- factor value used + factor unit
- result kgCO2e
- method (`ACTIVITY_X_FACTOR`), GWP reference (optional), calculation version
- calculatedAt timestamp and calculatedBy actor
- notes

This makes every result reproducible even if a factor is later updated (new version).

## Factor governance
- Factors have versions; updates create a new version.
- Non-sample factors must be `APPROVED` before use in calculations.
- Sample/demo factors are flagged `sampleData=true` and labeled "SAMPLE ONLY"; they are blocked from being approved as official.

## Scope handling
- Scope 1: direct (stationary/mobile combustion, fugitives, process)
- Scope 2: purchased energy (electricity/heating/cooling/steam); method noted at activity/calculation level (location/market where applicable)
- Scope 3: configured categories (purchased goods/services, transport, travel, commuting, waste, etc.); exclusions can be documented in notes/config.

## Reporting
- Dashboard/report totals are aggregated from stored calculation records.
- Exports (CSV/PDF) include line-item traceability fields.
- Reduction "scenario" outputs are projections based on user assumptions and are explicitly labeled as non-measured.

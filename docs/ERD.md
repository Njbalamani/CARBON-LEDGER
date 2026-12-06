# Database ERD (Logical)

```mermaid
erDiagram
  ORGANIZATIONS ||--o{ BUSINESS_UNITS : has
  ORGANIZATIONS ||--o{ DEPARTMENTS : has
  ORGANIZATIONS ||--o{ FACILITIES : has
  ORGANIZATIONS ||--o{ REPORTING_PERIODS : defines
  ORGANIZATIONS ||--o{ USER_ACCOUNTS : contains
  ORGANIZATIONS ||--o{ EMISSION_ACTIVITIES : records
  ORGANIZATIONS ||--o{ EMISSION_FACTORS : owns
  ORGANIZATIONS ||--o{ SUPPLIERS : manages
  ORGANIZATIONS ||--o{ REDUCTION_TARGETS : sets
  ORGANIZATIONS ||--o{ SUPPORTING_DOCUMENTS : stores
  ORGANIZATIONS ||--o{ AUDIT_RECORDS : logs
  ORGANIZATIONS ||--o{ VERIFICATION_WORKFLOWS : reviews
  ORGANIZATIONS ||--o{ REPORT_RECORDS : generates

  BUSINESS_UNITS ||--o{ FACILITIES : includes
  BUSINESS_UNITS ||--o{ DEPARTMENTS : contains
  BUSINESS_UNITS ||--o{ EMISSION_ACTIVITIES : attributed_to

  FACILITIES ||--o{ EMISSION_ACTIVITIES : occurs_at
  DEPARTMENTS ||--o{ EMISSION_ACTIVITIES : owns
  REPORTING_PERIODS ||--o{ EMISSION_ACTIVITIES : covers
  REPORTING_PERIODS ||--o{ SUPPLIER_SUBMISSIONS : covers
  REPORTING_PERIODS ||--o{ REPORT_RECORDS : scopes

  EMISSION_FACTORS ||--o{ EMISSION_FACTOR_VERSIONS : versions
  EMISSION_ACTIVITIES ||--o{ EMISSION_CALCULATIONS : calculated_by
  EMISSION_FACTORS ||--o{ EMISSION_CALCULATIONS : uses
  EMISSION_FACTOR_VERSIONS ||--o{ EMISSION_CALCULATIONS : pinned_to

  SUPPLIERS ||--o{ SUPPLIER_SUBMISSIONS : submits
  REDUCTION_TARGETS ||--o{ REDUCTION_INITIATIVES : tracks

  USER_ACCOUNTS {
    uuid id
    uuid organization_id
    string fullName
    string email
    string passwordHash
    enum role
    boolean active
  }

  EMISSION_ACTIVITIES {
    uuid id
    uuid organization_id
    uuid facility_id
    uuid reporting_period_id
    enum scopeType
    string category
    string activityType
    decimal quantity
    string unit
    date activityDate
    string dataSource
    string status
  }

  EMISSION_FACTORS {
    uuid id
    uuid organization_id
    string name
    enum scopeType
    decimal factorValue
    string activityUnit
    string resultUnit
    int versionNumber
    string status
    boolean sampleData
  }

  EMISSION_CALCULATIONS {
    uuid id
    uuid activity_id
    uuid factor_id
    uuid factor_version_id
    decimal inputQuantity
    string inputUnit
    decimal normalizedQuantity
    string normalizedUnit
    decimal factorValueUsed
    decimal resultKgCo2e
    string method
    string calculationVersion
    instant calculatedAt
    string calculatedBy
  }

  REPORT_RECORDS {
    uuid id
    uuid organization_id
    uuid reporting_period_id
    string title
    string reportType
    enum status
    int versionNumber
    string summarySnapshot
  }
```

## Notes
- `EmissionCalculation` pins `factor_version_id` for reproducibility.
- Org-scoped tables carry `organization_id` for tenant isolation.
- `ReportingStatus`: DRAFT, IN_REVIEW, APPROVED, PUBLISHED. `VerificationStatus`: PENDING, APPROVED, REJECTED, CORRECTION_REQUESTED.

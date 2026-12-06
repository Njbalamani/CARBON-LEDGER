package com.carbonledger.common;

import lombok.Getter;

@Getter
public enum Role {
    SUPER_ADMIN("Super Administrator", "Full platform and organization administration"),
    SUSTAINABILITY_MANAGER("Sustainability Manager", "Owns targets, factors, reports and reduction programmes"),
    ESG_ANALYST("ESG Analyst", "Enters activity data, runs calculations and prepares reports"),
    FACILITY_MANAGER("Facility Manager", "Manages assigned facilities and facility activity data"),
    DEPARTMENT_MANAGER("Department Manager", "Reviews departmental activity and reduction initiatives"),
    SUPPLIER("Supplier", "Submits supplier emissions data and supporting evidence"),
    AUDITOR("Auditor", "Reviews evidence, verification workflows and audit trails"),
    EXECUTIVE_VIEWER("Executive Viewer", "Read-only access to dashboards and published reports");

    private final String label;
    private final String description;

    Role(String label, String description) {
        this.label = label;
        this.description = description;
    }
}

package com.finance.enums;

public enum Role {
    VIEWER,    // Read-only access to dashboard and records
    ANALYST,   // Read + create/update records + access insights
    ADMIN      // Full access including user management
}

package com.chidinma.Public.Budget.Transparency.Platform.enums;

public enum UserRole {
    SYSTEM_ADMIN,
    TREASURY_OFFICER,    // Can upload financial data
    MINISTRY_OFFICER,    // Can update project status
    AUDITOR,             // Read-only audit access
    CITIZEN,             // Public user with alerts
    JOURNALIST,          // Enhanced access with downloads
    PUBLIC
}

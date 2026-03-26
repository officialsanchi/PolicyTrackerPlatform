package com.chidinma.Policy.Tracker.Platform.enums;

public enum PolicyCategory {
    HEALTHCARE("Healthcare & Public Health"),
    EDUCATION("Education & Training"),
    ECONOMY("Economic Development & Finance"),
    ENVIRONMENT("Environment & Climate"),
    SECURITY("National Security & Defense"),
    JUSTICE("Justice & Legal Reform"),
    INFRASTRUCTURE("Infrastructure & Transport"),
    SOCIAL_WELFARE("Social Welfare & Housing"),
    TECHNOLOGY("Technology & Digital Rights"),
    GOVERNANCE("Governance & Anti-Corruption");

    private final String description;

    PolicyCategory(String description) {
        this.description = description;
    }

    public String getDescription() { return description; }
}

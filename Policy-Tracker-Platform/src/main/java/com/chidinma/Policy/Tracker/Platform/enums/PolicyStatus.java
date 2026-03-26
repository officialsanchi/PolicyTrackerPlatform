package com.chidinma.Policy.Tracker.Platform.enums;

public enum PolicyStatus {
    DRAFT("Draft", "Being prepared by legislators"),
    PROPOSED("Proposed", "Officially introduced to legislature"),
    COMMITTEE_REVIEW("In Committee", "Under committee review and hearings"),
    PUBLIC_CONSULTATION("Public Consultation", "Open for public comments"),
    HOUSE_REVIEW("House Review", "Being debated in lower house"),
    SENATE_REVIEW("Senate Review", "Being debated in upper house"),
    CONFERENCE("Conference Committee", "Reconciling differences between houses"),
    APPROVED("Approved", "Passed by legislature"),
    EXECUTIVE_REVIEW("Executive Review", "Awaiting presidential/gubernatorial assent"),
    ASSENTED("Assented", "Signed into law by executive"),
    REJECTED("Rejected", "Vetoed or defeated"),
    IMPLEMENTATION("Implementation", "Being implemented by agencies"),
    EVALUATION("Evaluation", "Post-implementation review"),
    REPEALED("Repealed", "No longer in force");

    private final String displayName;
    private final String description;

    PolicyStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
}

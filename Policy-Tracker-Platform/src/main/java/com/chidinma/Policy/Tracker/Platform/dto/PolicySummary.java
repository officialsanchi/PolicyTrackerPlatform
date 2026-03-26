package com.chidinma.Policy.Tracker.Platform.dto;

import com.chidinma.Policy.Tracker.Platform.enums.PolicyCategory;
import com.chidinma.Policy.Tracker.Platform.enums.PolicyStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class PolicySummary {
    private Long id;
    private String billNumber;
    private String title;
    private PolicyCategory category;
    private PolicyStatus status;
    private String sponsor;
    private LocalDate lastActionDate;
    private Integer supportVotes;
    private Integer opposeVotes;
    private Double publicSentiment;
}

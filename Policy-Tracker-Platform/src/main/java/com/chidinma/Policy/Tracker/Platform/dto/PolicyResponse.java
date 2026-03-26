package com.chidinma.Policy.Tracker.Platform.dto;

import com.chidinma.Policy.Tracker.Platform.enums.PolicyCategory;
import com.chidinma.Policy.Tracker.Platform.enums.PolicyStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class PolicyResponse {
    private Long id;
    private String billNumber;
    private String title;
    private String shortSummary;
    private PolicyCategory category;
    private String categoryDescription;
    private PolicyStatus status;
    private String statusDescription;
    private String sponsor;
    private String sponsorParty;
    private String committee;
    private LocalDate introducedDate;
    private LocalDate lastActionDate;
    private LocalDate expectedVoteDate;
    private Integer daysInCurrentStage;
    private Integer supportVotes;
    private Integer opposeVotes;
    private Double publicSentimentScore;
    private Integer totalComments;
    private List<String> tags;
    private List<StatusHistoryDTO> statusHistory;
}

package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
@Data
@Builder
public class ProjectDetailResponse {
    private Long id;
    private String projectCode;
    private String projectName;
    private String ministryName;
    private String description;
    private String location;
    private String contractorName;
    private String status;
    private LocalDate startDate;
    private LocalDate expectedCompletionDate;
    private LocalDate actualCompletionDate;
    private BigDecimal budgetAllocation;
    private BigDecimal amountSpent;
    private BigDecimal completionPercentage;
    private List<MilestoneResponse> milestones;
    private List<String> documentUrls;
    private String riskLevel;
}

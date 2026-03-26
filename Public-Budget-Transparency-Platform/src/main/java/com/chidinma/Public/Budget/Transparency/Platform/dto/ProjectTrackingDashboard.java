package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
@Data
@Builder
public class ProjectTrackingDashboard {
    private long totalProjects;
    private long completedProjects;
    private long delayedProjects;
    private long suspendedProjects;
    private BigDecimal totalBudgetAllocated;
    private BigDecimal totalAmountSpent;
    private List<ProjectDetailResponse> criticalProjects;
}

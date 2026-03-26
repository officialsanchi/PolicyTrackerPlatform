package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class BudgetSummaryResponse {
    private String fiscalYear;
    private String governmentName;
    private String status;
    private BigDecimal totalBudget;
    private BigDecimal totalRevenue;
    private BigDecimal deficitSurplus;
    private BigDecimal totalSpent;
    private BigDecimal utilizationRate;
    private long totalMinistries;
    private long totalProjects;
    private long activeProjects;
}

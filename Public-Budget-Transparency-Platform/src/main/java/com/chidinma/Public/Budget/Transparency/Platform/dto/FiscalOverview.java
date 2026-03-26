package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
public class FiscalOverview {
    private BigDecimal totalBudget;
    private BigDecimal totalSpent;
    private BigDecimal remaining;
    private BigDecimal utilizationRate;
    private Map<String, BigDecimal> revenueVsExpenditure;
}

package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TrendAnalysis {
    private List<MonthlyTrend> monthlySpending;
    private List<QuarterlyComparison> quarterlyPerformance;
}

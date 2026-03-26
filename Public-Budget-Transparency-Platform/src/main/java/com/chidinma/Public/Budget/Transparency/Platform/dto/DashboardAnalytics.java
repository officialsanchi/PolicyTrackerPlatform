package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardAnalytics {
    private FiscalOverview fiscalOverview;
    private SpendingBreakdown spendingBreakdown;
    private ProjectPerformance projectPerformance;
    private VarianceAlerts varianceAlerts;
    private TrendAnalysis trends;
}

package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
@Data
@Builder
public class VarianceAlerts {
    private long highRiskItems; // >20% variance
    private long mediumRiskItems; // 10-20% variance
    private List<VarianceAnalysis> topRisks;
}

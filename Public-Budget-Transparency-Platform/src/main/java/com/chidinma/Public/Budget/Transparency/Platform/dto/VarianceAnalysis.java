package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class VarianceAnalysis {
    private String category;
    private BigDecimal budgeted;
    private BigDecimal actual;
    private BigDecimal variance;
    private String varianceDirection; // OVER, UNDER, ON_TRACK
    private String riskLevel;
}

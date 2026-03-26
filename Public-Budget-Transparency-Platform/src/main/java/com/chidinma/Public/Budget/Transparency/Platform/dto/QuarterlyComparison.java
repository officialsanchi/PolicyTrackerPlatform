package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class QuarterlyComparison {
    private String quarter;
    private BigDecimal thisYear;
    private BigDecimal lastYear;
    private double changePercentage;
}

package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class BarChartData {
    private String category;
    private BigDecimal value1;
    private BigDecimal value2;
}

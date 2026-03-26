package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
@Data
@Builder
public class PieChartData {
    private String label;
    private BigDecimal value;
    private String color;
}

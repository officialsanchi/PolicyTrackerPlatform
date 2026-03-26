package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class MonthlyTrend {
    private String month;
    private BigDecimal budgeted;
    private BigDecimal actual;
    private BigDecimal cumulative;
}

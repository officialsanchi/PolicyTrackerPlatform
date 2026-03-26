package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
@Data
@Builder
public class TimeSeriesData {
    private String date;
    private BigDecimal budgeted;
    private BigDecimal actual;
}

package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
@Data
@Builder
public class MinistryRanking {
    private String ministryName;
    private BigDecimal budget;
    private BigDecimal spent;
    private BigDecimal utilizationRate;
    private int rankBySpending;
}

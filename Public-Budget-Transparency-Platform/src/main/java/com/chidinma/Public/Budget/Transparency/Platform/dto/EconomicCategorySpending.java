package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
@Data
@Builder
public class EconomicCategorySpending {
    private String category;
    private BigDecimal amount;
    private double percentageOfTotal;
}

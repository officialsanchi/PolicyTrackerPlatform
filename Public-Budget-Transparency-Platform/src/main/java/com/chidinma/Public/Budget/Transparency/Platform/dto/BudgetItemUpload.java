package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BudgetItemUpload {
    private String ministryCode;
    private String itemCode;
    private String itemName;
    private String economicCategory;
    private BigDecimal allocatedAmount;
}

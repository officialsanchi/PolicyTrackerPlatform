package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class LineItemDetail {
    private String itemCode;
    private String itemName;
    private String economicCategory;
    private BigDecimal allocated;
    private BigDecimal spent;
    private BigDecimal variance;
    private BigDecimal utilizationRate;
}

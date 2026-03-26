package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class MinistryBudgetDetail {
    private Long ministryId;
    private String ministryCode;
    private String ministryName;
    private String sector;
    private BigDecimal allocatedAmount;
    private BigDecimal actualSpending;
    private BigDecimal utilizationRate;
    private long projectCount;
    private List<LineItemDetail> topExpenditures;
}

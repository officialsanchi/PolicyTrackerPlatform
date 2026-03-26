package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SpendingBreakdown {
    private List<SectorSpending> bySector;
    private List<EconomicCategorySpending> byEconomicCategory;
    private List<MinistryRanking> topSpendingMinistries;
}

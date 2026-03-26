package com.chidinma.Public.Budget.Transparency.Platform.service;

import com.chidinma.Public.Budget.Transparency.Platform.dto.*;
import com.chidinma.Public.Budget.Transparency.Platform.entity.BudgetLineItem;
import com.chidinma.Public.Budget.Transparency.Platform.entity.FiscalYear;
import com.chidinma.Public.Budget.Transparency.Platform.entity.Ministry;
import com.chidinma.Public.Budget.Transparency.Platform.repository.BudgetLineItemRepository;
import com.chidinma.Public.Budget.Transparency.Platform.repository.FinancialTransactionRepository;
import com.chidinma.Public.Budget.Transparency.Platform.repository.FiscalYearRepository;
import com.chidinma.Public.Budget.Transparency.Platform.repository.GovernmentProjectRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final FiscalYearRepository fiscalYearRepository;
    private final BudgetLineItemRepository budgetLineItemRepository;
    private final FinancialTransactionRepository transactionRepository;
    private final GovernmentProjectRepository projectRepository;
    private final MinistryRepository ministryRepository;

    public AnalyticsService(FiscalYearRepository fiscalYearRepository,
                            BudgetLineItemRepository budgetLineItemRepository,
                            FinancialTransactionRepository transactionRepository,
                            GovernmentProjectRepository projectRepository,
                            MinistryRepository ministryRepository) {
        this.fiscalYearRepository = fiscalYearRepository;
        this.budgetLineItemRepository = budgetLineItemRepository;
        this.transactionRepository = transactionRepository;
        this.projectRepository = projectRepository;
        this.ministryRepository = ministryRepository;
    }

    @Cacheable(value = "analytics", key = "'dashboard_' + #fiscalYearId")
    public DashboardAnalytics getDashboardAnalytics(Long fiscalYearId) {
        return DashboardAnalytics.builder()
                .fiscalOverview(getFiscalOverview(fiscalYearId))
                .spendingBreakdown(getSpendingBreakdown(fiscalYearId))
                .projectPerformance(getProjectPerformance(fiscalYearId))
                .varianceAlerts(getVarianceAlerts(fiscalYearId))
                .trends(getTrendAnalysis(fiscalYearId))
                .build();
    }

    private FiscalOverview getFiscalOverview(Long fiscalYearId) {
        FiscalYear fy = fiscalYearRepository.findById(fiscalYearId).orElseThrow();

        BigDecimal totalSpent = transactionRepository.sumExpendituresByFiscalYear(fiscalYearId);
        if (totalSpent == null) totalSpent = BigDecimal.ZERO;

        BigDecimal totalBudget = BigDecimal.valueOf(fy.getTotalBudgetAmount());
        BigDecimal remaining = totalBudget.subtract(totalSpent);

        BigDecimal utilization = BigDecimal.ZERO;
        if (totalBudget.compareTo(BigDecimal.ZERO) > 0) {
            utilization = totalSpent.multiply(BigDecimal.valueOf(100))
                    .divide(totalBudget, 2, RoundingMode.HALF_UP);
        }

        // Monthly revenue vs expenditure (mock data structure)
        Map<String, BigDecimal> monthly = new LinkedHashMap<>();
        LocalDate start = fy.getStartDate();
        for (int i = 0; i < 12; i++) {
            LocalDate month = start.plusMonths(i);
            String key = month.format(DateTimeFormatter.ofPattern("MMM yyyy"));
            monthly.put(key, totalSpent.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP));
        }

        return FiscalOverview.builder()
                .totalBudget(totalBudget)
                .totalSpent(totalSpent)
                .remaining(remaining)
                .utilizationRate(utilization)
                .revenueVsExpenditure(monthly)
                .build();
    }

    private SpendingBreakdown getSpendingBreakdown(Long fiscalYearId) {
        // By sector
        List<Object[]> sectorData = budgetLineItemRepository.sumBySector(fiscalYearId);
        List<SectorSpending> sectors = sectorData.stream()
                .map(row -> {
                    String sectorName = (String) row[0];
                    BigDecimal allocated = (BigDecimal) row[1];
                    BigDecimal spent = row[2] != null ? (BigDecimal) row[2] : BigDecimal.ZERO;

                    BigDecimal rate = BigDecimal.ZERO;
                    if (allocated.compareTo(BigDecimal.ZERO) > 0) {
                        rate = spent.multiply(BigDecimal.valueOf(100))
                                .divide(allocated, 2, RoundingMode.HALF_UP);
                    }

                    return SectorSpending.builder()
                            .sectorName(sectorName)
                            .allocated(allocated)
                            .spent(spent)
                            .utilizationRate(rate)
                            .projectCount(0) // Would need additional query
                            .build();
                })
                .collect(Collectors.toList());

        // By economic category
        List<Object[]> categoryData = budgetLineItemRepository.sumByEconomicCategory(fiscalYearId);
        BigDecimal total = categoryData.stream()
                .map(row -> (BigDecimal) row[1])
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<EconomicCategorySpending> categories = categoryData.stream()
                .map(row -> {
                    String cat = (String) row[0];
                    BigDecimal amount = (BigDecimal) row[1];
                    double pct = total.compareTo(BigDecimal.ZERO) > 0 ?
                            amount.multiply(BigDecimal.valueOf(100)).divide(total, 2, RoundingMode.HALF_UP).doubleValue() : 0;

                    return EconomicCategorySpending.builder()
                            .category(cat)
                            .amount(amount)
                            .percentageOfTotal(pct)
                            .build();
                })
                .collect(Collectors.toList());

        // Top ministries
        List<Object[]> ministryData = transactionRepository.sumExpendituresByMinistry(fiscalYearId);
        List<MinistryRanking> rankings = new ArrayList<>();
        int rank = 1;
        for (Object[] row : ministryData) {
            Long ministryId = (Long) row[0];
            BigDecimal spent = (BigDecimal) row[1];

            Ministry m = ministryRepository.findById(ministryId).orElse(null);
            if (m != null) {
                rankings.add(MinistryRanking.builder()
                        .ministryName(m.getMinistryName())
                        .budget(BigDecimal.valueOf(m.getTotalBudgetAllocation() != null ? m.getTotalBudgetAllocation() : 0))
                        .spent(spent)
                        .utilizationRate(BigDecimal.ZERO) // Calculate
                        .rankBySpending(rank++)
                        .build());
            }
        }

        return SpendingBreakdown.builder()
                .bySector(sectors)
                .byEconomicCategory(categories)
                .topSpendingMinistries(rankings)
                .build();
    }

    private ProjectPerformance getProjectPerformance(Long fiscalYearId) {
        // Implementation would aggregate project data
        return ProjectPerformance.builder().build();
    }

    private VarianceAlerts getVarianceAlerts(Long fiscalYearId) {
        List<BudgetLineItem> highRisk = budgetLineItemRepository.findHighVarianceItems(fiscalYearId);

        List<VarianceAnalysis> analyses = highRisk.stream()
                .map(item -> {
                    BigDecimal variance = item.getActualSpending().subtract(item.getAllocatedAmount());
                    return VarianceAnalysis.builder()
                            .category(item.getItemName())
                            .budgeted(item.getAllocatedAmount())
                            .actual(item.getActualSpending())
                            .variance(variance.abs())
                            .varianceDirection(variance.compareTo(BigDecimal.ZERO) > 0 ? "OVER" : "UNDER")
                            .riskLevel("HIGH")
                            .build();
                })
                .collect(Collectors.toList());

        returnVarianceAlerts.builder()
                .highRiskItems(highRisk.size())
                .mediumRiskItems(0) // Would calculate separately
                .topRisks(analyses)
                .build();
    }

    private TrendAnalysis getTrendAnalysis(Long fiscalYearId) {
        List<Object[]> dailySpending = transactionRepository.sumExpendituresByDate(fiscalYearId);

        List<MonthlyTrend> monthly = new ArrayList<>();
        BigDecimal cumulative = BigDecimal.ZERO;

        // Group by month
        Map<String, BigDecimal> monthlyMap = new LinkedHashMap<>();
        for (Object[] row : dailySpending) {
            LocalDate date = (LocalDate) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            String month = date.format(DateTimeFormatter.ofPattern("MMM yyyy"));
            monthlyMap.merge(month, amount, BigDecimal::add);
        }

        for (Map.Entry<String, BigDecimal> entry : monthlyMap.entrySet()) {
            cumulative = cumulative.add(entry.getValue());
            monthly.add(MonthlyTrend.builder()
                    .month(entry.getKey())
                    .actual(entry.getValue())
                    .cumulative(cumulative)
                    .build());
        }

        return TrendAnalysis.builder()
                .monthlySpending(monthly)
                .build();
    }

    // ==================== VISUALIZATION DATA ====================

    public VisualizationData getVisualizationData(Long fiscalYearId) {
        return VisualizationData.builder()
                .pieChartData(getPieChartData(fiscalYearId))
                .timeSeriesData(getTimeSeriesData(fiscalYearId))
                .comparisonData(getComparisonData(fiscalYearId))
                .heatmapData(getHeatmapData(fiscalYearId))
                .build();
    }

    private List<PieChartData> getPieChartData(Long fiscalYearId) {
        List<Object[]> data = budgetLineItemRepository.sumByEconomicCategory(fiscalYearId);

        String[] colors = {"#FF6384", "#36A2EB", "#FFCE56", "#4BC0C0", "#9966FF"};
        int i = 0;

        List<PieChartData> result = new ArrayList<>();
        for (Object[] row : data) {
            result.add(PieChartData.builder()
                    .label((String) row[0])
                    .value((BigDecimal) row[1])
                    .color(colors[i % colors.length])
                    .build());
            i++;
        }
        return result;
    }

    private List<TimeSeriesData> getTimeSeriesData(Long fiscalYearId) {
        List<Object[]> data = transactionRepository.sumExpendituresByDate(fiscalYearId);

        return data.stream()
                .map(row -> TimeSeriesData.builder()
                        .date(((LocalDate) row[0]).toString())
                        .actual((BigDecimal) row[1])
                        .build())
                .collect(Collectors.toList());
    }

    private List<BarChartData> getComparisonData(Long fiscalYearId) {
        List<BudgetLineItem> items = budgetLineItemRepository.findByFiscalYearId(fiscalYearId);

        return items.stream()
                .limit(10)
                .map(i -> BarChartData.builder()
                        .category(i.getItemName())
                        .value1(i.getAllocatedAmount())
                        .value2(i.getActualSpending())
                        .build())
                .collect(Collectors.toList());
    }

    private Map<String, Object> getHeatmapData(Long fiscalYearId) {
        // Ministry vs Month heatmap
        Map<String, Object> heatmap = new HashMap<>();
        // Implementation would create a matrix of ministry spending by month
        return heatmap;
    }
    }

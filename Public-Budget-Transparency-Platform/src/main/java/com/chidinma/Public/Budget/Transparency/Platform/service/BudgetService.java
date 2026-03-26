package com.chidinma.Public.Budget.Transparency.Platform.service;

import com.chidinma.Public.Budget.Transparency.Platform.dto.*;
import com.chidinma.Public.Budget.Transparency.Platform.entity.*;
import com.chidinma.Public.Budget.Transparency.Platform.enums.FiscalYearStatus;
import com.chidinma.Public.Budget.Transparency.Platform.enums.TransactionType;
import com.chidinma.Public.Budget.Transparency.Platform.repository.BudgetLineItemRepository;
import com.chidinma.Public.Budget.Transparency.Platform.repository.FinancialTransactionRepository;
import com.chidinma.Public.Budget.Transparency.Platform.repository.FiscalYearRepository;
import jakarta.transaction.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BudgetService {
    private final FiscalYearRepository fiscalYearRepository;
    private final BudgetLineItemRepository budgetLineItemRepository;
    private final MinistryRepository ministryRepository;
    private final GovernmentTierRepository tierRepository;
    private final FinancialTransactionRepository transactionRepository;

    public BudgetService(FiscalYearRepository fiscalYearRepository,
                         BudgetLineItemRepository budgetLineItemRepository,
                         MinistryRepository ministryRepository,
                         GovernmentTierRepository tierRepository,
                         FinancialTransactionRepository transactionRepository) {
        this.fiscalYearRepository = fiscalYearRepository;
        this.budgetLineItemRepository = budgetLineItemRepository;
        this.ministryRepository = ministryRepository;
        this.tierRepository = tierRepository;
        this.transactionRepository = transactionRepository;
    }

    // ==================== BUDGET UPLOAD ====================

    @Transactional
    @CacheEvict(value = {"budgets", "analytics"}, allEntries = true)
    public BudgetSummaryResponse uploadBudget(UploadBudgetRequest request,
                                              MultipartFile budgetFile) {
        GovernmentTier tier = tierRepository.findById(request.getGovernmentTierId())
                .orElseThrow(() -> new RuntimeException("Government tier not found"));

        // Create fiscal year
        FiscalYear fiscalYear = FiscalYear.builder()
                .governmentTier(tier)
                .yearLabel(request.getFiscalYear())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .totalBudgetAmount(request.getTotalBudgetAmount().longValue())
                .status(FiscalYearStatus.DRAFT)
                .build();

        FiscalYear saved = fiscalYearRepository.save(fiscalYear);

        // Process line items from request or file
        List<BudgetItemUpload> items = request.getLineItems();
        if (items == null || items.isEmpty()) {
            items = parseBudgetFile(budgetFile);
        }

        // Save line items
        for (BudgetItemUpload item : items) {
            Ministry ministry = ministryRepository.findByMinistryCodeAndGovernmentTierId(
                    item.getMinistryCode(), tier.getId()).orElse(null);

            BudgetLineItem lineItem = BudgetLineItem.builder()
                    .fiscalYear(saved)
                    .ministry(ministry)
                    .itemCode(item.getItemCode())
                    .itemName(item.getItemName())
                    .economicCategory(item.getEconomicCategory())
                    .allocatedAmount(item.getAllocatedAmount())
                    .actualSpending(BigDecimal.ZERO)
                    .releasedAmount(BigDecimal.ZERO)
                    .build();

            budgetLineItemRepository.save(lineItem);
        }

        return getBudgetSummary(saved.getId());
    }

    private List<BudgetItemUpload> parseBudgetFile(MultipartFile file) {
        List<BudgetItemUpload> items = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) { // Skip header
                    firstLine = false;
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    BudgetItemUpload item = new BudgetItemUpload();
                    item.setMinistryCode(parts[0].trim());
                    item.setItemCode(parts[1].trim());
                    item.setItemName(parts[2].trim());
                    item.setEconomicCategory(parts[3].trim());
                    item.setAllocatedAmount(new BigDecimal(parts[4].trim()));
                    items.add(item);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse budget file", e);
        }

        return items;
    }

    // ==================== BUDGET QUERYING ====================

    @Cacheable(value = "budgets", key = "#fiscalYearId")
    public BudgetSummaryResponse getBudgetSummary(Long fiscalYearId) {
        FiscalYear fy = fiscalYearRepository.findById(fiscalYearId)
                .orElseThrow(() -> new RuntimeException("Fiscal year not found"));

        BigDecimal totalSpent = transactionRepository.sumExpendituresByFiscalYear(fiscalYearId);
        if (totalSpent == null) totalSpent = BigDecimal.ZERO;

        long ministryCount = ministryRepository.countByGovernmentTierId(fy.getGovernmentTier().getId());

        BigDecimal utilizationRate = BigDecimal.ZERO;
        if (fy.getTotalBudgetAmount() != null && fy.getTotalBudgetAmount() > 0) {
            utilizationRate = totalSpent
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(fy.getTotalBudgetAmount()), 2, RoundingMode.HALF_UP);
        }

        return BudgetSummaryResponse.builder()
                .fiscalYear(fy.getYearLabel())
                .governmentName(fy.getGovernmentTier().getName())
                .status(fy.getStatus().name())
                .totalBudget(BigDecimal.valueOf(fy.getTotalBudgetAmount()))
                .totalSpent(totalSpent)
                .utilizationRate(utilizationRate)
                .totalMinistries(ministryCount)
                .build();
    }

    public List<MinistryBudgetDetail> getMinistryBreakdown(Long fiscalYearId) {
        List<Ministry> ministries = ministryRepository.findByFiscalYearId(fiscalYearId);

        return ministries.stream().map(m -> {
            List<BudgetLineItem> items = budgetLineItemRepository
                    .findByMinistryIdAndFiscalYearId(m.getId(), fiscalYearId);

            BigDecimal allocated = items.stream()
                    .map(BudgetLineItem::getAllocatedAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal spent = items.stream()
                    .map(BudgetLineItem::getActualSpending)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal utilization = BigDecimal.ZERO;
            if (allocated.compareTo(BigDecimal.ZERO) > 0) {
                utilization = spent.multiply(BigDecimal.valueOf(100))
                        .divide(allocated, 2, RoundingMode.HALF_UP);
            }

            List<LineItemDetail> topItems = items.stream()
                    .sorted(Comparator.comparing(BudgetLineItem::getActualSpending).reversed())
                    .limit(5)
                    .map(i -> LineItemDetail.builder()
                            .itemCode(i.getItemCode())
                            .itemName(i.getItemName())
                            .economicCategory(i.getEconomicCategory())
                            .allocated(i.getAllocatedAmount())
                            .spent(i.getActualSpending())
                            .variance(i.getAllocatedAmount().subtract(i.getActualSpending()))
                            .utilizationRate(i.getUtilizationRate())
                            .build())
                    .collect(Collectors.toList());

            return MinistryBudgetDetail.builder()
                    .ministryId(m.getId())
                    .ministryCode(m.getMinistryCode())
                    .ministryName(m.getMinistryName())
                    .sector(m.getSector())
                    .allocatedAmount(allocated)
                    .actualSpending(spent)
                    .utilizationRate(utilization)
                    .topExpenditures(topItems)
                    .build();
        }).collect(Collectors.toList());
    }

    // ==================== VARIANCE ANALYSIS ====================

    public List<VarianceAnalysis> getVarianceAnalysis(Long fiscalYearId) {
        List<BudgetLineItem> items = budgetLineItemRepository.findByFiscalYearId(fiscalYearId);

        return items.stream()
                .filter(i -> i.getAllocatedAmount().compareTo(BigDecimal.ZERO) > 0)
                .map(i -> {
                    BigDecimal variance = i.getActualSpending().subtract(i.getAllocatedAmount());
                    BigDecimal variancePercent = variance
                            .multiply(BigDecimal.valueOf(100))
                            .divide(i.getAllocatedAmount(), 2, RoundingMode.HALF_UP);

                    String direction;
                    String risk;

                    if (variancePercent.abs().compareTo(new BigDecimal("20")) > 0) {
                        direction = variance.compareTo(BigDecimal.ZERO) > 0 ? "OVER" : "UNDER";
                        risk = "HIGH";
                    } else if (variancePercent.abs().compareTo(new BigDecimal("10")) > 0) {
                        direction = variance.compareTo(BigDecimal.ZERO) > 0 ? "OVER" : "UNDER";
                        risk = "MEDIUM";
                    } else {
                        direction = "ON_TRACK";
                        risk = "LOW";
                    }

                    return VarianceAnalysis.builder()
                            .category(i.getFunctionalClassification() != null ? i.getFunctionalClassification() : i.getItemName())
                            .budgeted(i.getAllocatedAmount())
                            .actual(i.getActualSpending())
                            .variance(variance.abs())
                            .varianceDirection(direction)
                            .riskLevel(risk)
                            .build();
                })
                .sorted(Comparator.comparing(VarianceAnalysis::getVariance).reversed())
                .collect(Collectors.toList());
    }

    // ==================== TRANSACTION RECORDING ====================

    @Transactional
    @CacheEvict(value = {"budgets", "analytics"}, allEntries = true)
    public void recordTransaction(Long fiscalYearId, FinancialTransaction transaction) {
        FiscalYear fy = fiscalYearRepository.findById(fiscalYearId)
                .orElseThrow(() -> new RuntimeException("Fiscal year not found"));

        transaction.setFiscalYear(fy);
        transaction.setVerificationHash(generateHash(transaction));
        transactionRepository.save(transaction);

        // Update corresponding budget line item
        if (transaction.getBudgetLineItemCode() != null) {
            List<BudgetLnieItem> items = budgetLineItemRepository.findByFiscalYearId(fiscalYearId);
            items.stream()
                    .filter(i -> i.getItemCode().equals(transaction.getBudgetLineItemCode()))
                    .findFirst()
                    .ifPresent(item -> {
                        if (transaction.getTransactionType() == TransactionType.EXPENDITURE) {
                            item.setActualSpending(item.getActualSpending().add(transaction.getAmount()));
                        } else if (transaction.getTransactionType() == TransactionType.RELEASE) {
                            item.setReleasedAmount(item.getReleasedAmount().add(transaction.getAmount()));
                        }
                        item.calculateUtilization();
                        item.setLastUpdated(LocalDate.now().atStartOfDay());
                        budgetLineItemRepository.save(item);
                    });
        }
    }

    private String generateHash(FinancialTransaction t) {
        String data = String.format("%d|%s|%s|%s",
                t.getFiscalYear().getId(), t.getTransactionType(), t.getAmount(), System.currentTimeMillis());
        return Base64.getEncoder().encodeToString(data.getBytes());
    }
}

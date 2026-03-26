package com.chidinma.Public.Budget.Transparency.Platform.repository;

import com.chidinma.Public.Budget.Transparency.Platform.entity.BudgetLineItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface BudgetLineItemRepository extends JpaRepository<BudgetLineItem, Long> {
    List<BudgetLineItem> findByFiscalYearId(Long fiscalYearId);

    List<BudgetLineItem> findByMinistryIdAndFiscalYearId(Long ministryId, Long fiscalYearId);

    @Query("SELECT b.functionalClassification, SUM(b.allocatedAmount), SUM(b.actualSpending) " +
            "FROM BudgetLineItem b WHERE b.fiscalYear.id = :fiscalYearId " +
            "GROUP BY b.functionalClassification")
    List<Object[]> sumBySector(@Param("fiscalYearId") Long fiscalYearId);

    @Query("SELECT b.economicCategory, SUM(b.allocatedAmount) " +
            "FROM BudgetLineItem b WHERE b.fiscalYear.id = :fiscalYearId " +
            "GROUP BY b.economicCategory")
    List<Object[]> sumByEconomicCategory(@Param("fiscalYearId") Long fiscalYearId);

    @Query("SELECT b FROM BudgetLineItem b WHERE b.fiscalYear.id = :fiscalYearId " +
            "AND ABS(b.allocatedAmount - b.actualSpending) / b.allocatedAmount > 0.2")
    List<BudgetLineItem> findHighVarianceItems(@Param("fiscalYearId") Long fiscalYearId);
}

package com.chidinma.Public.Budget.Transparency.Platform.repository;

import com.chidinma.Public.Budget.Transparency.Platform.entity.FinancialTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
@Repository
public interface FinancialTransactionRepository extends JpaRepository<FinancialTransaction, Long> {
    @Query("SELECT SUM(t.amount) FROM FinancialTransaction t " +
            "WHERE t.fiscalYear.id = :fiscalYearId AND t.transactionType = 'EXPENDITURE'")
    BigDecimal sumExpendituresByFiscalYear(@Param("fiscalYearId") Long fiscalYearId);

    @Query("SELECT t.transactionDate, SUM(t.amount) FROM FinancialTransaction t " +
            "WHERE t.fiscalYear.id = :fiscalYearId AND t.transactionType = 'EXPENDITURE' " +
            "GROUP BY t.transactionDate ORDER BY t.transactionDate")
    List<Object[]> sumExpendituresByDate(@Param("fiscalYearId") Long fiscalYearId);

    @Query("SELECT t.ministry.id, SUM(t.amount) FROM FinancialTransaction t " +
            "WHERE t.fiscalYear.id = :fiscalYearId AND t.transactionType = 'EXPENDITURE' " +
            "GROUP BY t.ministry.id ORDER BY SUM(t.amount) DESC")
    List<Object[]> sumExpendituresByMinistry(@Param("fiscalYearId") Long fiscalYearId);
}

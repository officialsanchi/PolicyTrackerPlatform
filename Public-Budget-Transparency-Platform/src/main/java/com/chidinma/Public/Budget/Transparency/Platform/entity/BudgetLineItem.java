package com.chidinma.Public.Budget.Transparency.Platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "budget_line_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BudgetLineItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fiscal_year_id", nullable = false)
    private FiscalYear fiscalYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ministry_id")
    private Ministry ministry;

    @Column(nullable = false)
    private String itemCode; // COA code: 21010101

    @Column(nullable = false)
    private String itemName;

    private String description;

    private String economicCategory; // Personnel, Overhead, Capital

    private String functionalClassification; // Health, Education, Defense

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal allocatedAmount;

    @Column(precision = 19, scale = 2)
    private BigDecimal revisedAmount; // Supplementary budgets

    @Column(precision = 19, scale = 2)
    private BigDecimal actualSpending;

    @Column(precision = 19, scale = 2)
    private BigDecimal releasedAmount; // Funds actually released

    @Column(precision = 5, scale = 2)
    private BigDecimal utilizationRate; // actual/allocated * 100

    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime lastUpdated;

    public void calculateUtilization() {
        if (allocatedAmount != null && allocatedAmount.compareTo(BigDecimal.ZERO) > 0) {
            this.utilizationRate = actualSpending
                    .multiply(BigDecimal.valueOf(100))
                    .divide(allocatedAmount, 2, BigDecimal.ROUND_HALF_UP);
        }
    }
}

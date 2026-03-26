package com.chidinma.Public.Budget.Transparency.Platform.entity;

import com.chidinma.Public.Budget.Transparency.Platform.enums.FiscalYearStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "fiscal_years")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FiscalYear {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "government_tier_id", nullable = false)
    private GovernmentTier governmentTier;

    @Column(nullable = false)
    private String yearLabel; // e.g., "2024"

    private LocalDate startDate;
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private FiscalYearStatus status = FiscalYearStatus.DRAFT;

    private Long totalBudgetAmount;
    private Long totalRevenueProjection;
    private Long deficitSurplus;

    @OneToMany(mappedBy = "fiscalYear", cascade = CascadeType.ALL)
    private List<BudgetLineItem> budgetItems = new ArrayList<>();

    @OneToMany(mappedBy = "fiscalYear", cascade = CascadeType.ALL)
    private List<FinancialTransaction> transactions = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    private String approvedBy;
    private LocalDateTime approvedAt;

    private String documentUrl;
}

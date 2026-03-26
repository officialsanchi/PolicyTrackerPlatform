package com.chidinma.Public.Budget.Transparency.Platform.entity;

import com.chidinma.Public.Budget.Transparency.Platform.enums.TransactionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "financial_transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fiscal_year_id", nullable = false)
    private FiscalYear fiscalYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ministry_id")
    private Ministry ministry;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType transactionType;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    private LocalDate transactionDate;

    private String description;

    private String vendorName; // For expenditures

    private String referenceNumber; // Payment voucher, TSA reference

    private String budgetLineItemCode; // Links to COA

    private String projectCode; // If linked to capital project

    private String paymentMethod; // TSA, Cash, Transfer

    private String approvingAuthority;

    @CreationTimestamp
    private LocalDateTime recordedAt;

    private String recordedBy;

    private boolean verified = false;

    private String verificationHash;
}

package com.chidinma.Public.Budget.Transparency.Platform.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class Ministry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "government_tier_id", nullable = false)
    private GovernmentTier governmentTier;

    @Column(nullable = false)
    private String ministryCode; // e.g., "FMF", "FMWH"

    @Column(nullable = false)
    private String ministryName;

    private String sector; // Health, Education, Infrastructure, etc.

    private String ministerName;

    private Long totalBudgetAllocation;

    @OneToMany(mappedBy = "ministry", cascade = CascadeType.ALL)
    private List<BudgetLineItem> budgetItems = new ArrayList<>();

    @OneToMany(mappedBy = "ministry", cascade = CascadeType.ALL)
    private List<GovernmentProject> projects = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;
}

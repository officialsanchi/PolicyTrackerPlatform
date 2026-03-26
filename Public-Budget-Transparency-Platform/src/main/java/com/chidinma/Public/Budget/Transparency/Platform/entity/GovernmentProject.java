package com.chidinma.Public.Budget.Transparency.Platform.entity;

import com.chidinma.Public.Budget.Transparency.Platform.enums.ProjectStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

@Entity
@Table(name = "government_projects")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GovernmentProject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ministry_id", nullable = false)
    private Ministry ministry;

    @Column(nullable = false)
    private String projectCode;

    @Column(nullable = false)
    private String projectName;

    @Column(length = 2000)
    private String description;

    private String location; // State, LGA, specific address

    private String contractorName;

    private LocalDate startDate;
    private LocalDate expectedCompletionDate;
    private LocalDate actualCompletionDate;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ProjectStatus status = ProjectStatus.NOT_STARTED;

    @Column(precision = 19, scale = 2)
    private BigDecimal budgetAllocation;

    @Column(precision = 19, scale = 2)
    private BigDecimal revisedBudget;

    @Column(precision = 19, scale = 2)
    private BigDecimal amountReleased;

    @Column(precision = 19, scale = 2)
    private BigDecimal amountSpent;

    @Column(precision = 5, scale = 2)
    private BigDecimal completionPercentage;

    private String procurementMethod; // Open tender, Direct, etc.

    private String approvalAuthority;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL)
    private List<ProjectMilestone> milestones = new ArrayList<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL)
    private List<ProjectDocument> documents = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime lastUpdated;

    private String updatedBy;
}

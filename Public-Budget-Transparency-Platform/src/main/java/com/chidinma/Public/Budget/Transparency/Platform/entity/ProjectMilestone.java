package com.chidinma.Public.Budget.Transparency.Platform.entity;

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
@Table(name = "project_milestones")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectMilestone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private GovernmentProject project;

    @Column(nullable = false)
    private String milestoneName;

    private String description;

    private LocalDate expectedDate;
    private LocalDate actualDate;

    private boolean isCompleted = false;

    private String deliverables;

    private BigDecimal paymentTriggered; // Amount released on completion

    @CreationTimestamp
    private LocalDateTime createdAt;
}

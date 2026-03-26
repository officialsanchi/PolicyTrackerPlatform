package com.chidinma.Policy.Tracker.Platform.entity;

import com.chidinma.Policy.Tracker.Platform.enums.PolicyStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "status_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id", nullable = false)
    private Policy policy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PolicyStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PolicyStatus toStatus;

    @Column(length = 1000)
    private String changeReason;

    private String changedBy; // User ID or system

    @CreationTimestamp
    private LocalDateTime changedAt;

    private Integer daysInPreviousStage;
}

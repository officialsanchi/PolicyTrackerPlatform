package com.chidinma.Policy.Tracker.Platform.entity;

import com.chidinma.Policy.Tracker.Platform.enums.PolicyCategory;
import com.chidinma.Policy.Tracker.Platform.enums.PolicyStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.stereotype.Indexed;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "policies", indexes = {
        @Index(name = "idx_policy_status", columnList = "status"),
        @Index(name = "idx_policy_category", columnList = "category"),
        @Index(name = "idx_policy_number", columnList = "billNumber", unique = true)
})
@Indexed
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Policy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String billNumber; // "SB-2024-001", "HR-1567"

    @FullTextField(analyzer = "english")
    @Column(nullable = false)
    private String title;

    @FullTextField(analyzer = "english")
    @Column(length = 5000)
    private String shortSummary;

    @FullTextField(analyzer = "english")
    @Column(length = 20000)
    private String fullText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PolicyCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PolicyStatus status = PolicyStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sponsor_id")
    private Legislator sponsor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "committee_id")
    private Committee assignedCommittee;

    @OneToMany(mappedBy = "policy", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("changedAt DESC")
    private List<StatusHistory> statusHistory = new ArrayList<>();

    @OneToMany(mappedBy = "policy", cascade = CascadeType.ALL)
    private List<PolicyDocument> documents = new ArrayList<>();

    @OneToMany(mappedBy = "policy", cascade = CascadeType.ALL)
    private List<CitizenComment> comments = new ArrayList<>();

    @OneToMany(mappedBy = "policy", cascade = CascadeType.ALL)
    private List<CitizenVote> votes = new ArrayList<>();

    @OneToMany(mappedBy = "policy", cascade = CascadeType.ALL)
    private List<PolicyTag> tags = new ArrayList<>();

    private LocalDate introducedDate;
    private LocalDate lastActionDate;
    private LocalDate expectedVoteDate;

    private Integer daysInCurrentStage;

    // Sentiment analysis results
    private Double publicSentimentScore; // -1.0 to 1.0
    private Integer totalComments;
    private Integer supportVotes;
    private Integer opposeVotes;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    private String createdBy;

    public void addStatusHistory(PolicyStatus oldStatus, PolicyStatus newStatus, String reason, String actor) {
        StatusHistory history = StatusHistory.builder()
                .policy(this)
                .fromStatus(oldStatus)
                .toStatus(newStatus)
                .changeReason(reason)
                .changedBy(actor)
                .build();
        this.statusHistory.add(history);
        this.status = newStatus;
        this.lastActionDate = LocalDate.now();
        this.daysInCurrentStage = 0;
    }

    public void recalculateSentiment() {
        if (totalComments == null || totalComments == 0) {
            this.publicSentimentScore = 0.0;
            return;
        }

        double supportRatio = (double) supportVotes / (supportVotes + opposeVotes);
        // Normalize to -1 to 1 scale
        this.publicSentimentScore = (supportRatio * 2) - 1;
    }
}

package com.chidinma.Policy.Tracker.Platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "committees")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Committee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "legislative_body_id", nullable = false)
    private LegislativeBody legislativeBody;

    @Column(nullable = false)
    private String committeeName;

    private String jurisdiction; // Policy areas covered

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chair_id")
    private Legislator chair;

    @ManyToMany
    @JoinTable(
            name = "committee_members",
            joinColumns = @JoinColumn(name = "committee_id"),
            inverseJoinColumns = @JoinColumn(name = "legislator_id")
    )
    private List<Legislator> members = new ArrayList<>();

    @OneToMany(mappedBy = "assignedCommittee")
    private List<Policy> referredPolicies = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;
}

package com.chidinma.Policy.Tracker.Platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.security.Policy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "legislators")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Legislator {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "legislative_body_id", nullable = false)
    private LegislativeBody legislativeBody;

    @Column(nullable = false)
    private String fullName;

    private String title; // "Senator", "Representative", "Hon."

    private String partyAffiliation;

    private String constituency; // District or state represented

    private String contactEmail;

    private String biography;

    private String photoUrl;

    @OneToMany(mappedBy = "sponsor", cascade = CascadeType.ALL)
    private List<Policy> sponsoredPolicies = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;
}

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
@Table(name = "legislative_bodies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LegislativeBody {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name; // "House of Representatives", "Senate", "State Assembly"

    private String jurisdiction; // "Federal", "California State", etc.

    private Integer totalSeats;

    private String currentSession; // "2024-2025 Legislative Session"

    @OneToMany(mappedBy = "legislativeBody", cascade = CascadeType.ALL)
    private List<Legislator> legislators = new ArrayList<>();

    @OneToMany(mappedBy = "legislativeBody", cascade = CascadeType.ALL)
    private List<Committee> committees = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;
}

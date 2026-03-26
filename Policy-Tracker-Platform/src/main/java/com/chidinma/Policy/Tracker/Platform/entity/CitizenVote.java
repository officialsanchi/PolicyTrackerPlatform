package com.chidinma.Policy.Tracker.Platform.entity;

import co.elastic.clients.elasticsearch.security.User;
import com.chidinma.Policy.Tracker.Platform.enums.VoteType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "citizen_votes", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"policy_id", "user_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CitizenVote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id", nullable = false)
    private Policy policy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VoteType voteType;

    @Column(length = 1000)
    private String reasoning;

    @CreationTimestamp
    private LocalDateTime votedAt;

    private String constituency;
    private Boolean isVerifiedResident;
}

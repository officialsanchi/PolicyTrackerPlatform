package com.chidinma.Policy.Tracker.Platform.entity;

import co.elastic.clients.elasticsearch.security.User;
import com.chidinma.Policy.Tracker.Platform.enums.CommentType;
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
@Table(name = "citizen_comments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CitizenComment {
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
    private CommentType commentType;

    @Column(nullable = false, length = 5000)
    private String content;

    private Double sentimentScore; // AI-analyzed sentiment

    private String sentimentLabel; // "POSITIVE", "NEGATIVE", "NEUTRAL"

    private Integer helpfulCount; // Other users marking as helpful

    private Boolean isExpertVerified; // For expert analysis comments

    private String expertCredentials; // If applicable

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_comment_id")
    private CitizenComment parentComment; // For threaded discussions

    @OneToMany(mappedBy = "parentComment", cascade = CascadeType.ALL)
    private List<CitizenComment> replies = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    private Boolean isPublic = true;
    private Boolean isHighlighted = false;
}

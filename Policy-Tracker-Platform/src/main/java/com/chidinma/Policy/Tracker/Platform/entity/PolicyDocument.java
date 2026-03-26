package com.chidinma.Policy.Tracker.Platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "policy_documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyDocument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id", nullable = false)
    private Policy policy;

    @Column(nullable = false)
    private String documentType; // "BILL_TEXT", "COMMITTEE_REPORT", "FISCAL_NOTE", "AMENDMENT"

    private String version; // "v1.0", "v2.0"

    private String fileName;

    private String fileUrl;

    private String contentType;

    @Column(length = 50000)
    private String extractedText; // For full-text search

    @CreationTimestamp
    private LocalDateTime uploadedAt;

    private String uploadedBy;
}

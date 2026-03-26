package com.chidinma.Public.Budget.Transparency.Platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "project_documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private GovernmentProject project;

    private String documentType; // Contract, Bill of Quantities, Progress Photo

    private String fileName;

    private String fileUrl;

    private String uploadedBy;

    @CreationTimestamp
    private LocalDateTime uploadedAt;
}

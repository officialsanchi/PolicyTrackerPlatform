package com.chidinma.Public.Budget.Transparency.Platform.entity;

import com.chidinma.Public.Budget.Transparency.Platform.enums.BudgetTier;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;

@Entity
@Table(name = "government_tiers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GovernmentTier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BudgetTier tier;

    @Column(nullable = false)
    private String name; // e.g., "Federal Government of Nigeria"

    private String code; // e.g., "FGN", "LAGOS-STATE"

    private String description;

    @OneToMany(mappedBy = "governmentTier", cascade = CascadeType.ALL)
    private List<Ministry> ministries = new ArrayList<>();

    @OneToMany(mappedBy = "governmentTier", cascade = CascadeType.ALL)
    private List<FiscalYear> fiscalYears = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}

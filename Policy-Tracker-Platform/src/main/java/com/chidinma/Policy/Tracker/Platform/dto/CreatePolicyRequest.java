package com.chidinma.Policy.Tracker.Platform.dto;

import com.chidinma.Policy.Tracker.Platform.enums.PolicyCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class CreatePolicyRequest {
    @NotBlank
    private String title;

    @NotBlank
    @Size(max = 5000)
    private String shortSummary;

    @Size(max = 20000)
    private String fullText;

    @NotNull
    private PolicyCategory category;

    private Long sponsorId;

    private Long legislativeBodyId;

    private List<String> tags;
}

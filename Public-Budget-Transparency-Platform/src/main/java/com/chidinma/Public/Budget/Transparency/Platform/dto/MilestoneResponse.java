package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
@Data
@Builder
public class MilestoneResponse {
    private String milestoneName;
    private LocalDate expectedDate;
    private LocalDate actualDate;
    private boolean completed;
    private String status;
}

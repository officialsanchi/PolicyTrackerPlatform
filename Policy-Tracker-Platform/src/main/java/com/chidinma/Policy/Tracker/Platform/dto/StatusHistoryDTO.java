package com.chidinma.Policy.Tracker.Platform.dto;

import com.chidinma.Policy.Tracker.Platform.enums.PolicyStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class StatusHistoryDTO {
    private PolicyStatus fromStatus;
    private PolicyStatus toStatus;
    private String reason;
    private LocalDateTime date;
    private Integer daysInStage;
}

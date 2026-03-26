package com.chidinma.Policy.Tracker.Platform.entity;

import com.chidinma.Policy.Tracker.Platform.enums.PolicyStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StatusChangeEvent {
    private Long policyId;
    private PolicyStatus fromStatus;
    private PolicyStatus toStatus;
    private String message;
}

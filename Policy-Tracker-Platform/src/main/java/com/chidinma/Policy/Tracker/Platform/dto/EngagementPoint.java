package com.chidinma.Policy.Tracker.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class EngagementPoint {
    private LocalDateTime date;
    private String event;
    private double engagementScore;
}

package com.chidinma.Policy.Tracker.Platform.dto;

import com.chidinma.Policy.Tracker.Platform.enums.PolicyStatus;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class PolicyAnalytics {
    private int totalComments;
    private int totalVotes;
    private double supportPercentage;
    private Map<String, Long> sentimentBreakdown;
    private Map<String, ?> geographicDistribution;
    private List<EngagementPoint> engagementTimeline;
    private Map<PolicyStatus, Double> averageTimeInStage;
}

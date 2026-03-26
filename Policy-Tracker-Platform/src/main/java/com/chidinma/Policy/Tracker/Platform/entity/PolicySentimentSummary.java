package com.chidinma.Policy.Tracker.Platform.entity;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PolicySentimentSummary {
    private int totalComments;
    private int positiveCount;
    private int negativeCount;
    private int neutralCount;
    private double positivePercentage;
    private double averageSentimentScore;
    private String dominantSentiment;
}

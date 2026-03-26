package com.chidinma.Policy.Tracker.Platform.entity;

public class SentimentResult {
    private final double score;
    private final String label;
    private final double confidence;

    public SentimentResult(double score, String label, double confidence) {
        this.score = score;
        this.label = label;
        this.confidence = confidence;
    }

    public double getScore() { return score; }
    public String getLabel() { return label; }
    public double getConfidence() { return confidence; }
}

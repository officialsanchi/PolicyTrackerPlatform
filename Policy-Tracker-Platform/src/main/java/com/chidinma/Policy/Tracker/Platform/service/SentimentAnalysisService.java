package com.chidinma.Policy.Tracker.Platform.service;

import com.chidinma.Policy.Tracker.Platform.entity.SentimentResult;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.lang.annotation.Annotation;
import java.util.List;
import java.util.Properties;

@Service
public class SentimentAnalysisService {

    private StanfordCoreNLP pipeline;

    @PostConstruct
    public void init() {
        Properties props = new Properties();
        props.setProperty("annotators", "tokenize, ssplit, parse, sentiment");
        props.setProperty("parse.model", "edu/stanford/nlp/models/lexparser/englishPCFG.ser.gz");
        props.setProperty("sentiment.model", "edu/stanford/nlp/models/sentiment/sentiment.ser.gz");
        this.pipeline = new StanfordCoreNLP(props);
    }

    public SentimentResult analyzeSentiment(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new SentimentResult(0.0, "NEUTRAL", 0.0);
        }

        Annotation annotation = new Annotation(text);
        pipeline.annotate(annotation);

        List<CoreMap> sentences = annotation.get(CoreAnnotations.SentencesAnnotation.class);

        int totalSentiment = 0;
        int sentenceCount = 0;
        double totalConfidence = 0;

        for (CoreMap sentence : sentences) {
            String sentiment = sentence.get(SentimentCoreAnnotations.SentimentClass.class);
            int sentimentScore = convertSentimentToScore(sentiment);
            totalSentiment += sentimentScore;
            sentenceCount++;

            // Calculate confidence based on sentiment distribution
            Double confidence = sentence.get(SentimentCoreAnnotations.SentimentAnnotatedTree.class)
                    .score();
            totalConfidence += confidence != null ? confidence : 0.5;
        }

        double avgSentiment = sentenceCount > 0 ? (double) totalSentiment / sentenceCount : 0;
        double normalizedScore = (avgSentiment / 4.0) * 2 - 1; // Convert to -1 to 1 scale

        String label;
        if (normalizedScore > 0.25) label = "POSITIVE";
        else if (normalizedScore < -0.25) label = "NEGATIVE";
        else label = "NEUTRAL";

        double confidence = sentenceCount > 0 ? totalConfidence / sentenceCount : 0;

        return new SentimentResult(normalizedScore, label, confidence);
    }

    private int convertSentimentToScore(String sentiment) {
        return switch (sentiment.toUpperCase()) {
            case "VERY_NEGATIVE" -> 0;
            case "NEGATIVE" -> 1;
            case "NEUTRAL" -> 2;
            case "POSITIVE" -> 3;
            case "VERY_POSITIVE" -> 4;
            default -> 2;
        };
    }

    public PolicySentimentSummary analyzePolicySentiment(List<String> comments) {
        int positive = 0, negative = 0, neutral = 0;
        double totalScore = 0;

        for (String comment : comments) {
            SentimentResult result = analyzeSentiment(comment);
            totalScore += result.getScore();

            switch (result.getLabel()) {
                case "POSITIVE" -> positive++;
                case "NEGATIVE" -> negative++;
                default -> neutral++;
            }
        }

        int total = comments.size();
        double avgScore = total > 0 ? totalScore / total : 0;

        return PolicySentimentSummary.builder()
                .totalComments(total)
                .positiveCount(positive)
                .negativeCount(negative)
                .neutralCount(neutral)
                .positivePercentage(total > 0 ? (positive * 100.0) / total : 0)
                .averageSentimentScore(avgScore)
                .dominantSentiment(avgScore > 0.1 ? "POSITIVE" : avgScore < -0.1 ? "NEGATIVE" : "NEUTRAL")
                .build();
    }


}

package com.chidinma.Policy.Tracker.Platform.dto;

import com.chidinma.Policy.Tracker.Platform.enums.CommentType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CommentResponse {
    private Long id;
    private String authorName;
    private String authorRole;
    private String content;
    private String sentiment;
    private Double sentimentScore;
    private CommentType commentType;
    private Integer helpfulCount;
    private Boolean isExpertVerified;
    private LocalDateTime createdAt;
    private int replies;
}

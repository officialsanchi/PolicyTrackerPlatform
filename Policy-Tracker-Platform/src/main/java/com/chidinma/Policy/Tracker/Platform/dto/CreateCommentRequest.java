package com.chidinma.Policy.Tracker.Platform.dto;

import com.chidinma.Policy.Tracker.Platform.enums.CommentType;
import lombok.Data;

@Data
public class CreateCommentRequest {
    private CommentType commentType;
    private String content;
    private Long parentCommentId;
}

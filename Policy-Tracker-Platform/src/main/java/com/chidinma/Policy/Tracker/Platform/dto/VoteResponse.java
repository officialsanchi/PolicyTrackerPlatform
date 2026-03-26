package com.chidinma.Policy.Tracker.Platform.dto;

import com.chidinma.Policy.Tracker.Platform.enums.VoteType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VoteResponse {
    private Long id;
    private VoteType voteType;
    private String reasoning;
    private String constituency;
    private Boolean isVerifiedResident;
    private LocalDateTime votedAt;
}

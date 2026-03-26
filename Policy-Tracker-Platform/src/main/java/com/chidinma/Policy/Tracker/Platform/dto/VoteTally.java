package com.chidinma.Policy.Tracker.Platform.dto;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class VoteTally {
    private int totalVotes;
    private int supportVotes;
    private int opposeVotes;
    private int abstainVotes;
    private double supportPercentage;
    private String leadingPosition;
}

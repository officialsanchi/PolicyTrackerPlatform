package com.chidinma.Policy.Tracker.Platform.dto;

import com.chidinma.Policy.Tracker.Platform.enums.VoteType;
import lombok.Data;

@Data
public class CastVoteRequest {
    private VoteType voteType;
    private String reasoning;

}

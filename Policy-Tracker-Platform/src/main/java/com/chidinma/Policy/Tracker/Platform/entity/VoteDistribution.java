package com.chidinma.Policy.Tracker.Platform.entity;

import lombok.Data;
import org.springframework.stereotype.Repository;

@Data
@Repository
public class VoteDistribution {
    private long support;
    private long oppose;
    private long total;
}

package com.openradar.api.radar.interest;

import java.math.BigDecimal;
import java.time.Instant;

public record InterestResponse(String type, String name, BigDecimal score, int behaviorCount,
                               BigDecimal percentage, Instant analyzedAt) {
    static InterestResponse from(UserInterestProfile value) {
        return new InterestResponse(value.getInterestType(), value.getInterestName(), value.getScore(),
                value.getBehaviorCount(), value.getPercentage(), value.getAnalyzedAt());
    }
}

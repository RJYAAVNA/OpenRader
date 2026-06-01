package com.openradar.api.opportunity;

import com.openradar.api.content.ContentCategory;

import java.time.Instant;

public record OpportunityResponse(
        Long id,
        String title,
        String reason,
        ContentCategory category,
        String categoryLabel,
        int confidence,
        int sourceCount,
        Instant createdAt
) {
    static OpportunityResponse from(Opportunity opportunity) {
        return new OpportunityResponse(
                opportunity.getId(),
                opportunity.getTitle(),
                opportunity.getReason(),
                opportunity.getCategory(),
                opportunity.getCategory().getLabel(),
                opportunity.getConfidence(),
                opportunity.getSourceCount(),
                opportunity.getCreatedAt()
        );
    }
}

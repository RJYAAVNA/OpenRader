package com.openradar.api.opportunity;

import com.openradar.api.content.ContentCategory;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

public record OpportunityResponse(
        Long id,
        String title,
        String reason,
        ContentCategory category,
        String categoryLabel,
        int confidence,
        int sourceCount,
        List<OpportunitySourceResponse> sources,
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
                opportunity.getSources().stream()
                        .map(source -> new OpportunitySourceResponse(source.getId(), source.getName()))
                        .sorted(Comparator.comparing(OpportunitySourceResponse::name))
                        .toList(),
                opportunity.getCreatedAt()
        );
    }
}

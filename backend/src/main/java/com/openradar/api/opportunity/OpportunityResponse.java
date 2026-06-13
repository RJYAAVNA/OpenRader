package com.openradar.api.opportunity;

import java.time.Instant;
import java.util.List;

public record OpportunityResponse(
        Long id,
        String title,
        String reason,
        String category,
        String categoryLabel,
        int confidence,
        int sourceCount,
        List<OpportunitySourceResponse> sources,
        Instant createdAt
) {
    static OpportunityResponse from(OpportunitySignal signal) {
        return new OpportunityResponse(
                signal.getId(),
                signal.getTitle(),
                signal.getDescription() + "\n建议：" + signal.getSuggestion(),
                signal.getDomain(),
                signal.getDomain(),
                signal.getScore().intValue(),
                signal.getSources().size(),
                signal.getSources().stream()
                        .map(source -> new OpportunitySourceResponse(source.getId(), source.getName()))
                        .toList(),
                signal.getGeneratedAt()
        );
    }
}

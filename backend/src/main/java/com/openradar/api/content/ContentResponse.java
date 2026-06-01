package com.openradar.api.content;

import com.openradar.api.opportunity.OpportunityType;

import java.time.Instant;

public record ContentResponse(
        Long id,
        Long sourceId,
        String sourceName,
        String title,
        String url,
        String author,
        Instant publishTime,
        String content,
        String summary,
        String keywords,
        ContentCategory category,
        String categoryLabel,
        OpportunityType opportunityType,
        String opportunityReason,
        Instant createdAt
) {
    static ContentResponse from(ContentItem item) {
        return new ContentResponse(
                item.getId(),
                item.getSource().getId(),
                item.getSource().getName(),
                item.getTitle(),
                item.getUrl(),
                item.getAuthor(),
                item.getPublishTime(),
                item.getContent(),
                item.getSummary(),
                item.getKeywords(),
                item.getCategory(),
                item.getCategory().getLabel(),
                item.getOpportunityType(),
                item.getOpportunityReason(),
                item.getCreatedAt()
        );
    }
}

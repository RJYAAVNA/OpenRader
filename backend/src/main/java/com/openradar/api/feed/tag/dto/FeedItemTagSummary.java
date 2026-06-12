package com.openradar.api.feed.tag.dto;

import com.openradar.api.feed.tag.FeedItemTag;

import java.util.List;

public record FeedItemTagSummary(
        List<String> topicTags,
        List<String> domainTags,
        List<String> intentTags,
        List<String> entities,
        Integer importanceScore,
        Integer qualityScore,
        int tagStatus
) {
    public static FeedItemTagSummary from(FeedItemTag tag) {
        return new FeedItemTagSummary(tag.getTopicTags(), tag.getDomainTags(), tag.getIntentTags(), tag.getEntities(),
                tag.getImportanceScore(), tag.getQualityScore(), tag.getTagStatus());
    }
}

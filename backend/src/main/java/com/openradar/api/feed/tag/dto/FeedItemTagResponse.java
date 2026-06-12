package com.openradar.api.feed.tag.dto;

import com.openradar.api.feed.tag.FeedItemTag;

import java.util.List;

public record FeedItemTagResponse(
        Long itemId,
        List<String> topicTags,
        List<String> domainTags,
        List<String> intentTags,
        List<String> entities,
        Integer importanceScore,
        Integer qualityScore,
        String tagReason,
        int tagStatus,
        String errorMessage
) {
    public static FeedItemTagResponse from(FeedItemTag tag) {
        return new FeedItemTagResponse(tag.getItem().getId(), tag.getTopicTags(), tag.getDomainTags(),
                tag.getIntentTags(), tag.getEntities(), tag.getImportanceScore(), tag.getQualityScore(),
                tag.getTagReason(), tag.getTagStatus(), tag.getErrorMsg());
    }
}

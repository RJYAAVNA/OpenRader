package com.openradar.api.feed.tag.dto;

import java.util.List;

public record AiTagResult(
        List<String> topicTags,
        List<String> domainTags,
        List<String> intentTags,
        List<String> entities,
        Integer importanceScore,
        Integer qualityScore,
        String tagReason,
        String rawResponse
) {
}

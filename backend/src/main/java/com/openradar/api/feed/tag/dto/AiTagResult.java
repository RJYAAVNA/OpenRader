package com.openradar.api.feed.tag.dto;

import java.util.List;
import java.math.BigDecimal;

public record AiTagResult(
        List<String> topicTags,
        List<String> domainTags,
        List<String> intentTags,
        List<String> entities,
        Integer importanceScore,
        Integer qualityScore,
        String category,
        BigDecimal categoryConfidence,
        String tagReason,
        String rawResponse
) {
}

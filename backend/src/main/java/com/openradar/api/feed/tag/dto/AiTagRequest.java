package com.openradar.api.feed.tag.dto;

import java.time.Instant;

public record AiTagRequest(
        String title,
        String summary,
        String content,
        String sourceName,
        String sourceUrl,
        Instant publishedAt
) {
}

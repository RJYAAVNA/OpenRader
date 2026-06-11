package com.openradar.api.feed.dto;

import com.openradar.api.feed.FeedSource;

import java.time.Instant;

public record FeedSourceResponse(
        Long id,
        Long userId,
        String name,
        String url,
        String siteUrl,
        String description,
        String category,
        int status,
        Integer fetchIntervalMinutes,
        Instant lastFetchAt,
        Instant lastSuccessAt,
        String lastErrorMsg,
        Instant createdAt,
        Instant updatedAt
) {
    public static FeedSourceResponse from(FeedSource source) {
        return new FeedSourceResponse(source.getId(), source.getUserId(), source.getName(), source.getUrl(),
                source.getSiteUrl(), source.getDescription(), source.getCategory(), source.getStatus(),
                source.getFetchIntervalMinutes(), source.getLastFetchAt(), source.getLastSuccessAt(),
                source.getLastErrorMsg(), source.getCreatedAt(), source.getUpdatedAt());
    }
}

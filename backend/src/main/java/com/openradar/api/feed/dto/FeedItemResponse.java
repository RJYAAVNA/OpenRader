package com.openradar.api.feed.dto;

import com.openradar.api.feed.FeedItem;

import java.time.Instant;

public record FeedItemResponse(
        Long id,
        Long sourceId,
        String sourceName,
        String guid,
        String title,
        String link,
        String author,
        String summary,
        String content,
        Instant publishedAt,
        Instant fetchedAt,
        int readStatus,
        int favoriteStatus,
        Instant createdAt,
        Instant updatedAt
) {
    public static FeedItemResponse from(FeedItem item) {
        return new FeedItemResponse(item.getId(), item.getSource().getId(), item.getSource().getName(), item.getGuid(),
                item.getTitle(), item.getLink(), item.getAuthor(), item.getSummary(), item.getContent(),
                item.getPublishedAt(), item.getFetchedAt(), item.getReadStatus(), item.getFavoriteStatus(),
                item.getCreatedAt(), item.getUpdatedAt());
    }
}

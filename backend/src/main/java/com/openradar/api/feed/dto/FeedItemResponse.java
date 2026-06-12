package com.openradar.api.feed.dto;

import com.openradar.api.feed.FeedItem;
import com.openradar.api.feed.tag.dto.FeedItemTagSummary;
import com.openradar.api.feed.summary.dto.FeedItemAiSummary;

import java.time.Instant;
import java.math.BigDecimal;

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
        String category,
        BigDecimal categoryConfidence,
        int readStatus,
        int favoriteStatus,
        Instant createdAt,
        Instant updatedAt,
        FeedItemTagSummary tags,
        FeedItemAiSummary aiSummary
) {
    public static FeedItemResponse from(FeedItem item, FeedItemTagSummary tags, FeedItemAiSummary aiSummary) {
        return new FeedItemResponse(item.getId(), item.getSource().getId(), item.getSource().getName(), item.getGuid(),
                item.getTitle(), item.getLink(), item.getAuthor(), item.getSummary(), item.getContent(),
                item.getPublishedAt(), item.getFetchedAt(), item.getCategory(), item.getCategoryConfidence(),
                item.getReadStatus(), item.getFavoriteStatus(),
                item.getCreatedAt(), item.getUpdatedAt(), tags, aiSummary);
    }
}

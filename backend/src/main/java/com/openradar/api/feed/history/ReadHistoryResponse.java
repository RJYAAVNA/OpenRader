package com.openradar.api.feed.history;

import java.time.Instant;

public record ReadHistoryResponse(
        Long behaviorId,
        Long itemId,
        String title,
        String link,
        String sourceName,
        Instant readAt
) {
    public static ReadHistoryResponse from(FeedItemBehavior behavior) {
        return new ReadHistoryResponse(behavior.getId(), behavior.getItem().getId(), behavior.getItem().getTitle(),
                behavior.getItem().getLink(), behavior.getItem().getSource().getName(), behavior.getCreatedAt());
    }
}

package com.openradar.api.feed.summary.dto;

import com.openradar.api.feed.summary.FeedItemAiResult;

import java.time.Instant;

public record FeedItemAiSummaryResponse(
        Long itemId,
        String summary,
        int status,
        String errorMessage,
        Instant processedAt
) {
    public static FeedItemAiSummaryResponse from(FeedItemAiResult result) {
        return new FeedItemAiSummaryResponse(result.getItem().getId(), result.getSummary(), result.getStatus(),
                result.getErrorMsg(), result.getProcessedAt());
    }
}

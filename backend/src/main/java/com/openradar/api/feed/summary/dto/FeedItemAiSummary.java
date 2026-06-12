package com.openradar.api.feed.summary.dto;

import com.openradar.api.feed.summary.FeedItemAiResult;

public record FeedItemAiSummary(String summary, int status) {
    public static FeedItemAiSummary from(FeedItemAiResult result) {
        return new FeedItemAiSummary(result.getSummary(), result.getStatus());
    }
}

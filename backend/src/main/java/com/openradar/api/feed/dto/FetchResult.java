package com.openradar.api.feed.dto;

public record FetchResult(
        Long sourceId,
        int fetchedCount,
        int insertedCount,
        int skippedCount,
        String errorMessage,
        boolean success
) {
    public static FetchResult success(Long sourceId, int fetchedCount, int insertedCount, int skippedCount) {
        return new FetchResult(sourceId, fetchedCount, insertedCount, skippedCount, null, true);
    }

    public static FetchResult failure(Long sourceId, String errorMessage) {
        return new FetchResult(sourceId, 0, 0, 0, errorMessage, false);
    }
}

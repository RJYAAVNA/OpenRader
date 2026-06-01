package com.openradar.api.content;

public record RssFetchResult(
        int sourceCount,
        int fetchedCount,
        int insertedCount,
        int duplicateCount,
        int failedCount
) {
    public RssFetchResult plus(RssFetchResult other) {
        return new RssFetchResult(
                sourceCount + other.sourceCount,
                fetchedCount + other.fetchedCount,
                insertedCount + other.insertedCount,
                duplicateCount + other.duplicateCount,
                failedCount + other.failedCount
        );
    }

    public static RssFetchResult empty() {
        return new RssFetchResult(0, 0, 0, 0, 0);
    }
}

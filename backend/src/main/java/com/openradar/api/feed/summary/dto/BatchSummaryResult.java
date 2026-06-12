package com.openradar.api.feed.summary.dto;

public record BatchSummaryResult(int totalCount, int successCount, int failedCount, int skippedCount) {
}

package com.openradar.api.feed.tag.dto;

public record BatchTagResult(int totalCount, int successCount, int failedCount, int skippedCount) {
}

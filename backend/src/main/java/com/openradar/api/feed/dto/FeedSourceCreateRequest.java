package com.openradar.api.feed.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Size;

public record FeedSourceCreateRequest(
        @Size(max = 128) String name,
        String url,
        @Size(max = 64) String category,
        @JsonAlias("fetch_interval_minutes")
        Integer fetchIntervalMinutes
) {
}

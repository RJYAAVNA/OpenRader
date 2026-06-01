package com.openradar.api.source;

import java.time.Instant;

public record SourceResponse(
        Long id,
        String name,
        String url,
        String category,
        boolean enabled,
        Instant createdAt,
        Instant updatedAt
) {
    static SourceResponse from(Source source) {
        return new SourceResponse(
                source.getId(),
                source.getName(),
                source.getUrl(),
                source.getCategory(),
                source.isEnabled(),
                source.getCreatedAt(),
                source.getUpdatedAt()
        );
    }
}

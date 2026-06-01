package com.openradar.api.content;

public record RecommendationResponse(
        String lane,
        String laneLabel,
        ContentResponse content
) {
}

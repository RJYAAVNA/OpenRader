package com.openradar.api.feed.tag;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@ConfigurationProperties(prefix = "openradar.ai")
public record OpenRadarAiProperties(
        boolean enabled,
        String provider,
        String apiKey,
        String baseUrl,
        String model,
        Map<String, ProviderConfig> providers,
        int timeoutSeconds,
        int maxInputChars,
        int batchSize,
        String promptVersion,
        String schedulerCron
) {
    public record ProviderConfig(String apiKey, String baseUrl, String model) {
    }
}

package com.openradar.api.feed.tag;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class FeedItemTagConfigurationTest {
    @Test
    void reportsDisabledAndMissingApiKeyClearly() {
        FeedItemTagService disabled = service(properties(false, ""));
        assertThatThrownBy(() -> disabled.batchTagUntaggedItems(null))
                .isInstanceOf(AiConfigurationException.class).hasMessage("AI tagging is disabled");

        FeedItemTagService missingKey = service(properties(true, ""));
        assertThatThrownBy(() -> missingKey.batchTagUntaggedItems(null))
                .isInstanceOf(AiConfigurationException.class).hasMessage("AI API key is not configured");
    }

    private FeedItemTagService service(OpenRadarAiProperties properties) {
        AiProviderConfigResolver configResolver = new AiProviderConfigResolver(properties);
        return new FeedItemTagService(mock(com.openradar.api.feed.FeedItemRepository.class),
                mock(FeedItemTagRepository.class), mock(FeedItemTagPersistenceService.class),
                mock(AiTagClient.class), properties, configResolver);
    }

    private OpenRadarAiProperties properties(boolean enabled, String apiKey) {
        return new OpenRadarAiProperties(enabled, "deepseek", "", "", "",
                Map.of("deepseek", new OpenRadarAiProperties.ProviderConfig(
                        apiKey, "https://api.deepseek.com", "deepseek-chat")),
                30, 8000, 10, "v1", "0 0/10 * * * ?");
    }
}

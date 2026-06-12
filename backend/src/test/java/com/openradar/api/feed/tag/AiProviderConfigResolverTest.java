package com.openradar.api.feed.tag;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AiProviderConfigResolverTest {
    @Test
    void resolvesSelectedProviderPreset() {
        AiProviderConfig config = new AiProviderConfigResolver(properties("deepseek", "", "", "")).resolve();

        assertThat(config.provider()).isEqualTo("deepseek");
        assertThat(config.apiKey()).isEqualTo("deepseek-key");
        assertThat(config.baseUrl()).isEqualTo("https://api.deepseek.com");
        assertThat(config.model()).isEqualTo("deepseek-chat");
    }

    @Test
    void commonValuesOverrideSelectedProviderPreset() {
        AiProviderConfig config = new AiProviderConfigResolver(
                properties("openai", "temporary-key", "https://gateway.example.com/v1/", "proxy-model")).resolve();

        assertThat(config.provider()).isEqualTo("openai");
        assertThat(config.apiKey()).isEqualTo("temporary-key");
        assertThat(config.baseUrl()).isEqualTo("https://gateway.example.com/v1");
        assertThat(config.model()).isEqualTo("proxy-model");
    }

    @Test
    void reportsInvalidProviderAndIncompleteCustomConfig() {
        assertThatThrownBy(() -> new AiProviderConfigResolver(properties("unknown", "", "", "")).resolve())
                .isInstanceOf(AiConfigurationException.class)
                .hasMessage("Unsupported AI provider: unknown");

        assertThatThrownBy(() -> new AiProviderConfigResolver(properties("custom", "key", "", "")).resolve())
                .isInstanceOf(AiConfigurationException.class)
                .hasMessage("AI base URL is not configured for provider: custom");
    }

    private OpenRadarAiProperties properties(String provider, String apiKey, String baseUrl, String model) {
        return new OpenRadarAiProperties(true, provider, apiKey, baseUrl, model,
                Map.of(
                        "deepseek", new OpenRadarAiProperties.ProviderConfig(
                                "deepseek-key", "https://api.deepseek.com", "deepseek-chat"),
                        "openai", new OpenRadarAiProperties.ProviderConfig(
                                "openai-key", "https://api.openai.com/v1", "gpt-4o-mini"),
                        "custom", new OpenRadarAiProperties.ProviderConfig("", "", "")
                ),
                30, 8000, 10, "v1", "0 0/10 * * * ?");
    }
}

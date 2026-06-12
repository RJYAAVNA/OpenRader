package com.openradar.api.feed.tag;

import org.springframework.stereotype.Component;

@Component
public class AiProviderConfigResolver {
    private final OpenRadarAiProperties properties;

    public AiProviderConfigResolver(OpenRadarAiProperties properties) {
        this.properties = properties;
    }

    public AiProviderConfig resolve() {
        String provider = text(properties.provider()) ? properties.provider().trim().toLowerCase() : "deepseek";
        OpenRadarAiProperties.ProviderConfig preset = properties.providers() == null ? null : properties.providers().get(provider);
        if (preset == null && !"custom".equals(provider)) {
            throw new AiConfigurationException("Unsupported AI provider: " + provider);
        }
        String apiKey = first(properties.apiKey(), preset == null ? null : preset.apiKey());
        String baseUrl = first(properties.baseUrl(), preset == null ? null : preset.baseUrl());
        String model = first(properties.model(), preset == null ? null : preset.model());
        if (!text(baseUrl)) throw new AiConfigurationException("AI base URL is not configured for provider: " + provider);
        if (!text(model)) throw new AiConfigurationException("AI model is not configured for provider: " + provider);
        return new AiProviderConfig(provider, apiKey, stripTrailingSlash(baseUrl), model);
    }

    public boolean hasApiKey() {
        try {
            return text(resolve().apiKey());
        } catch (AiConfigurationException exception) {
            return false;
        }
    }

    private String first(String override, String preset) {
        return text(override) ? override.trim() : preset;
    }

    private String stripTrailingSlash(String value) {
        String result = value.trim();
        while (result.endsWith("/")) result = result.substring(0, result.length() - 1);
        return result;
    }

    private boolean text(String value) {
        return value != null && !value.isBlank();
    }
}

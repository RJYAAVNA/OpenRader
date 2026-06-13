package com.openradar.api.opportunity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openradar.api.feed.tag.AiConfigurationException;
import com.openradar.api.feed.tag.AiProviderConfig;
import com.openradar.api.feed.tag.AiProviderConfigResolver;
import com.openradar.api.feed.tag.OpenRadarAiProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class OpenAiCompatibleOpportunityEnhancer implements OpportunityAiEnhancer {
    private final OpenRadarAiProperties properties;
    private final AiProviderConfigResolver resolver;
    private final ObjectMapper mapper;
    private final RestClient client = RestClient.create();

    public OpenAiCompatibleOpportunityEnhancer(
            OpenRadarAiProperties properties,
            AiProviderConfigResolver resolver,
            ObjectMapper mapper
    ) {
        this.properties = properties;
        this.resolver = resolver;
        this.mapper = mapper;
    }

    @Override
    public Enhancement enhance(String domain, String evidence, String suggestion) {
        if (!properties.enabled() || !resolver.hasApiKey()) {
            throw new AiConfigurationException("AI opportunity enhancement is not configured");
        }

        try {
            AiProviderConfig config = resolver.resolve();
            String prompt = "仅返回 JSON，字段为 title、description、suggestion。"
                    + "基于趋势生成简洁中文机会提示。方向：" + domain
                    + "；证据：" + evidence + "；基础建议：" + suggestion;
            String raw = client.post()
                    .uri(config.baseUrl() + "/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + config.apiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "model", config.model(),
                            "temperature", 0.2,
                            "response_format", Map.of("type", "json_object"),
                            "messages", List.of(Map.of("role", "user", "content", prompt))
                    ))
                    .retrieve()
                    .body(String.class);
            JsonNode response = mapper.readTree(raw);
            JsonNode json = mapper.readTree(response.path("choices").path(0).path("message").path("content").asText());
            return new Enhancement(
                    json.path("title").asText(),
                    json.path("description").asText(),
                    json.path("suggestion").asText()
            );
        } catch (Exception exception) {
            throw new RuntimeException("AI opportunity enhancement failed", exception);
        }
    }
}

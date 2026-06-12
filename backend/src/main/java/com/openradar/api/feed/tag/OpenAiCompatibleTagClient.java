package com.openradar.api.feed.tag;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openradar.api.feed.tag.dto.AiTagRequest;
import com.openradar.api.feed.tag.dto.AiTagResult;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.util.Set;

@Component
public class OpenAiCompatibleTagClient implements AiTagClient {
    private static final Set<String> CATEGORIES = Set.of("AI", "商业", "技术", "金融", "创业");
    private final OpenRadarAiProperties properties;
    private final AiProviderConfigResolver configResolver;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public OpenAiCompatibleTagClient(OpenRadarAiProperties properties, AiProviderConfigResolver configResolver, ObjectMapper objectMapper) {
        this.properties = properties;
        this.configResolver = configResolver;
        this.objectMapper = objectMapper;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.timeoutSeconds() * 1000);
        requestFactory.setReadTimeout(properties.timeoutSeconds() * 1000);
        this.restClient = RestClient.builder().requestFactory(requestFactory).build();
    }

    @Override
    public AiTagResult generateTags(AiTagRequest request) {
        ensureConfigured();
        try {
            AiProviderConfig config = configResolver.resolve();
            Map<String, Object> body = Map.of(
                    "model", config.model(),
                    "temperature", 0.1,
                    "max_tokens", 1200,
                    "response_format", Map.of("type", "json_object"),
                    "messages", List.of(Map.of("role", "user", "content", PromptTemplateV1.render(request))));
            String response = restClient.post()
                    .uri(config.baseUrl() + "/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + config.apiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);
            JsonNode root = objectMapper.readTree(response);
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            if (!content.isTextual()) {
                throw new AiTagClientException("AI response does not contain message content");
            }
            return parseResult(content.asText());
        } catch (AiTagClientException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new AiTagClientException("AI tagging request failed: " + conciseMessage(exception), exception);
        }
    }

    AiTagResult parseResult(String rawResponse) {
        try {
            JsonNode json = objectMapper.readTree(extractJson(rawResponse));
            List<String> topicTags = tags(json, "topicTags", 3, 5);
            List<String> domainTags = tags(json, "domainTags", 1, 3);
            List<String> intentTags = tags(json, "intentTags", 1, 4);
            List<String> entities = tags(json, "entities", 0, 8);
            int importance = score(json, "importanceScore");
            int quality = score(json, "qualityScore");
            String category = category(json);
            BigDecimal categoryConfidence = confidence(json, "categoryConfidence");
            String reason = text(json, "tagReason");
            if (reason.length() > 80) reason = reason.substring(0, 80);
            return new AiTagResult(topicTags, domainTags, intentTags, entities, importance, quality, category,
                    categoryConfidence, reason, rawResponse);
        } catch (AiTagClientException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new AiTagClientException("AI returned invalid JSON: " + conciseMessage(exception), exception);
        }
    }

    private List<String> tags(JsonNode root, String field, int min, int max) {
        JsonNode node = root.path(field);
        if (!node.isArray()) throw new AiTagClientException(field + " must be a JSON array");
        LinkedHashSet<String> values = new LinkedHashSet<>();
        node.forEach(item -> {
            if (item.isTextual() && !item.asText().isBlank()) values.add(item.asText().trim());
        });
        if (values.size() < min || values.size() > max) {
            throw new AiTagClientException(field + " must contain " + min + "-" + max + " tags");
        }
        return new ArrayList<>(values);
    }

    private int score(JsonNode root, String field) {
        int value = root.path(field).asInt(0);
        if (value < 1 || value > 5) throw new AiTagClientException(field + " must be between 1 and 5");
        return value;
    }

    private String category(JsonNode root) {
        String value = text(root, "category");
        if (!CATEGORIES.contains(value)) {
            throw new AiTagClientException("category must be one of AI, 商业, 技术, 金融, 创业");
        }
        return value;
    }

    private BigDecimal confidence(JsonNode root, String field) {
        JsonNode node = root.path(field);
        if (!node.isNumber()) throw new AiTagClientException(field + " must be a number");
        BigDecimal value = node.decimalValue();
        if (value.compareTo(BigDecimal.ZERO) < 0 || value.compareTo(BigDecimal.ONE) > 0) {
            throw new AiTagClientException(field + " must be between 0 and 1");
        }
        return value.setScale(4, java.math.RoundingMode.HALF_UP);
    }

    private String text(JsonNode root, String field) {
        String value = root.path(field).asText("").trim();
        if (value.isBlank()) throw new AiTagClientException(field + " is required");
        return value;
    }

    private String extractJson(String response) {
        if (response == null || response.isBlank()) throw new AiTagClientException("AI returned an empty response");
        int start = response.indexOf('{');
        int end = response.lastIndexOf('}');
        if (start < 0 || end <= start) throw new AiTagClientException("AI returned non-JSON content");
        return response.substring(start, end + 1);
    }

    private void ensureConfigured() {
        if (!properties.enabled()) throw new AiConfigurationException("AI tagging is disabled");
        AiProviderConfig config = configResolver.resolve();
        if (config.apiKey() == null || config.apiKey().isBlank()) {
            throw new AiConfigurationException("AI API key is not configured");
        }
    }

    private String conciseMessage(Exception exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? exception.getClass().getSimpleName() : message;
    }
}

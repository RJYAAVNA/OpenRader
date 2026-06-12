package com.openradar.api.feed.summary;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openradar.api.feed.summary.dto.AiSummaryRequest;
import com.openradar.api.feed.summary.dto.AiSummaryResult;
import com.openradar.api.feed.tag.AiConfigurationException;
import com.openradar.api.feed.tag.AiProviderConfig;
import com.openradar.api.feed.tag.AiProviderConfigResolver;
import com.openradar.api.feed.tag.AiTagClientException;
import com.openradar.api.feed.tag.OpenRadarAiProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class OpenAiCompatibleSummaryClient implements AiSummaryClient {
    private final OpenRadarAiProperties properties;
    private final AiProviderConfigResolver configResolver;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public OpenAiCompatibleSummaryClient(OpenRadarAiProperties properties, AiProviderConfigResolver configResolver,
                                         ObjectMapper objectMapper) {
        this.properties = properties;
        this.configResolver = configResolver;
        this.objectMapper = objectMapper;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.timeoutSeconds() * 1000);
        requestFactory.setReadTimeout(properties.timeoutSeconds() * 1000);
        this.restClient = RestClient.builder().requestFactory(requestFactory).build();
    }

    @Override
    public AiSummaryResult generateSummary(AiSummaryRequest request) {
        ensureConfigured();
        try {
            AiProviderConfig config = configResolver.resolve();
            String prompt = SummaryPromptTemplateV1.render(request);
            AiTagClientException firstFailure = null;
            for (int attempt = 0; attempt < 3; attempt++) {
                try {
                    String correctivePrompt = attempt == 0 ? prompt
                            : prompt + "\n上一次输出过短。请扩写到至少120个中文字符，必要时明确说明原文未提供的信息，然后重新返回。";
                    return parseResult(request(config, correctivePrompt));
                } catch (AiTagClientException exception) {
                    if (firstFailure == null) firstFailure = exception;
                }
            }
            throw firstFailure;
        } catch (AiTagClientException | AiConfigurationException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new AiTagClientException("AI summary request failed: " + conciseMessage(exception), exception);
        }
    }

    private String request(AiProviderConfig config, String prompt) throws Exception {
        Map<String, Object> body = Map.of(
                "model", config.model(),
                "temperature", 0.1,
                "max_tokens", 1000,
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(Map.of("role", "user", "content", prompt)));
        String response = restClient.post()
                .uri(config.baseUrl() + "/chat/completions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + config.apiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);
        JsonNode content = objectMapper.readTree(response).path("choices").path(0).path("message").path("content");
        if (!content.isTextual()) throw new AiTagClientException("AI response does not contain message content");
        return content.asText();
    }

    AiSummaryResult parseResult(String rawResponse) {
        try {
            JsonNode json = objectMapper.readTree(extractJson(rawResponse));
            String summary = json.path("summary").asText("").trim();
            int length = summary.codePointCount(0, summary.length());
            if (length < 100 || length > 300) {
                throw new AiTagClientException("summary must contain 100-300 characters");
            }
            return new AiSummaryResult(summary);
        } catch (AiTagClientException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new AiTagClientException("AI returned invalid summary JSON: " + conciseMessage(exception), exception);
        }
    }

    private String extractJson(String response) {
        if (response == null || response.isBlank()) throw new AiTagClientException("AI returned an empty response");
        int start = response.indexOf('{');
        int end = response.lastIndexOf('}');
        if (start < 0 || end <= start) throw new AiTagClientException("AI returned non-JSON content");
        return response.substring(start, end + 1);
    }

    private void ensureConfigured() {
        if (!properties.enabled()) throw new AiConfigurationException("AI summary is disabled");
        AiProviderConfig config = configResolver.resolve();
        if (config.apiKey() == null || config.apiKey().isBlank()) {
            throw new AiConfigurationException("AI API key is not configured");
        }
    }

    private String conciseMessage(Exception exception) {
        return exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage();
    }
}

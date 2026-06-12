package com.openradar.api.feed.tag;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OpenAiCompatibleTagClientTest {
    private final OpenRadarAiProperties properties = properties();
    private final OpenAiCompatibleTagClient client = new OpenAiCompatibleTagClient(
            properties, new AiProviderConfigResolver(properties), new ObjectMapper());

    @Test
    void parsesMarkdownWrappedJson() {
        var result = client.parseResult("""
                ```json
                {"topicTags":["AI","Java","Agent"],"domainTags":["技术"],"intentTags":["趋势"],
                 "entities":[],"importanceScore":4,"qualityScore":5,"category":"AI",
                 "categoryConfidence":0.91,"tagReason":"测试标签"}
                ```
                """);
        assertThat(result.topicTags()).containsExactly("AI", "Java", "Agent");
        assertThat(result.qualityScore()).isEqualTo(5);
        assertThat(result.category()).isEqualTo("AI");
    }

    @Test
    void rejectsInvalidScoresAndNonJson() {
        assertThatThrownBy(() -> client.parseResult("not json")).isInstanceOf(AiTagClientException.class);
        assertThatThrownBy(() -> client.parseResult("""
                {"topicTags":["AI","Java","Agent"],"domainTags":["技术"],"intentTags":["趋势"],
                 "entities":[],"importanceScore":9,"qualityScore":5,"category":"AI",
                 "categoryConfidence":0.91,"tagReason":"测试标签"}
                """)).isInstanceOf(AiTagClientException.class);
    }

    private OpenRadarAiProperties properties() {
        return new OpenRadarAiProperties(true, "deepseek", "", "", "",
                Map.of("deepseek", new OpenRadarAiProperties.ProviderConfig(
                        "key", "https://api.deepseek.com", "deepseek-chat")),
                1, 8000, 10, "v1", "0 0/10 * * * ?");
    }
}

package com.openradar.api.feed.summary;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openradar.api.feed.tag.AiProviderConfigResolver;
import com.openradar.api.feed.tag.AiTagClientException;
import com.openradar.api.feed.tag.OpenRadarAiProperties;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OpenAiCompatibleSummaryClientTest {
    private final OpenRadarAiProperties properties = properties();
    private final OpenAiCompatibleSummaryClient client = new OpenAiCompatibleSummaryClient(
            properties, new AiProviderConfigResolver(properties), new ObjectMapper());

    @Test
    void parsesSummaryBetweenOneHundredAndThreeHundredCharacters() {
        String summary = "这是一段用于验证文章摘要长度和解析逻辑的中文内容，"
                + "它会保留文章中的关键主体、主要变化、核心结论以及可能产生的影响，"
                + "同时避免编造输入内容中不存在的信息，并确保最终结果可以直接展示在信息流文章卡片中。"
                + "摘要结果还会经过长度校验并保存处理状态，方便用户查看、重新生成和定位失败原因。";

        assertThat(client.parseResult("{\"summary\":\"" + summary + "\"}").summary()).isEqualTo(summary);
    }

    @Test
    void rejectsSummaryOutsideRequiredLengthAndInvalidJson() {
        assertThatThrownBy(() -> client.parseResult("{\"summary\":\"太短\"}"))
                .isInstanceOf(AiTagClientException.class);
        assertThatThrownBy(() -> client.parseResult("not json"))
                .isInstanceOf(AiTagClientException.class);
    }

    private OpenRadarAiProperties properties() {
        return new OpenRadarAiProperties(true, "deepseek", "", "", "",
                Map.of("deepseek", new OpenRadarAiProperties.ProviderConfig(
                        "key", "https://api.deepseek.com", "deepseek-chat")),
                1, 8000, 10, "v1", "0 0/10 * * * ?");
    }
}

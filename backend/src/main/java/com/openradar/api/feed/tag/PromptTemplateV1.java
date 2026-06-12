package com.openradar.api.feed.tag;

import com.openradar.api.feed.tag.dto.AiTagRequest;

public final class PromptTemplateV1 {
    private PromptTemplateV1() {
    }

    public static String render(AiTagRequest request) {
        return """
                你是 OpenRadar 的信息分类引擎。请只根据输入文章内容生成结构化标签，不要编造信息。
                只返回严格 JSON，不要返回 Markdown 或解释性文本。
                JSON 字段：topicTags(3-5个简短中文主题)、domainTags(1-3个领域)、intentTags(1-4个意图)、
                entities(0-8个文章中真实出现的实体)、importanceScore(1-5)、qualityScore(1-5)、
                tagReason(一句中文，不超过80字)。
                domainTags 建议范围：技术、商业、职业发展、投资、产品、市场、教育、生活方式、政策、社会、金融。
                intentTags 建议范围：学习、机会、风险、趋势、工具、观点、新闻、案例、招聘、融资、活动。
                category 必须且只能是以下之一：AI、商业、技术、金融、创业。
                categoryConfidence 为 0 到 1 之间的小数，表示分类置信度。

                sourceName:
                %s
                sourceUrl:
                %s
                title:
                %s
                summary:
                %s
                content:
                %s
                publishedAt:
                %s
                """.formatted(safe(request.sourceName()), safe(request.sourceUrl()), safe(request.title()),
                safe(request.summary()), safe(request.content()), request.publishedAt() == null ? "" : request.publishedAt());
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}

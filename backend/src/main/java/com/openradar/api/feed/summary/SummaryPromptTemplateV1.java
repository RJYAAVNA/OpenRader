package com.openradar.api.feed.summary;

import com.openradar.api.feed.summary.dto.AiSummaryRequest;

public final class SummaryPromptTemplateV1 {
    private SummaryPromptTemplateV1() {
    }

    public static String render(AiSummaryRequest request) {
        return """
                你是 OpenRadar 的文章摘要引擎。请只根据输入内容生成客观、完整的中文摘要，不要编造信息。
                摘要必须为100到300个中文字符，建议写到120到220字，保留关键主体、变化、结论和影响。
                如果原文很短，可以明确说明原文没有提供哪些背景或影响信息，但不要编造这些信息。
                只返回严格 JSON，不要返回 Markdown 或解释性文本，格式为：{"summary":"摘要内容"}。

                sourceName:
                %s
                title:
                %s
                rawSummary:
                %s
                content:
                %s
                """.formatted(safe(request.sourceName()), safe(request.title()), safe(request.rawSummary()), safe(request.content()));
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}

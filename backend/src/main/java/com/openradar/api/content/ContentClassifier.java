package com.openradar.api.content;

import com.openradar.api.opportunity.OpportunityType;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class ContentClassifier {
    public ContentCategory classify(String title, String body, String sourceCategory) {
        String text = normalize(title + " " + body + " " + sourceCategory);
        if (containsAny(text, "ai", "agent", "llm", "openai", "anthropic", "langchain", "模型", "智能体")) {
            return ContentCategory.AI;
        }
        if (containsAny(text, "saas", "subscription", "b2b", "crm", "software as a service")) {
            return ContentCategory.SAAS;
        }
        if (containsAny(text, "出海", "global", "overseas", "international expansion")) {
            return ContentCategory.GO_GLOBAL;
        }
        if (containsAny(text, "shopify", "amazon", "跨境", "ecommerce", "e-commerce", "电商")) {
            return ContentCategory.CROSS_BORDER_ECOMMERCE;
        }
        if (containsAny(text, "career", "job", "hiring", "招聘", "简历", "职业")) {
            return ContentCategory.CAREER;
        }
        if (containsAny(text, "english", "ielts", "toefl", "英语", "口语")) {
            return ContentCategory.ENGLISH;
        }
        if (containsAny(text, "investment", "funding", "stock", "crypto", "投资", "融资", "股票")) {
            return ContentCategory.INVESTMENT;
        }
        if (containsAny(text, "business", "market", "revenue", "商业", "增长", "营收")) {
            return ContentCategory.BUSINESS;
        }
        return ContentCategory.OTHER;
    }

    public OpportunityType opportunityType(String title, String body) {
        String text = normalize(title + " " + body);
        if (containsAny(text, "hiring", "job", "recruit", "招聘", "岗位", "顾问")) {
            return OpportunityType.JOB;
        }
        if (containsAny(text, "startup", "founder", "创业", "融资", "venture")) {
            return OpportunityType.STARTUP;
        }
        if (containsAny(text, "api", "framework", "developer", "github", "开源", "技术")) {
            return OpportunityType.TECH;
        }
        if (containsAny(text, "community", "conference", "meetup", "network", "社群", "大会")) {
            return OpportunityType.NETWORK;
        }
        if (containsAny(text, "course", "learn", "tutorial", "学习", "课程")) {
            return OpportunityType.LEARNING;
        }
        return OpportunityType.BUSINESS;
    }

    public String summarize(String body) {
        if (body == null || body.isBlank()) {
            return "";
        }
        String compact = body.replaceAll("\\s+", " ").trim();
        return compact.length() <= 180 ? compact : compact.substring(0, 180) + "...";
    }

    public String keywords(String title, String body) {
        String text = normalize(title + " " + body);
        StringBuilder result = new StringBuilder();
        appendKeyword(result, text, "AI", "ai", "agent", "llm", "模型", "智能体");
        appendKeyword(result, text, "SaaS", "saas", "b2b");
        appendKeyword(result, text, "Shopify", "shopify");
        appendKeyword(result, text, "招聘", "hiring", "job", "招聘");
        appendKeyword(result, text, "出海", "global", "出海", "overseas");
        appendKeyword(result, text, "投资", "investment", "funding", "投资", "融资");
        return result.isEmpty() ? "机会, 信息源" : result.toString();
    }

    private void appendKeyword(StringBuilder builder, String text, String keyword, String... tokens) {
        if (containsAny(text, tokens)) {
            if (!builder.isEmpty()) {
                builder.append(", ");
            }
            builder.append(keyword);
        }
    }

    private boolean containsAny(String text, String... tokens) {
        for (String token : tokens) {
            if (text.contains(token.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    private String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
}

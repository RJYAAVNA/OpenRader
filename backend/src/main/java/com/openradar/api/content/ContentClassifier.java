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
        if (containsAny(text, "career", "job", "hiring", "招聘", "岗位", "职业")) {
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
        String[] sentences = compact.split("(?<=[。！？.!?])");
        StringBuilder summary = new StringBuilder();
        for (String sentence : sentences) {
            if (summary.length() + sentence.length() > 220) {
                break;
            }
            summary.append(sentence);
            if (summary.length() >= 90) {
                break;
            }
        }
        return summary.isEmpty() ? limit(compact, 220) : summary.toString();
    }

    public String actionAdvice(String title, String body, ContentCategory category, OpportunityType type) {
        String text = normalize(title + " " + body);
        if (containsAny(text, "发布", "launch", "开源", "open source", "api", "sdk")) {
            return "建议：评估它能否接入现有工作流，选一个真实任务做低成本验证，并记录效率变化。";
        }
        if (containsAny(text, "招聘", "hiring", "job", "岗位")) {
            return "建议：提取岗位要求与能力缺口；若方向匹配，整理作品与经历后再决定是否跟进。";
        }
        if (containsAny(text, "融资", "investment", "ipo", "上市", "收购")) {
            return "建议：把它视为行业热度信号，继续核验商业模式、竞争格局与风险，不作为单独决策依据。";
        }
        return switch (category) {
            case AI -> "建议：判断它解决的是演示型需求还是真实痛点，优先寻找一周内可验证的应用场景。";
            case SAAS -> "建议：关注目标用户、付费意愿与替代方案，先访谈再考虑产品化。";
            case GO_GLOBAL -> "建议：核对目标市场、渠道和合规成本，再评估进入窗口。";
            case CROSS_BORDER_ECOMMERCE -> "建议：重点验证品类增速、供应链稳定性和获客成本。";
            case CAREER -> "建议：对照自身能力与岗位需求，形成具体的补齐计划。";
            case INVESTMENT -> "建议：核验来源与风险，把该信息放入更长周期的数据中观察。";
            default -> type == OpportunityType.LEARNING
                    ? "建议：判断内容是否能补足当前能力缺口，安排一次短时实践。"
                    : "建议：先判断它与你当前目标的相关性，再决定是否深入阅读或行动。";
        };
    }

    private String limit(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max) + "...";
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

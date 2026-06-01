package com.openradar.api.content;

public enum ContentCategory {
    AI("AI"),
    SAAS("SaaS"),
    BUSINESS("商业"),
    GO_GLOBAL("出海"),
    CROSS_BORDER_ECOMMERCE("跨境电商"),
    CAREER("职业发展"),
    ENGLISH("英语"),
    INVESTMENT("投资"),
    OTHER("其他");

    private final String label;

    ContentCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

package com.openradar.api.opportunity;

import com.openradar.api.content.ContentCategory;
import com.openradar.api.content.ContentItem;
import com.openradar.api.content.ContentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OpportunityEngine {
    private static final ZoneId APP_ZONE = ZoneId.of("Asia/Shanghai");

    private final ContentRepository contentRepository;
    private final OpportunityRepository opportunityRepository;

    public OpportunityEngine(ContentRepository contentRepository, OpportunityRepository opportunityRepository) {
        this.contentRepository = contentRepository;
        this.opportunityRepository = opportunityRepository;
    }

    @Transactional(readOnly = true)
    public List<OpportunityResponse> today() {
        return opportunityRepository.findByCreatedAtGreaterThanEqualOrderByConfidenceDescCreatedAtDesc(startOfToday())
                .stream()
                .map(OpportunityResponse::from)
                .toList();
    }

    @Transactional
    public List<OpportunityResponse> regenerateToday() {
        Instant since = startOfToday();
        opportunityRepository.deleteByCreatedAtGreaterThanEqual(since);
        List<ContentItem> recent = contentRepository.findRecent(since);
        List<Opportunity> opportunities = build(recent);
        return opportunityRepository.saveAll(opportunities).stream()
                .sorted(Comparator.comparingInt(Opportunity::getConfidence).reversed())
                .map(OpportunityResponse::from)
                .toList();
    }

    private List<Opportunity> build(List<ContentItem> items) {
        Map<String, List<ContentItem>> buckets = new LinkedHashMap<>();
        for (ContentItem item : items) {
            String bucket = detectBucket(item);
            if (bucket != null) {
                buckets.computeIfAbsent(bucket, ignored -> new ArrayList<>()).add(item);
            }
        }
        return buckets.entrySet().stream()
                .map(entry -> toOpportunity(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingInt(Opportunity::getConfidence).reversed())
                .limit(8)
                .toList();
    }

    private String detectBucket(ContentItem item) {
        String text = normalize(item.getTitle() + " " + item.getContent() + " " + item.getKeywords());
        if (containsAny(text, "agent", "workflow", "automation", "智能体", "工作流", "自动化")) {
            return "AI工作流顾问";
        }
        if (containsAny(text, "shopify", "amazon", "跨境", "ecommerce", "电商")) {
            return "跨境电商服务商";
        }
        if (containsAny(text, "api", "sdk", "framework", "开源", "developer")) {
            return "开发者工具机会";
        }
        if (containsAny(text, "hiring", "job", "招聘", "岗位")) {
            return "新兴岗位机会";
        }
        if (containsAny(text, "funding", "融资", "investment", "投资")) {
            return "资本关注赛道";
        }
        if (item.getCategory() == ContentCategory.AI) {
            return "AI应用落地机会";
        }
        if (item.getCategory() == ContentCategory.SAAS) {
            return "垂直SaaS机会";
        }
        return null;
    }

    private Opportunity toOpportunity(String title, List<ContentItem> items) {
        Set<String> sourceNames = items.stream()
                .map(item -> item.getSource().getName())
                .collect(Collectors.toSet());
        ContentCategory category = items.stream()
                .collect(Collectors.groupingBy(ContentItem::getCategory, Collectors.counting()))
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(ContentCategory.OTHER);

        Opportunity opportunity = new Opportunity();
        opportunity.setTitle(title);
        opportunity.setCategory(category);
        opportunity.setSourceCount(sourceNames.size());
        opportunity.setSources(items.stream()
                .map(ContentItem::getSource)
                .collect(Collectors.toCollection(java.util.LinkedHashSet::new)));
        opportunity.setConfidence(Math.min(95, 55 + items.size() * 8 + sourceNames.size() * 6));
        opportunity.setReason(reason(title, items.size(), sourceNames));
        return opportunity;
    }

    private String reason(String title, int itemCount, Set<String> sourceNames) {
        String sources = sourceNames.stream().sorted().limit(4).collect(Collectors.joining("、"));
        return "过去24小时内发现 " + itemCount + " 条相关信号，覆盖 " + sourceNames.size() + " 个独立来源（" + sources + "）。建议先核验需求与时效，再决定是否投入跟进。";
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

    private Instant startOfToday() {
        return LocalDate.now(APP_ZONE).atStartOfDay(APP_ZONE).toInstant();
    }
}

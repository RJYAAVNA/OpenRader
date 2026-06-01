package com.openradar.api.content;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class RecommendationService {
    private final ContentRepository contentRepository;

    public RecommendationService(ContentRepository contentRepository) {
        this.contentRepository = contentRepository;
    }

    @Transactional(readOnly = true)
    public List<RecommendationResponse> antiCocoon() {
        List<ContentItem> items = contentRepository.findTop20ByOrderByCreatedAtDesc();
        List<RecommendationResponse> result = new ArrayList<>();
        addLane(result, items, "HIGH_INTEREST", "60% 高兴趣内容", 12, ContentCategory.AI, ContentCategory.SAAS, ContentCategory.BUSINESS);
        addLane(result, items, "ADJACENT", "20% 相邻领域", 4, ContentCategory.GO_GLOBAL, ContentCategory.CROSS_BORDER_ECOMMERCE, ContentCategory.CAREER);
        addLane(result, items, "DIFFERENT_VIEW", "10% 不同观点", 2, ContentCategory.INVESTMENT, ContentCategory.ENGLISH);
        addLane(result, items.stream().sorted(Comparator.comparing(ContentItem::getId)).toList(), "RANDOM_EXPLORE", "10% 随机探索", 2, ContentCategory.OTHER);
        return result.stream().limit(20).toList();
    }

    private void addLane(List<RecommendationResponse> result, List<ContentItem> items, String lane, String label, int limit, ContentCategory... categories) {
        List<ContentCategory> allowed = List.of(categories);
        items.stream()
                .filter(item -> allowed.contains(item.getCategory()))
                .limit(limit)
                .map(item -> new RecommendationResponse(lane, label, ContentResponse.from(item)))
                .forEach(result::add);
    }
}

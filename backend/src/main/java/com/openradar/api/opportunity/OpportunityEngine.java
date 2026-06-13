package com.openradar.api.opportunity;

import com.openradar.api.feed.FeedSource;
import com.openradar.api.feed.tag.FeedItemTag;
import com.openradar.api.feed.tag.FeedItemTagRepository;
import com.openradar.api.radar.interest.UserInterestService;
import com.openradar.api.radar.keyword.KeywordStatResponse;
import com.openradar.api.radar.keyword.KeywordStatService;
import com.openradar.api.radar.trend.TrendAnalysisService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class OpportunityEngine {
    private static final ZoneId RADAR_ZONE = ZoneId.of("Asia/Shanghai");

    private final OpportunitySignalRepository repository;
    private final TrendAnalysisService trends;
    private final KeywordStatService keywords;
    private final UserInterestService interests;
    private final FeedItemTagRepository tags;
    private final OpportunityAiEnhancer ai;

    public OpportunityEngine(
            OpportunitySignalRepository repository,
            TrendAnalysisService trends,
            KeywordStatService keywords,
            UserInterestService interests,
            FeedItemTagRepository tags,
            OpportunityAiEnhancer ai
    ) {
        this.repository = repository;
        this.trends = trends;
        this.keywords = keywords;
        this.interests = interests;
        this.tags = tags;
        this.ai = ai;
    }

    @Transactional(readOnly = true)
    public List<OpportunityResponse> today() {
        return repository.findByGeneratedAtGreaterThanEqualOrderByScoreDescGeneratedAtDesc(startOfToday())
                .stream()
                .map(OpportunityResponse::from)
                .toList();
    }

    @Transactional
    public List<OpportunityResponse> regenerateToday() {
        interests.analyze();
        keywords.analyze(30);
        List<KeywordStatResponse> candidates = trends.analyze(7);
        repository.deleteByGeneratedAtGreaterThanEqual(startOfToday());

        List<OpportunitySignal> signals = candidates.stream()
                .filter(this::meetsThreshold)
                .limit(8)
                .map(this::createSignal)
                .toList();

        return repository.saveAll(signals).stream()
                .sorted(Comparator.comparing(OpportunitySignal::getScore).reversed())
                .map(OpportunityResponse::from)
                .toList();
    }

    private boolean meetsThreshold(KeywordStatResponse candidate) {
        return candidate.articleCount() >= 3
                && candidate.sourceCount() >= 2
                && candidate.growthRate() != null
                && candidate.growthRate().compareTo(BigDecimal.valueOf(50)) >= 0;
    }

    private OpportunitySignal createSignal(KeywordStatResponse candidate) {
        String evidence = candidate.articleCount() + " 篇相关文章，来自 "
                + candidate.sourceCount() + " 个独立来源，近 7 天增长 "
                + candidate.growthRate().setScale(0, RoundingMode.HALF_UP) + "%。";
        String suggestion = "关注 " + candidate.keyword() + " 相关产品、基础设施与落地案例。";

        OpportunitySignal signal = new OpportunitySignal();
        signal.setTitle(candidate.keyword() + " 方向正在升温");
        signal.setDescription(evidence);
        signal.setSuggestion(suggestion);
        signal.setDomain(candidate.keyword());
        signal.setEvidence(List.of(evidence));
        signal.setScore(calculateScore(candidate));
        signal.setSources(findSources(candidate.keyword(), candidate.keywordType()));

        enhanceWithAi(signal, candidate.keyword(), evidence, suggestion);
        return signal;
    }

    private BigDecimal calculateScore(KeywordStatResponse candidate) {
        int score = 50
                + candidate.articleCount() * 5
                + candidate.sourceCount() * 5
                + candidate.growthRate().intValue() / 10;
        return BigDecimal.valueOf(Math.min(99, score));
    }

    private void enhanceWithAi(OpportunitySignal signal, String keyword, String evidence, String suggestion) {
        try {
            OpportunityAiEnhancer.Enhancement enhancement = ai.enhance(keyword, evidence, suggestion);
            if (!enhancement.title().isBlank()) {
                signal.setTitle(enhancement.title());
            }
            if (!enhancement.description().isBlank()) {
                signal.setDescription(enhancement.description());
            }
            if (!enhancement.suggestion().isBlank()) {
                signal.setSuggestion(enhancement.suggestion());
            }
        } catch (Exception ignored) {
            // Rule-generated content is the guaranteed fallback when AI is unavailable.
        }
    }

    private Set<FeedSource> findSources(String keyword, String keywordType) {
        Set<FeedSource> result = new LinkedHashSet<>();
        tags.findByTagStatusAndDeleted(FeedItemTag.SUCCESS, 0).stream()
                .filter(tag -> itemTime(tag).isAfter(Instant.now().minus(7, ChronoUnit.DAYS)))
                .filter(tag -> matches(tag, keyword, keywordType))
                .forEach(tag -> result.add(tag.getSource()));
        return result;
    }

    private Instant itemTime(FeedItemTag tag) {
        return tag.getItem().getPublishedAt() == null ? tag.getItem().getCreatedAt() : tag.getItem().getPublishedAt();
    }

    private boolean matches(FeedItemTag tag, String keyword, String keywordType) {
        if ("CATEGORY".equals(keywordType)) {
            return keyword.equals(tag.getItem().getCategory());
        }
        List<String> values = "DOMAIN".equals(keywordType) ? tag.getDomainTags() : tag.getTopicTags();
        return values.contains(keyword);
    }

    private Instant startOfToday() {
        return LocalDate.now(RADAR_ZONE).atStartOfDay(RADAR_ZONE).toInstant();
    }
}

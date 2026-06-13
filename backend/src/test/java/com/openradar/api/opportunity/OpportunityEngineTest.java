package com.openradar.api.opportunity;

import com.openradar.api.feed.FeedSource;
import com.openradar.api.feed.FeedItem;
import com.openradar.api.feed.tag.FeedItemTag;
import com.openradar.api.feed.tag.FeedItemTagRepository;
import com.openradar.api.radar.interest.UserInterestService;
import com.openradar.api.radar.keyword.KeywordStatResponse;
import com.openradar.api.radar.keyword.KeywordStatService;
import com.openradar.api.radar.trend.TrendAnalysisService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OpportunityEngineTest {
    @Test
    void filtersWeakTrendsAssociatesSourcesAndFallsBackWhenAiFails() {
        OpportunitySignalRepository repository = mock(OpportunitySignalRepository.class);
        TrendAnalysisService trends = mock(TrendAnalysisService.class);
        KeywordStatService keywords = mock(KeywordStatService.class);
        UserInterestService interests = mock(UserInterestService.class);
        FeedItemTagRepository tags = mock(FeedItemTagRepository.class);
        OpportunityAiEnhancer ai = mock(OpportunityAiEnhancer.class);
        OpportunityEngine engine = new OpportunityEngine(repository, trends, keywords, interests, tags, ai);

        KeywordStatResponse strong = stat("Agent", 3, 2, 75);
        KeywordStatResponse tooSmall = stat("MCP", 2, 2, 100);
        FeedSource sourceA = source("A");
        FeedSource sourceB = source("B");
        FeedItemTag tagA = tag("Agent", sourceA);
        FeedItemTag tagB = tag("Agent", sourceB);
        when(trends.analyze(7)).thenReturn(List.of(strong, tooSmall));
        when(tags.findByTagStatusAndDeleted(FeedItemTag.SUCCESS, 0))
                .thenReturn(List.of(tagA, tagB));
        when(ai.enhance(
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyString()
        )).thenThrow(new RuntimeException("AI unavailable"));
        when(repository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        List<OpportunityResponse> result = engine.regenerateToday();

        assertThat(result).singleElement().satisfies(opportunity -> {
            assertThat(opportunity.title()).isEqualTo("Agent 方向正在升温");
            assertThat(opportunity.reason()).contains("3 篇相关文章", "近 7 天增长 75%", "建议：");
            assertThat(opportunity.sourceCount()).isEqualTo(2);
        });
        verify(interests).analyze();
        verify(keywords).analyze(30);
        verify(trends).analyze(7);
    }

    private KeywordStatResponse stat(String keyword, int articles, int sources, int growth) {
        return new KeywordStatResponse(
                keyword,
                "TOPIC",
                LocalDate.now(),
                "TREND_DAYS_7",
                articles,
                sources,
                BigDecimal.valueOf(growth),
                BigDecimal.valueOf(articles * 10L + sources * 5L)
        );
    }

    private FeedItemTag tag(String topic, FeedSource source) {
        FeedItemTag tag = mock(FeedItemTag.class);
        FeedItem item = mock(FeedItem.class);
        when(tag.getTopicTags()).thenReturn(List.of(topic));
        when(tag.getSource()).thenReturn(source);
        when(tag.getItem()).thenReturn(item);
        when(item.getPublishedAt()).thenReturn(Instant.now());
        return tag;
    }

    private FeedSource source(String name) {
        FeedSource source = mock(FeedSource.class);
        when(source.getName()).thenReturn(name);
        return source;
    }
}

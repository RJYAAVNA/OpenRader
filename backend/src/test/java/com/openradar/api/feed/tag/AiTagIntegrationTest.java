package com.openradar.api.feed.tag;

import com.openradar.api.feed.FeedItemService;
import com.openradar.api.feed.FeedSourceService;
import com.openradar.api.feed.RssFeedClient;
import com.openradar.api.feed.RssFetchService;
import com.openradar.api.feed.dto.FeedItemResponse;
import com.openradar.api.feed.dto.FeedSourceCreateRequest;
import com.openradar.api.feed.dto.FeedSourceResponse;
import com.openradar.api.feed.tag.dto.AiTagResult;
import com.openradar.api.feed.tag.dto.BatchTagResult;
import com.openradar.api.feed.tag.dto.FeedItemTagResponse;
import com.rometools.rome.feed.synd.SyndEntryImpl;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.feed.synd.SyndFeedImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.Instant;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:ai-tag-test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "spring.quartz.auto-startup=false",
        "spring.task.scheduling.enabled=false",
        "openradar.ai.enabled=true",
        "openradar.ai.api-key=test-key",
        "openradar.ai.batch-size=10"
})
class AiTagIntegrationTest {
    @Autowired private FeedSourceService sourceService;
    @Autowired private RssFetchService fetchService;
    @Autowired private FeedItemService itemService;
    @Autowired private FeedItemTagService tagService;
    @MockBean private RssFeedClient feedClient;
    @MockBean private AiTagClient aiTagClient;

    @Test
    void tagsFiltersStatsForcesAndContinuesAfterBatchFailure() {
        String url = "https://example.com/ai.xml";
        when(feedClient.validateUrl(url)).thenReturn(java.net.URI.create(url));
        when(feedClient.fetch(url)).thenReturn(feed());
        when(aiTagClient.generateTags(any())).thenReturn(result("AI"));

        FeedSourceResponse source = sourceService.create(new FeedSourceCreateRequest("AI Feed", url, "tech", null));
        fetchService.fetchSource(source.id());
        List<FeedItemResponse> items = itemService.list(source.id(), null, null, null, null, null, 1, 20).getContent();

        FeedItemTagResponse first = tagService.tagSingleItem(items.getFirst().id(), false);
        tagService.tagSingleItem(items.getFirst().id(), false);
        assertThat(first.topicTags()).contains("AI");
        assertThat(itemService.detail(items.getFirst().id()).category()).isEqualTo("AI");
        assertThat(itemService.detail(items.getFirst().id()).categoryConfidence()).isEqualByComparingTo("0.9000");
        verify(aiTagClient, times(1)).generateTags(any());

        tagService.tagSingleItem(items.getFirst().id(), true);
        verify(aiTagClient, times(2)).generateTags(any());
        assertThat(itemService.list(null, null, null, null, null, null, "AI", null, null, null,
                4, 4, 1, "AI", 1, 20)).hasSize(1);
        assertThat(tagService.stats().topicTags()).anySatisfy(tag -> assertThat(tag.tag()).isEqualTo("AI"));

        doThrow(new AiTagClientException("timeout")).when(aiTagClient).generateTags(any());
        BatchTagResult batch = tagService.batchTagUntaggedItems(10);
        assertThat(batch.totalCount()).isEqualTo(1);
        assertThat(batch.failedCount()).isEqualTo(1);
    }

    private AiTagResult result(String topic) {
        return new AiTagResult(List.of(topic, "Java", "Agent"), List.of("技术"), List.of("趋势"),
                List.of("OpenRadar"), 4, 4, "AI", new BigDecimal("0.9000"), "文章讨论 AI 技术趋势", "{}");
    }

    private SyndFeed feed() {
        SyndFeedImpl feed = new SyndFeedImpl();
        feed.setTitle("AI Feed");
        feed.setLink("https://example.com");
        feed.setEntries(List.of(entry("1", "AI article"), entry("2", "Java article")));
        return feed;
    }

    private SyndEntryImpl entry(String id, String title) {
        SyndEntryImpl entry = new SyndEntryImpl();
        entry.setUri("guid-" + id);
        entry.setTitle(title);
        entry.setLink("https://example.com/" + id);
        entry.setPublishedDate(Date.from(Instant.now()));
        return entry;
    }
}

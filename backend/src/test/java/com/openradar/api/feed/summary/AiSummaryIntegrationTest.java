package com.openradar.api.feed.summary;

import com.openradar.api.feed.FeedItemService;
import com.openradar.api.feed.FeedSourceService;
import com.openradar.api.feed.RssFeedClient;
import com.openradar.api.feed.RssFetchService;
import com.openradar.api.feed.dto.FeedItemResponse;
import com.openradar.api.feed.dto.FeedSourceCreateRequest;
import com.openradar.api.feed.dto.FeedSourceResponse;
import com.openradar.api.feed.summary.dto.AiSummaryResult;
import com.openradar.api.feed.summary.dto.BatchSummaryResult;
import com.openradar.api.feed.summary.dto.FeedItemAiSummaryResponse;
import com.openradar.api.feed.tag.AiTagClientException;
import com.rometools.rome.feed.synd.SyndEntryImpl;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.feed.synd.SyndFeedImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:ai-summary-test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE",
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
class AiSummaryIntegrationTest {
    @Autowired private FeedSourceService sourceService;
    @Autowired private RssFetchService fetchService;
    @Autowired private FeedItemService itemService;
    @Autowired private FeedItemAiSummaryService summaryService;
    @MockBean private RssFeedClient feedClient;
    @MockBean private AiSummaryClient summaryClient;

    @Test
    void summarizesReturnsWithItemsForcesAndContinuesAfterBatchFailure() {
        String url = "https://example.com/summary.xml";
        when(feedClient.validateUrl(url)).thenReturn(java.net.URI.create(url));
        when(feedClient.fetch(url)).thenReturn(feed());
        when(summaryClient.generateSummary(any())).thenReturn(new AiSummaryResult(summary()));

        FeedSourceResponse source = sourceService.create(new FeedSourceCreateRequest("Summary Feed", url, "tech", null));
        fetchService.fetchSource(source.id());
        List<FeedItemResponse> items = itemService.list(source.id(), null, null, null, null, null, 1, 20).getContent();

        FeedItemAiSummaryResponse first = summaryService.summarize(items.getFirst().id(), false);
        summaryService.summarize(items.getFirst().id(), false);
        assertThat(first.summary()).isEqualTo(summary());
        verify(summaryClient, times(1)).generateSummary(any());

        summaryService.summarize(items.getFirst().id(), true);
        verify(summaryClient, times(2)).generateSummary(any());
        assertThat(itemService.detail(items.getFirst().id()).aiSummary().summary()).isEqualTo(summary());

        doThrow(new AiTagClientException("timeout")).when(summaryClient).generateSummary(any());
        BatchSummaryResult batch = summaryService.batchSummarize(10);
        assertThat(batch.totalCount()).isEqualTo(1);
        assertThat(batch.failedCount()).isEqualTo(1);
    }

    private String summary() {
        return "本文介绍了一个用于验证 AI 摘要能力的示例文章，"
                + "系统读取标题、原始摘要和正文后生成结构化结果，并将摘要、模型、提示版本和处理状态持久化。"
                + "用户可以在文章卡片中查看摘要，也可以在内容更新或结果不理想时重新生成。";
    }

    private SyndFeed feed() {
        SyndFeedImpl feed = new SyndFeedImpl();
        feed.setTitle("Summary Feed");
        feed.setLink("https://example.com");
        feed.setEntries(List.of(entry("1", "Summary article"), entry("2", "Another article")));
        return feed;
    }

    private SyndEntryImpl entry(String id, String title) {
        SyndEntryImpl entry = new SyndEntryImpl();
        entry.setUri("summary-guid-" + id);
        entry.setTitle(title);
        entry.setLink("https://example.com/summary/" + id);
        entry.setPublishedDate(Date.from(Instant.now()));
        return entry;
    }
}

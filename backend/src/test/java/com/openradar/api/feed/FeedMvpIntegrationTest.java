package com.openradar.api.feed;

import com.openradar.api.feed.dto.FeedItemResponse;
import com.openradar.api.feed.dto.FeedSourceCreateRequest;
import com.openradar.api.feed.dto.FeedSourceResponse;
import com.openradar.api.feed.dto.FetchResult;
import com.openradar.api.feed.favorite.FeedItemFavoriteRepository;
import com.openradar.api.feed.history.FeedItemBehavior;
import com.openradar.api.feed.history.FeedItemBehaviorRepository;
import com.openradar.api.feed.history.FeedItemHistoryService;
import com.rometools.rome.feed.synd.SyndContentImpl;
import com.rometools.rome.feed.synd.SyndEntryImpl;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.feed.synd.SyndFeedImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:feed-mvp-test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "spring.quartz.auto-startup=false",
        "spring.task.scheduling.enabled=false"
})
class FeedMvpIntegrationTest {
    @Autowired
    private FeedSourceService sourceService;
    @Autowired
    private RssFetchService fetchService;
    @Autowired
    private FeedItemService itemService;
    @Autowired
    private FeedItemFavoriteRepository favoriteRepository;
    @Autowired
    private FeedItemBehaviorRepository behaviorRepository;
    @Autowired
    private FeedItemHistoryService historyService;
    @MockBean
    private RssFeedClient feedClient;

    @Test
    void createsFetchesDeduplicatesAndUpdatesItemState() {
        String url = "https://example.com/feed.xml";
        when(feedClient.validateUrl(url)).thenReturn(java.net.URI.create(url));
        when(feedClient.fetch(url)).thenReturn(feed());

        FeedSourceResponse source = sourceService.create(new FeedSourceCreateRequest(null, url, "tech", null));
        assertThat(source.name()).isEqualTo("Example Feed");

        FetchResult first = fetchService.fetchSource(source.id());
        FetchResult second = fetchService.fetchSource(source.id());
        assertThat(first.success()).isTrue();
        assertThat(first.insertedCount()).isEqualTo(1);
        assertThat(second.insertedCount()).isZero();
        assertThat(second.skippedCount()).isEqualTo(1);

        FeedItemResponse item = itemService.list(source.id(), "article", 0, 0, null, null, 1, 20)
                .getContent().getFirst();
        assertThat(itemService.setReadStatus(item.id(), 1).readStatus()).isEqualTo(1);
        assertThat(behaviorRepository.countByItemIdAndBehaviorType(item.id(), FeedItemBehavior.READ)).isEqualTo(1);
        assertThat(historyService.history(1, 20).getContent().getFirst().itemId()).isEqualTo(item.id());
        assertThat(itemService.setFavoriteStatus(item.id(), 1).favoriteStatus()).isEqualTo(1);
        assertThat(favoriteRepository.countByItemId(item.id())).isEqualTo(1);
        assertThat(itemService.list(null, null, null, 1, null, null, 1, 20)).hasSize(1);
        assertThat(itemService.setFavoriteStatus(item.id(), 0).favoriteStatus()).isZero();
        assertThat(favoriteRepository.countByItemId(item.id())).isZero();
    }

    private SyndFeed feed() {
        SyndContentImpl description = new SyndContentImpl();
        description.setValue("A useful article summary");
        SyndEntryImpl entry = new SyndEntryImpl();
        entry.setUri("article-guid-1");
        entry.setTitle("Useful article");
        entry.setLink("https://example.com/articles/1");
        entry.setAuthor("OpenRadar");
        entry.setPublishedDate(Date.from(Instant.parse("2026-06-01T00:00:00Z")));
        entry.setDescription(description);

        SyndFeedImpl feed = new SyndFeedImpl();
        feed.setTitle("Example Feed");
        feed.setLink("https://example.com");
        feed.setDescription("Example description");
        feed.setEntries(List.of(entry));
        return feed;
    }
}

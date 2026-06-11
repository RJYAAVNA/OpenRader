package com.openradar.api.feed;

import com.openradar.api.feed.dto.FetchResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
public class RssFetchScheduler {
    private static final Logger log = LoggerFactory.getLogger(RssFetchScheduler.class);
    private final FeedSourceRepository sourceRepository;
    private final RssFetchService fetchService;

    public RssFetchScheduler(FeedSourceRepository sourceRepository, RssFetchService fetchService) {
        this.sourceRepository = sourceRepository;
        this.fetchService = fetchService;
    }

    @Scheduled(cron = "${openradar.rss.scheduler-cron:0 0/30 * * * ?}")
    public void fetchDueSources() {
        Instant now = Instant.now();
        for (FeedSource source : sourceRepository.findByStatusAndDeleted(1, 0)) {
            int interval = source.getFetchIntervalMinutes() == null ? 60 : source.getFetchIntervalMinutes();
            if (source.getLastFetchAt() != null && Duration.between(source.getLastFetchAt(), now).toMinutes() < interval) {
                continue;
            }
            try {
                FetchResult result = fetchService.fetchSource(source.getId());
                log.info("RSS fetch sourceId={}, url={}, insertedCount={}, errorMessage={}",
                        source.getId(), source.getUrl(), result.insertedCount(), result.errorMessage());
            } catch (Exception exception) {
                log.warn("RSS fetch sourceId={}, url={}, insertedCount=0, errorMessage={}",
                        source.getId(), source.getUrl(), exception.getMessage());
            }
        }
    }
}

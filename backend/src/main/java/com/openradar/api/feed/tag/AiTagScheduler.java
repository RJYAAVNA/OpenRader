package com.openradar.api.feed.tag;

import com.openradar.api.feed.tag.dto.BatchTagResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AiTagScheduler {
    private static final Logger log = LoggerFactory.getLogger(AiTagScheduler.class);
    private final FeedItemTagService service;

    public AiTagScheduler(FeedItemTagService service) {
        this.service = service;
    }

    @Scheduled(cron = "${openradar.ai.scheduler-cron:0 0/10 * * * ?}")
    public void tagRecentItems() {
        if (!service.isConfigured()) {
            log.debug("AI tagging scheduler skipped because AI is disabled or API key is missing");
            return;
        }
        BatchTagResult result = service.batchTagUntaggedItems(null);
        log.info("AI tagging batch total={}, success={}, failed={}, skipped={}", result.totalCount(),
                result.successCount(), result.failedCount(), result.skippedCount());
    }
}

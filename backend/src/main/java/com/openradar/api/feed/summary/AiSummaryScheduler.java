package com.openradar.api.feed.summary;

import com.openradar.api.feed.summary.dto.BatchSummaryResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AiSummaryScheduler {
    private static final Logger log = LoggerFactory.getLogger(AiSummaryScheduler.class);
    private final FeedItemAiSummaryService service;

    public AiSummaryScheduler(FeedItemAiSummaryService service) {
        this.service = service;
    }

    @Scheduled(cron = "${openradar.ai.scheduler-cron:0 0/10 * * * ?}")
    public void summarizeRecentItems() {
        if (!service.isConfigured()) return;
        BatchSummaryResult result = service.batchSummarize(null);
        log.info("AI summary batch total={}, success={}, failed={}, skipped={}", result.totalCount(),
                result.successCount(), result.failedCount(), result.skippedCount());
    }
}

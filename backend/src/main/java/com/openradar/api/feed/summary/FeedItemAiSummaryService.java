package com.openradar.api.feed.summary;

import com.openradar.api.feed.FeedItem;
import com.openradar.api.feed.FeedItemRepository;
import com.openradar.api.feed.summary.dto.AiSummaryRequest;
import com.openradar.api.feed.summary.dto.AiSummaryResult;
import com.openradar.api.feed.summary.dto.BatchSummaryResult;
import com.openradar.api.feed.summary.dto.FeedItemAiSummaryResponse;
import com.openradar.api.feed.tag.AiConfigurationException;
import com.openradar.api.feed.tag.AiProviderConfig;
import com.openradar.api.feed.tag.AiProviderConfigResolver;
import com.openradar.api.feed.tag.OpenRadarAiProperties;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class FeedItemAiSummaryService {
    private final FeedItemRepository itemRepository;
    private final FeedItemAiResultRepository resultRepository;
    private final FeedItemAiSummaryPersistenceService persistenceService;
    private final AiSummaryClient summaryClient;
    private final OpenRadarAiProperties properties;
    private final AiProviderConfigResolver configResolver;

    public FeedItemAiSummaryService(FeedItemRepository itemRepository, FeedItemAiResultRepository resultRepository,
                                    FeedItemAiSummaryPersistenceService persistenceService, AiSummaryClient summaryClient,
                                    OpenRadarAiProperties properties, AiProviderConfigResolver configResolver) {
        this.itemRepository = itemRepository;
        this.resultRepository = resultRepository;
        this.persistenceService = persistenceService;
        this.summaryClient = summaryClient;
        this.properties = properties;
        this.configResolver = configResolver;
    }

    public FeedItemAiSummaryResponse summarize(Long itemId, boolean force) {
        ensureConfigured();
        FeedItem item = persistenceService.loadItem(itemId);
        FeedItemAiResult existing = resultRepository.findByItemIdAndDeleted(itemId, 0).orElse(null);
        if (!force && existing != null && existing.getStatus() == FeedItemAiResult.SUCCESS) {
            return FeedItemAiSummaryResponse.from(existing);
        }
        persistenceService.markPending(item);
        try {
            AiSummaryResult result = summaryClient.generateSummary(toRequest(item));
            AiProviderConfig config = configResolver.resolve();
            return FeedItemAiSummaryResponse.from(persistenceService.saveSuccess(itemId, result.summary(),
                    config.provider() + ":" + config.model(), properties.promptVersion()));
        } catch (Exception exception) {
            persistenceService.markFailed(itemId, conciseMessage(exception));
            throw exception;
        }
    }

    public BatchSummaryResult batchSummarize(Integer requestedLimit) {
        ensureConfigured();
        int limit = requestedLimit == null ? properties.batchSize() : requestedLimit;
        if (limit < 1 || limit > 100) throw new IllegalArgumentException("limit must be between 1 and 100");
        List<FeedItem> items = itemRepository.findWithoutAiSummary(
                Instant.now().minus(30, ChronoUnit.DAYS), PageRequest.of(0, limit));
        int success = 0;
        int failed = 0;
        for (FeedItem item : items) {
            try {
                summarize(item.getId(), false);
                success++;
            } catch (Exception exception) {
                failed++;
            }
        }
        return new BatchSummaryResult(items.size(), success, failed, 0);
    }

    @Transactional(readOnly = true)
    public FeedItemAiSummaryResponse get(Long itemId) {
        itemRepository.findByIdAndDeleted(itemId, 0)
                .orElseThrow(() -> new NoSuchElementException("Feed item not found: " + itemId));
        return resultRepository.findByItemIdAndDeleted(itemId, 0).map(FeedItemAiSummaryResponse::from).orElse(null);
    }

    public boolean isConfigured() {
        return properties.enabled() && configResolver.hasApiKey();
    }

    private AiSummaryRequest toRequest(FeedItem item) {
        int max = Math.max(properties.maxInputChars(), 500);
        String title = safe(item.getTitle());
        String rawSummary = safe(item.getSummary());
        int remaining = Math.max(0, max - title.length() - rawSummary.length());
        return new AiSummaryRequest(title, item.getSource().getName(), rawSummary, limit(safe(item.getContent()), remaining));
    }

    private void ensureConfigured() {
        if (!properties.enabled()) throw new AiConfigurationException("AI summary is disabled");
        AiProviderConfig config = configResolver.resolve();
        if (config.apiKey() == null || config.apiKey().isBlank()) {
            throw new AiConfigurationException("AI API key is not configured");
        }
    }

    private String safe(String value) { return value == null ? "" : value; }
    private String limit(String value, int max) { return value.length() <= max ? value : value.substring(0, max); }
    private String conciseMessage(Exception exception) {
        return exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage();
    }
}

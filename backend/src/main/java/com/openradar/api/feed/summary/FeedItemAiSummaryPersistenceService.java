package com.openradar.api.feed.summary;

import com.openradar.api.feed.FeedItem;
import com.openradar.api.feed.FeedItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.NoSuchElementException;

@Service
public class FeedItemAiSummaryPersistenceService {
    private final FeedItemRepository itemRepository;
    private final FeedItemAiResultRepository resultRepository;

    public FeedItemAiSummaryPersistenceService(FeedItemRepository itemRepository, FeedItemAiResultRepository resultRepository) {
        this.itemRepository = itemRepository;
        this.resultRepository = resultRepository;
    }

    @Transactional(readOnly = true)
    public FeedItem loadItem(Long itemId) {
        return itemRepository.findByIdAndDeleted(itemId, 0)
                .orElseThrow(() -> new NoSuchElementException("Feed item not found: " + itemId));
    }

    @Transactional
    public FeedItemAiResult markPending(FeedItem item) {
        FeedItemAiResult result = resultRepository.findByItemIdAndDeleted(item.getId(), 0).orElseGet(FeedItemAiResult::new);
        initialize(result, item);
        result.setStatus(FeedItemAiResult.PENDING);
        result.setErrorMsg(null);
        return resultRepository.save(result);
    }

    @Transactional
    public FeedItemAiResult saveSuccess(Long itemId, String summary, String modelName, String promptVersion) {
        FeedItem item = loadItem(itemId);
        FeedItemAiResult result = resultRepository.findByItemIdAndDeleted(itemId, 0).orElseGet(FeedItemAiResult::new);
        initialize(result, item);
        result.setSummary(summary);
        result.setModelName(modelName);
        result.setPromptVersion(promptVersion);
        result.setStatus(FeedItemAiResult.SUCCESS);
        result.setErrorMsg(null);
        result.setProcessedAt(Instant.now());
        return resultRepository.save(result);
    }

    @Transactional
    public void markFailed(Long itemId, String errorMessage) {
        FeedItem item = loadItem(itemId);
        FeedItemAiResult result = resultRepository.findByItemIdAndDeleted(itemId, 0).orElseGet(FeedItemAiResult::new);
        initialize(result, item);
        result.setStatus(FeedItemAiResult.FAILED);
        result.setErrorMsg(limit(errorMessage, 1024));
        result.setProcessedAt(Instant.now());
        resultRepository.save(result);
    }

    private void initialize(FeedItemAiResult result, FeedItem item) {
        result.setItem(item);
        result.setUserId(item.getUserId());
    }

    private String limit(String value, int max) {
        if (value == null) return null;
        return value.length() <= max ? value : value.substring(0, max);
    }
}

package com.openradar.api.feed.tag;

import com.openradar.api.feed.FeedItem;
import com.openradar.api.feed.FeedItemRepository;
import com.openradar.api.feed.tag.dto.AiTagResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
public class FeedItemTagPersistenceService {
    private final FeedItemRepository itemRepository;
    private final FeedItemTagRepository tagRepository;

    public FeedItemTagPersistenceService(FeedItemRepository itemRepository, FeedItemTagRepository tagRepository) {
        this.itemRepository = itemRepository;
        this.tagRepository = tagRepository;
    }

    @Transactional(readOnly = true)
    public FeedItem loadItem(Long itemId) {
        return itemRepository.findByIdAndDeleted(itemId, 0)
                .orElseThrow(() -> new NoSuchElementException("Feed item not found: " + itemId));
    }

    @Transactional
    public FeedItemTag markPending(FeedItem item) {
        FeedItemTag tag = tagRepository.findByItemIdAndDeleted(item.getId(), 0).orElseGet(FeedItemTag::new);
        initialize(tag, item);
        tag.setTagStatus(FeedItemTag.PENDING);
        tag.setErrorMsg(null);
        return tagRepository.save(tag);
    }

    @Transactional
    public FeedItemTag saveSuccess(Long itemId, AiTagResult result, String model, String promptVersion) {
        FeedItem item = loadItem(itemId);
        FeedItemTag tag = tagRepository.findByItemIdAndDeleted(itemId, 0).orElseGet(FeedItemTag::new);
        initialize(tag, item);
        tag.setTopicTags(result.topicTags());
        tag.setDomainTags(result.domainTags());
        tag.setIntentTags(result.intentTags());
        tag.setEntities(result.entities());
        tag.setImportanceScore(result.importanceScore());
        tag.setQualityScore(result.qualityScore());
        tag.setTagReason(result.tagReason());
        tag.setModelName(model);
        tag.setPromptVersion(promptVersion);
        tag.setTagStatus(FeedItemTag.SUCCESS);
        tag.setErrorMsg(null);
        item.setCategory(result.category());
        item.setCategoryConfidence(result.categoryConfidence());
        itemRepository.save(item);
        return tagRepository.save(tag);
    }

    @Transactional
    public void markFailed(Long itemId, String errorMessage) {
        FeedItem item = loadItem(itemId);
        FeedItemTag tag = tagRepository.findByItemIdAndDeleted(itemId, 0).orElseGet(FeedItemTag::new);
        initialize(tag, item);
        tag.setTagStatus(FeedItemTag.FAILED);
        tag.setErrorMsg(limit(errorMessage, 1024));
        tagRepository.save(tag);
    }

    private void initialize(FeedItemTag tag, FeedItem item) {
        tag.setItem(item);
        tag.setSource(item.getSource());
        tag.setUserId(item.getUserId());
    }

    private String limit(String value, int max) {
        if (value == null) return null;
        return value.length() <= max ? value : value.substring(0, max);
    }
}

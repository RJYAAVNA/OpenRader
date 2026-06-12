package com.openradar.api.feed.tag;

import com.openradar.api.feed.FeedItem;
import com.openradar.api.feed.FeedItemRepository;
import com.openradar.api.feed.tag.dto.AiTagRequest;
import com.openradar.api.feed.tag.dto.AiTagResult;
import com.openradar.api.feed.tag.dto.BatchTagResult;
import com.openradar.api.feed.tag.dto.FeedItemTagResponse;
import com.openradar.api.feed.tag.dto.TagCount;
import com.openradar.api.feed.tag.dto.TagStatsResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FeedItemTagService {
    private final FeedItemRepository itemRepository;
    private final FeedItemTagRepository tagRepository;
    private final FeedItemTagPersistenceService persistenceService;
    private final AiTagClient aiTagClient;
    private final OpenRadarAiProperties properties;
    private final AiProviderConfigResolver configResolver;

    public FeedItemTagService(FeedItemRepository itemRepository, FeedItemTagRepository tagRepository,
                              FeedItemTagPersistenceService persistenceService, AiTagClient aiTagClient,
                              OpenRadarAiProperties properties, AiProviderConfigResolver configResolver) {
        this.itemRepository = itemRepository;
        this.tagRepository = tagRepository;
        this.persistenceService = persistenceService;
        this.aiTagClient = aiTagClient;
        this.properties = properties;
        this.configResolver = configResolver;
    }

    public FeedItemTagResponse tagSingleItem(Long itemId, boolean force) {
        ensureConfigured();
        FeedItem item = persistenceService.loadItem(itemId);
        FeedItemTag existing = tagRepository.findByItemIdAndDeleted(itemId, 0).orElse(null);
        if (!force && existing != null && existing.getTagStatus() == FeedItemTag.SUCCESS) {
            return FeedItemTagResponse.from(existing);
        }
        persistenceService.markPending(item);
        try {
            AiTagResult result = aiTagClient.generateTags(toRequest(item));
            AiProviderConfig config = configResolver.resolve();
            return FeedItemTagResponse.from(persistenceService.saveSuccess(itemId, result,
                    config.provider() + ":" + config.model(), properties.promptVersion()));
        } catch (Exception exception) {
            persistenceService.markFailed(itemId, conciseMessage(exception));
            throw exception;
        }
    }

    public BatchTagResult batchTagUntaggedItems(Integer requestedLimit) {
        ensureConfigured();
        int limit = requestedLimit == null ? properties.batchSize() : requestedLimit;
        if (limit < 1 || limit > 100) throw new IllegalArgumentException("limit must be between 1 and 100");
        List<FeedItem> items = itemRepository.findUntaggedRecent(Instant.now().minus(30, ChronoUnit.DAYS), PageRequest.of(0, limit));
        int success = 0;
        int failed = 0;
        for (FeedItem item : items) {
            try {
                tagSingleItem(item.getId(), false);
                success++;
            } catch (Exception exception) {
                failed++;
            }
        }
        return new BatchTagResult(items.size(), success, failed, 0);
    }

    @Transactional(readOnly = true)
    public FeedItemTagResponse getTag(Long itemId) {
        itemRepository.findByIdAndDeleted(itemId, 0)
                .orElseThrow(() -> new NoSuchElementException("Feed item not found: " + itemId));
        return tagRepository.findByItemIdAndDeleted(itemId, 0).map(FeedItemTagResponse::from).orElse(null);
    }

    @Transactional(readOnly = true)
    public TagStatsResponse stats() {
        List<FeedItemTag> tags = tagRepository.findByTagStatusAndDeleted(FeedItemTag.SUCCESS, 0);
        return new TagStatsResponse(count(tags, FeedItemTag::getTopicTags), count(tags, FeedItemTag::getDomainTags),
                count(tags, FeedItemTag::getIntentTags));
    }

    public boolean isConfigured() {
        return properties.enabled() && configResolver.hasApiKey();
    }

    private AiTagRequest toRequest(FeedItem item) {
        int max = Math.max(properties.maxInputChars(), 500);
        String title = safe(item.getTitle());
        String summary = safe(item.getSummary());
        int remaining = Math.max(0, max - title.length() - summary.length());
        String content = limit(safe(item.getContent()), remaining);
        return new AiTagRequest(title, summary, content, item.getSource().getName(), item.getSource().getUrl(), item.getPublishedAt());
    }

    private List<TagCount> count(List<FeedItemTag> tags, Function<FeedItemTag, List<String>> getter) {
        Map<String, Long> counts = tags.stream().flatMap(tag -> getter.apply(tag).stream())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        return counts.entrySet().stream().map(entry -> new TagCount(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingLong(TagCount::count).reversed().thenComparing(TagCount::tag)).toList();
    }

    private void ensureConfigured() {
        if (!properties.enabled()) throw new AiConfigurationException("AI tagging is disabled");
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

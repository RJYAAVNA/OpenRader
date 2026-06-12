package com.openradar.api.feed;

import com.openradar.api.feed.dto.FeedItemResponse;
import com.openradar.api.feed.tag.FeedItemTagRepository;
import com.openradar.api.feed.tag.dto.FeedItemTagSummary;
import com.openradar.api.feed.summary.FeedItemAiResultRepository;
import com.openradar.api.feed.summary.dto.FeedItemAiSummary;
import com.openradar.api.feed.favorite.FeedItemFavoriteService;
import com.openradar.api.feed.history.FeedItemHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FeedItemService {
    private final FeedItemRepository repository;
    private final FeedItemTagRepository tagRepository;
    private final FeedItemAiResultRepository aiResultRepository;
    private final FeedItemFavoriteService favoriteService;
    private final FeedItemHistoryService historyService;

    public FeedItemService(FeedItemRepository repository, FeedItemTagRepository tagRepository,
                           FeedItemAiResultRepository aiResultRepository, FeedItemFavoriteService favoriteService,
                           FeedItemHistoryService historyService) {
        this.repository = repository;
        this.tagRepository = tagRepository;
        this.aiResultRepository = aiResultRepository;
        this.favoriteService = favoriteService;
        this.historyService = historyService;
    }

    @Transactional(readOnly = true)
    public Page<FeedItemResponse> list(Long sourceId, String keyword, Integer readStatus, Integer favoriteStatus,
                                      Instant startTime, Instant endTime, int pageNo, int pageSize) {
        return list(sourceId, keyword, readStatus, favoriteStatus, startTime, endTime, null, null, null, null,
                null, null, null, null, pageNo, pageSize);
    }

    @Transactional(readOnly = true)
    public Page<FeedItemResponse> list(Long sourceId, String keyword, Integer readStatus, Integer favoriteStatus,
                                      Instant startTime, Instant endTime, String topicTag, String domainTag,
                                      String intentTag, String entity, Integer minImportanceScore,
                                      Integer minQualityScore, Integer tagStatus, String category, int pageNo, int pageSize) {
        Specification<FeedItem> spec = (root, query, cb) -> cb.equal(root.get("deleted"), 0);
        if (sourceId != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("source").get("id"), sourceId));
        if (hasText(keyword)) {
            String like = "%" + keyword.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("title")), like));
        }
        if (readStatus != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("readStatus"), binary(readStatus, "readStatus")));
        if (favoriteStatus != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("favoriteStatus"), binary(favoriteStatus, "favoriteStatus")));
        if (hasText(category)) spec = spec.and((root, query, cb) -> cb.equal(root.get("category"), category.trim()));
        if (startTime != null) spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("publishedAt"), startTime));
        if (endTime != null) spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("publishedAt"), endTime));

        int safePage = Math.max(pageNo, 1) - 1;
        int safeSize = Math.min(Math.max(pageSize, 1), 200);
        PageRequest pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Order.desc("publishedAt"), Sort.Order.desc("id")));
        Set<Long> matchingIds = matchingTagItemIds(topicTag, domainTag, intentTag, entity, minImportanceScore, minQualityScore, tagStatus);
        if (matchingIds != null) {
            if (matchingIds.isEmpty()) return Page.empty(pageable);
            spec = spec.and((root, query, cb) -> root.get("id").in(matchingIds));
        }

        Page<FeedItem> page = repository.findAll(spec, pageable);
        Map<Long, FeedItemTagSummary> summaries = summaries(page.getContent());
        Map<Long, FeedItemAiSummary> aiSummaries = aiSummaries(page.getContent());
        List<FeedItemResponse> responses = page.getContent().stream()
                .map(item -> FeedItemResponse.from(item, summaries.get(item.getId()), aiSummaries.get(item.getId()))).toList();
        return new PageImpl<>(responses, pageable, page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public FeedItemResponse detail(Long id) {
        FeedItem item = getEntity(id);
        return response(item);
    }

    @Transactional
    public FeedItemResponse setReadStatus(Long id, int status) {
        FeedItem item = getEntity(id);
        int safeStatus = binary(status, "readStatus");
        if (safeStatus == 1) historyService.recordRead(item);
        item.setReadStatus(safeStatus);
        return response(repository.save(item));
    }

    @Transactional
    public FeedItemResponse setFavoriteStatus(Long id, int status) {
        FeedItem item = getEntity(id);
        int safeStatus = binary(status, "favoriteStatus");
        if (safeStatus == 1) favoriteService.favorite(item);
        else favoriteService.unfavorite(item);
        item.setFavoriteStatus(safeStatus);
        return response(repository.save(item));
    }

    private FeedItemResponse response(FeedItem item) {
        return FeedItemResponse.from(item, summaries(List.of(item)).get(item.getId()), aiSummaries(List.of(item)).get(item.getId()));
    }

    private FeedItem getEntity(Long id) {
        return repository.findByIdAndDeleted(id, 0)
                .orElseThrow(() -> new NoSuchElementException("Feed item not found: " + id));
    }

    private Map<Long, FeedItemTagSummary> summaries(List<FeedItem> items) {
        if (items.isEmpty()) return Map.of();
        Map<Long, FeedItemTagSummary> result = new HashMap<>();
        tagRepository.findByItemIdInAndDeleted(items.stream().map(FeedItem::getId).toList(), 0)
                .forEach(tag -> result.put(tag.getItem().getId(), FeedItemTagSummary.from(tag)));
        return result;
    }

    private Map<Long, FeedItemAiSummary> aiSummaries(List<FeedItem> items) {
        if (items.isEmpty()) return Map.of();
        Map<Long, FeedItemAiSummary> result = new HashMap<>();
        aiResultRepository.findByItemIdInAndDeleted(items.stream().map(FeedItem::getId).toList(), 0)
                .forEach(aiResult -> result.put(aiResult.getItem().getId(), FeedItemAiSummary.from(aiResult)));
        return result;
    }

    private Set<Long> matchingTagItemIds(String topicTag, String domainTag, String intentTag, String entity,
                                         Integer minImportanceScore, Integer minQualityScore, Integer tagStatus) {
        boolean filtering = hasText(topicTag) || hasText(domainTag) || hasText(intentTag) || hasText(entity)
                || minImportanceScore != null || minQualityScore != null || tagStatus != null;
        if (!filtering) return null;
        if (minImportanceScore != null) score(minImportanceScore, "minImportanceScore");
        if (minQualityScore != null) score(minQualityScore, "minQualityScore");
        if (tagStatus != null && (tagStatus < 0 || tagStatus > 2)) throw new IllegalArgumentException("tagStatus must be 0, 1 or 2");
        return tagRepository.findAll().stream()
                .filter(tag -> tag.getDeleted() == 0)
                .filter(tag -> !hasText(topicTag) || contains(tag.getTopicTags(), topicTag))
                .filter(tag -> !hasText(domainTag) || contains(tag.getDomainTags(), domainTag))
                .filter(tag -> !hasText(intentTag) || contains(tag.getIntentTags(), intentTag))
                .filter(tag -> !hasText(entity) || contains(tag.getEntities(), entity))
                .filter(tag -> minImportanceScore == null || tag.getImportanceScore() != null && tag.getImportanceScore() >= minImportanceScore)
                .filter(tag -> minQualityScore == null || tag.getQualityScore() != null && tag.getQualityScore() >= minQualityScore)
                .filter(tag -> tagStatus == null || tag.getTagStatus() == tagStatus)
                .map(tag -> tag.getItem().getId())
                .collect(Collectors.toCollection(HashSet::new));
    }

    private boolean contains(List<String> values, String expected) {
        return values != null && values.stream().anyMatch(value -> value.equalsIgnoreCase(expected.trim()));
    }

    private boolean hasText(String value) { return value != null && !value.isBlank(); }
    private int binary(int value, String field) {
        if (value != 0 && value != 1) throw new IllegalArgumentException(field + " must be 0 or 1");
        return value;
    }
    private void score(int value, String field) {
        if (value < 1 || value > 5) throw new IllegalArgumentException(field + " must be between 1 and 5");
    }
}

package com.openradar.api.feed;

import com.openradar.api.feed.dto.FeedItemResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.NoSuchElementException;

@Service
public class FeedItemService {
    private final FeedItemRepository repository;

    public FeedItemService(FeedItemRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<FeedItemResponse> list(Long sourceId, String keyword, Integer readStatus, Integer favoriteStatus,
                                       Instant startTime, Instant endTime, int pageNo, int pageSize) {
        Specification<FeedItem> spec = (root, query, cb) -> cb.equal(root.get("deleted"), 0);
        if (sourceId != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("source").get("id"), sourceId));
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("title")), like));
        }
        if (readStatus != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("readStatus"), binary(readStatus, "readStatus")));
        if (favoriteStatus != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("favoriteStatus"), binary(favoriteStatus, "favoriteStatus")));
        if (startTime != null) spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("publishedAt"), startTime));
        if (endTime != null) spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("publishedAt"), endTime));
        int safePage = Math.max(pageNo, 1) - 1;
        int safeSize = Math.min(Math.max(pageSize, 1), 200);
        PageRequest pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Order.desc("publishedAt"), Sort.Order.desc("id")));
        return repository.findAll(spec, pageable).map(FeedItemResponse::from);
    }

    @Transactional(readOnly = true)
    public FeedItemResponse detail(Long id) {
        return FeedItemResponse.from(getEntity(id));
    }

    @Transactional
    public FeedItemResponse setReadStatus(Long id, int status) {
        FeedItem item = getEntity(id);
        item.setReadStatus(status);
        return FeedItemResponse.from(repository.save(item));
    }

    @Transactional
    public FeedItemResponse setFavoriteStatus(Long id, int status) {
        FeedItem item = getEntity(id);
        item.setFavoriteStatus(status);
        return FeedItemResponse.from(repository.save(item));
    }

    private FeedItem getEntity(Long id) {
        return repository.findByIdAndDeleted(id, 0)
                .orElseThrow(() -> new NoSuchElementException("文章不存在: " + id));
    }

    private int binary(int value, String field) {
        if (value != 0 && value != 1) throw new IllegalArgumentException(field + " 只能是 0 或 1");
        return value;
    }
}

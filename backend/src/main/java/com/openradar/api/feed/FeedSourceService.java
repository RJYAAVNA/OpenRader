package com.openradar.api.feed;

import com.openradar.api.feed.dto.FeedSourceCreateRequest;
import com.openradar.api.feed.dto.FeedSourceResponse;
import com.openradar.api.feed.dto.FeedSourceUpdateRequest;
import com.rometools.rome.feed.synd.SyndFeed;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class FeedSourceService {
    private final FeedSourceRepository repository;
    private final RssFeedClient feedClient;

    public FeedSourceService(FeedSourceRepository repository, RssFeedClient feedClient) {
        this.repository = repository;
        this.feedClient = feedClient;
    }

    @Transactional
    public FeedSourceResponse create(FeedSourceCreateRequest request) {
        String url = normalizedUrl(request.url());
        if (repository.existsByUrlAndDeleted(url, 0)) {
            throw new IllegalArgumentException("该 RSS 地址已存在");
        }
        SyndFeed feed = feedClient.fetch(url);
        FeedSource source = new FeedSource();
        source.setName(limit(firstNonBlank(request.name(), feed.getTitle(), url), 128));
        source.setUrl(url);
        source.setSiteUrl(limit(feed.getLink(), 1024));
        source.setDescription(limit(feed.getDescription(), 512));
        source.setCategory(limit(request.category(), 64));
        source.setFetchIntervalMinutes(validInterval(request.fetchIntervalMinutes()));
        return FeedSourceResponse.from(repository.save(source));
    }

    @Transactional
    public FeedSourceResponse update(Long id, FeedSourceUpdateRequest request) {
        FeedSource source = getEntity(id);
        if (request.url() != null && !request.url().isBlank() && !request.url().trim().equals(source.getUrl())) {
            String url = normalizedUrl(request.url());
            if (repository.existsByUrlAndDeleted(url, 0)) {
                throw new IllegalArgumentException("该 RSS 地址已存在");
            }
            SyndFeed feed = feedClient.fetch(url);
            source.setUrl(url);
            source.setSiteUrl(limit(feed.getLink(), 1024));
            source.setDescription(limit(feed.getDescription(), 512));
        }
        if (request.name() != null) source.setName(limit(requireText(request.name(), "名称不能为空"), 128));
        if (request.category() != null) source.setCategory(limit(request.category(), 64));
        if (request.status() != null) source.setStatus(binary(request.status(), "status"));
        if (request.fetchIntervalMinutes() != null) source.setFetchIntervalMinutes(validInterval(request.fetchIntervalMinutes()));
        return FeedSourceResponse.from(repository.save(source));
    }

    @Transactional
    public void delete(Long id) {
        FeedSource source = getEntity(id);
        source.setDeleted(1);
        repository.save(source);
    }

    @Transactional(readOnly = true)
    public List<FeedSourceResponse> list(Integer status, String keyword, String category) {
        Specification<FeedSource> spec = (root, query, cb) -> cb.equal(root.get("deleted"), 0);
        if (status != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), binary(status, "status")));
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("name")), like),
                    cb.like(cb.lower(root.get("url")), like)));
        }
        if (category != null && !category.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("category"), category.trim()));
        }
        return repository.findAll(spec).stream().map(FeedSourceResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public FeedSource getEntity(Long id) {
        return repository.findByIdAndDeleted(id, 0)
                .orElseThrow(() -> new NoSuchElementException("RSS 源不存在: " + id));
    }

    private String normalizedUrl(String url) {
        return feedClient.validateUrl(url).toString();
    }

    private int binary(int value, String field) {
        if (value != 0 && value != 1) throw new IllegalArgumentException(field + " 只能是 0 或 1");
        return value;
    }

    private Integer validInterval(Integer value) {
        if (value != null && value < 1) throw new IllegalArgumentException("抓取间隔必须大于 0 分钟");
        return value;
    }

    private String requireText(String value, String message) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(message);
        return value.trim();
    }

    private String firstNonBlank(String... values) {
        for (String value : values) if (value != null && !value.isBlank()) return value.trim();
        return "未命名 RSS 源";
    }

    private String limit(String value, int max) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.length() <= max ? trimmed : trimmed.substring(0, max);
    }
}

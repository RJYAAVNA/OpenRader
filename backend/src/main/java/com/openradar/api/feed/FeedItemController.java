package com.openradar.api.feed;

import com.openradar.api.feed.dto.FeedItemResponse;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/feed-items")
public class FeedItemController {
    private final FeedItemService service;

    public FeedItemController(FeedItemService service) {
        this.service = service;
    }

    @GetMapping
    public Page<FeedItemResponse> list(
            @RequestParam(required = false) Long sourceId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer readStatus,
            @RequestParam(required = false) Integer favoriteStatus,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endTime,
            @RequestParam(required = false) String topicTag,
            @RequestParam(required = false) String domainTag,
            @RequestParam(required = false) String intentTag,
            @RequestParam(required = false) String entity,
            @RequestParam(required = false) Integer minImportanceScore,
            @RequestParam(required = false) Integer minQualityScore,
            @RequestParam(required = false) Integer tagStatus,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "20") int pageSize) {
        return service.list(sourceId, keyword, readStatus, favoriteStatus, startTime, endTime, topicTag, domainTag,
                intentTag, entity, minImportanceScore, minQualityScore, tagStatus, category, pageNo, pageSize);
    }

    @GetMapping("/{id}")
    public FeedItemResponse detail(@PathVariable Long id) { return service.detail(id); }

    @PostMapping("/{id}/read")
    public FeedItemResponse read(@PathVariable Long id) { return service.setReadStatus(id, 1); }

    @PostMapping("/{id}/unread")
    public FeedItemResponse unread(@PathVariable Long id) { return service.setReadStatus(id, 0); }

    @PostMapping("/{id}/favorite")
    public FeedItemResponse favorite(@PathVariable Long id) { return service.setFavoriteStatus(id, 1); }

    @PostMapping("/{id}/unfavorite")
    public FeedItemResponse unfavorite(@PathVariable Long id) { return service.setFavoriteStatus(id, 0); }
}

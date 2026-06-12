package com.openradar.api.feed.tag;

import com.openradar.api.feed.tag.dto.BatchTagRequest;
import com.openradar.api.feed.tag.dto.BatchTagResult;
import com.openradar.api.feed.tag.dto.FeedItemTagResponse;
import com.openradar.api.feed.tag.dto.TagStatsResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/feed-items")
public class FeedItemTagController {
    private final FeedItemTagService service;

    public FeedItemTagController(FeedItemTagService service) {
        this.service = service;
    }

    @PostMapping("/{id}/tag")
    public FeedItemTagResponse tag(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean force) {
        return service.tagSingleItem(id, force);
    }

    @GetMapping("/{id}/tag")
    public FeedItemTagResponse tag(@PathVariable Long id) {
        return service.getTag(id);
    }

    @PostMapping("/tags/batch")
    public BatchTagResult batch(@RequestBody(required = false) BatchTagRequest request) {
        return service.batchTagUntaggedItems(request == null ? null : request.limit());
    }

    @GetMapping("/tags/stats")
    public TagStatsResponse stats() {
        return service.stats();
    }
}

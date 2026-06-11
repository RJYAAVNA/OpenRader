package com.openradar.api.feed;

import com.openradar.api.feed.dto.FeedSourceCreateRequest;
import com.openradar.api.feed.dto.FeedSourceResponse;
import com.openradar.api.feed.dto.FeedSourceUpdateRequest;
import com.openradar.api.feed.dto.FetchResult;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/feed-sources")
public class FeedSourceController {
    private final FeedSourceService sourceService;
    private final RssFetchService fetchService;

    public FeedSourceController(FeedSourceService sourceService, RssFetchService fetchService) {
        this.sourceService = sourceService;
        this.fetchService = fetchService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FeedSourceResponse create(@Valid @RequestBody FeedSourceCreateRequest request) {
        return sourceService.create(request);
    }

    @PutMapping("/{id}")
    public FeedSourceResponse update(@PathVariable Long id, @Valid @RequestBody FeedSourceUpdateRequest request) {
        return sourceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        sourceService.delete(id);
    }

    @GetMapping
    public List<FeedSourceResponse> list(@RequestParam(required = false) Integer status,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) String category) {
        return sourceService.list(status, keyword, category);
    }

    @PostMapping("/{id}/fetch")
    public FetchResult fetch(@PathVariable Long id) {
        return fetchService.fetchSource(id);
    }
}

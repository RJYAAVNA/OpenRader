package com.openradar.api.content;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ContentController {
    private final ContentRepository contentRepository;
    private final RssFetchService rssFetchService;

    public ContentController(ContentRepository contentRepository, RssFetchService rssFetchService) {
        this.contentRepository = contentRepository;
        this.rssFetchService = rssFetchService;
    }

    @GetMapping("/contents")
    @Transactional(readOnly = true)
    public Page<ContentResponse> contents(
            @RequestParam(required = false) ContentCategory category,
            @RequestParam(required = false) Long sourceId,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        String query = q == null || q.isBlank() ? null : q.trim();
        return contentRepository.search(category, sourceId, query, PageRequest.of(Math.max(page, 0), safeSize))
                .map(ContentResponse::from);
    }

    @PostMapping("/crawler/fetch")
    public RssFetchResult fetchAll() {
        return rssFetchService.fetchAllEnabled();
    }
}

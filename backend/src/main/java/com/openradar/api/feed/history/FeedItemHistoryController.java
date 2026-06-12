package com.openradar.api.feed.history;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/history")
public class FeedItemHistoryController {
    private final FeedItemHistoryService service;

    public FeedItemHistoryController(FeedItemHistoryService service) {
        this.service = service;
    }

    @GetMapping
    public Page<ReadHistoryResponse> list(@RequestParam(defaultValue = "1") int pageNo,
                                          @RequestParam(defaultValue = "20") int pageSize) {
        return service.history(pageNo, pageSize);
    }
}

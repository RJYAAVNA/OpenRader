package com.openradar.api.feed.summary;

import com.openradar.api.feed.summary.dto.BatchSummaryRequest;
import com.openradar.api.feed.summary.dto.BatchSummaryResult;
import com.openradar.api.feed.summary.dto.FeedItemAiSummaryResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/feed-items")
public class FeedItemAiSummaryController {
    private final FeedItemAiSummaryService service;

    public FeedItemAiSummaryController(FeedItemAiSummaryService service) {
        this.service = service;
    }

    @PostMapping("/{id}/summary")
    public FeedItemAiSummaryResponse summarize(@PathVariable Long id,
                                               @RequestParam(defaultValue = "false") boolean force) {
        return service.summarize(id, force);
    }

    @GetMapping("/{id}/summary")
    public FeedItemAiSummaryResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping("/summaries/batch")
    public BatchSummaryResult batch(@RequestBody(required = false) BatchSummaryRequest request) {
        return service.batchSummarize(request == null ? null : request.limit());
    }
}

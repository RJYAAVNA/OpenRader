package com.openradar.api.feed.history;

import com.openradar.api.feed.FeedItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedItemHistoryService {
    private final FeedItemBehaviorRepository repository;

    public FeedItemHistoryService(FeedItemBehaviorRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void recordRead(FeedItem item) {
        FeedItemBehavior behavior = new FeedItemBehavior();
        behavior.setItem(item);
        behavior.setUserId(item.getUserId());
        behavior.setBehaviorType(FeedItemBehavior.READ);
        repository.save(behavior);
    }

    @Transactional(readOnly = true)
    public Page<ReadHistoryResponse> history(int pageNo, int pageSize) {
        int safePage = Math.max(pageNo, 1) - 1;
        int safeSize = Math.min(Math.max(pageSize, 1), 200);
        return repository.findByBehaviorTypeOrderByCreatedAtDesc(FeedItemBehavior.READ, PageRequest.of(safePage, safeSize))
                .map(ReadHistoryResponse::from);
    }
}

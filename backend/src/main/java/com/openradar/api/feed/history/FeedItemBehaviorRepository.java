package com.openradar.api.feed.history;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedItemBehaviorRepository extends JpaRepository<FeedItemBehavior, Long> {
    Page<FeedItemBehavior> findByBehaviorTypeOrderByCreatedAtDesc(String behaviorType, Pageable pageable);
    long countByItemIdAndBehaviorType(Long itemId, String behaviorType);
}

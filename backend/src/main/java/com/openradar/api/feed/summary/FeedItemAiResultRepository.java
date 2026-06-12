package com.openradar.api.feed.summary;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface FeedItemAiResultRepository extends JpaRepository<FeedItemAiResult, Long> {
    Optional<FeedItemAiResult> findByItemIdAndDeleted(Long itemId, int deleted);
    List<FeedItemAiResult> findByItemIdInAndDeleted(Collection<Long> itemIds, int deleted);
}

package com.openradar.api.feed;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface FeedItemRepository extends JpaRepository<FeedItem, Long>, JpaSpecificationExecutor<FeedItem> {
    List<FeedItem> findBySourceIdAndRawHashInAndDeleted(Long sourceId, Collection<String> rawHashes, int deleted);
    Optional<FeedItem> findByIdAndDeleted(Long id, int deleted);
}

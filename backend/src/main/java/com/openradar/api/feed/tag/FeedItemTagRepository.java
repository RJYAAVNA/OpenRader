package com.openradar.api.feed.tag;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface FeedItemTagRepository extends JpaRepository<FeedItemTag, Long> {
    Optional<FeedItemTag> findByItemIdAndDeleted(Long itemId, int deleted);
    List<FeedItemTag> findByItemIdInAndDeleted(Collection<Long> itemIds, int deleted);
    List<FeedItemTag> findByTagStatusAndDeleted(int tagStatus, int deleted);
}

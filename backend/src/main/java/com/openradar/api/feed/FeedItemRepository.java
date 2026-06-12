package com.openradar.api.feed;

import com.openradar.api.feed.tag.FeedItemTag;
import com.openradar.api.feed.summary.FeedItemAiResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface FeedItemRepository extends JpaRepository<FeedItem, Long>, JpaSpecificationExecutor<FeedItem> {
    @Override
    @EntityGraph(attributePaths = "source")
    Page<FeedItem> findAll(Specification<FeedItem> spec, Pageable pageable);

    List<FeedItem> findBySourceIdAndRawHashInAndDeleted(Long sourceId, Collection<String> rawHashes, int deleted);
    @EntityGraph(attributePaths = "source")
    Optional<FeedItem> findByIdAndDeleted(Long id, int deleted);

    @EntityGraph(attributePaths = "source")
    @Query("""
            select i from FeedItem i
            where i.deleted = 0 and i.publishedAt >= :since
              and not exists (select t.id from FeedItemTag t where t.item.id = i.id and t.deleted = 0)
            order by i.publishedAt desc, i.id desc
            """)
    List<FeedItem> findUntaggedRecent(@Param("since") Instant since, Pageable pageable);

    @EntityGraph(attributePaths = "source")
    @Query("""
            select i from FeedItem i
            where i.deleted = 0 and i.publishedAt >= :since
              and not exists (select r.id from FeedItemAiResult r where r.item.id = i.id and r.deleted = 0)
            order by i.publishedAt desc, i.id desc
            """)
    List<FeedItem> findWithoutAiSummary(@Param("since") Instant since, Pageable pageable);
}

package com.openradar.api.content;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ContentRepository extends JpaRepository<ContentItem, Long> {
    Optional<ContentItem> findByUrl(String url);

    boolean existsByUrl(String url);

    void deleteBySource(com.openradar.api.source.Source source);

    @Query("""
            select c from ContentItem c
            where (:category is null or c.category = :category)
              and (:sourceId is null or c.source.id = :sourceId)
              and (:query is null or lower(c.title) like lower(concat('%', :query, '%'))
                or lower(c.content) like lower(concat('%', :query, '%')))
            order by coalesce(c.publishTime, c.createdAt) desc
            """)
    Page<ContentItem> search(@Param("category") ContentCategory category, @Param("sourceId") Long sourceId, @Param("query") String query, Pageable pageable);

    @Query("""
            select c from ContentItem c
            where c.createdAt >= :since
            order by coalesce(c.publishTime, c.createdAt) desc
            """)
    List<ContentItem> findRecent(@Param("since") Instant since);

    List<ContentItem> findTop20ByOrderByCreatedAtDesc();
}

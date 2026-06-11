package com.openradar.api.feed;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface FeedSourceRepository extends JpaRepository<FeedSource, Long>, JpaSpecificationExecutor<FeedSource> {
    boolean existsByUrlAndDeleted(String url, int deleted);
    Optional<FeedSource> findByIdAndDeleted(Long id, int deleted);
    List<FeedSource> findByStatusAndDeleted(int status, int deleted);
}

package com.openradar.api.feed.favorite;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FeedItemFavoriteRepository extends JpaRepository<FeedItemFavorite, Long> {
    Optional<FeedItemFavorite> findByItemId(Long itemId);
    long countByItemId(Long itemId);
}

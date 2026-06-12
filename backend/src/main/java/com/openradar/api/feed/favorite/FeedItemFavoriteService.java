package com.openradar.api.feed.favorite;

import com.openradar.api.feed.FeedItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedItemFavoriteService {
    private final FeedItemFavoriteRepository repository;

    public FeedItemFavoriteService(FeedItemFavoriteRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void favorite(FeedItem item) {
        if (repository.findByItemId(item.getId()).isPresent()) return;
        FeedItemFavorite favorite = new FeedItemFavorite();
        favorite.setItem(item);
        favorite.setUserId(item.getUserId());
        repository.save(favorite);
    }

    @Transactional
    public void unfavorite(FeedItem item) {
        repository.findByItemId(item.getId()).ifPresent(repository::delete);
    }
}

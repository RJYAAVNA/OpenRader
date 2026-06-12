package com.openradar.api.feed.favorite;

import com.openradar.api.feed.FeedItemService;
import com.openradar.api.feed.dto.FeedItemResponse;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/favorites")
public class FeedItemFavoriteController {
    private final FeedItemService itemService;

    public FeedItemFavoriteController(FeedItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public Page<FeedItemResponse> list(@RequestParam(defaultValue = "1") int pageNo,
                                       @RequestParam(defaultValue = "20") int pageSize) {
        return itemService.list(null, null, null, 1, null, null, pageNo, pageSize);
    }
}

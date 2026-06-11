package com.openradar.api.feed;

import com.openradar.api.feed.dto.FetchResult;
import com.rometools.rome.feed.synd.SyndContent;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

@Service("feedRssFetchService")
public class RssFetchService {
    private final FeedSourceRepository sourceRepository;
    private final FeedItemRepository itemRepository;
    private final RssFeedClient feedClient;

    public RssFetchService(FeedSourceRepository sourceRepository, FeedItemRepository itemRepository, RssFeedClient feedClient) {
        this.sourceRepository = sourceRepository;
        this.itemRepository = itemRepository;
        this.feedClient = feedClient;
    }

    public FetchResult fetchByUrl(String url) {
        SyndFeed feed = feedClient.fetch(url);
        return FetchResult.success(null, feed.getEntries().size(), 0, 0);
    }

    @Transactional
    public FetchResult fetchSource(Long sourceId) {
        FeedSource source = sourceRepository.findByIdAndDeleted(sourceId, 0)
                .orElseThrow(() -> new NoSuchElementException("RSS 源不存在: " + sourceId));
        Instant now = Instant.now();
        source.setLastFetchAt(now);
        try {
            SyndFeed feed = feedClient.fetch(source.getUrl());
            List<FeedItem> candidates = feed.getEntries().stream().map(entry -> toItem(source, entry, now)).toList();
            Set<String> candidateHashes = new HashSet<>();
            for (FeedItem item : candidates) candidateHashes.add(item.getRawHash());
            Set<String> existingHashes = new HashSet<>();
            if (!candidateHashes.isEmpty()) {
                itemRepository.findBySourceIdAndRawHashInAndDeleted(sourceId, candidateHashes, 0)
                        .forEach(item -> existingHashes.add(item.getRawHash()));
            }
            List<FeedItem> insertions = new ArrayList<>();
            Set<String> seenThisFetch = new HashSet<>();
            for (FeedItem item : candidates) {
                if (!existingHashes.contains(item.getRawHash()) && seenThisFetch.add(item.getRawHash())) {
                    insertions.add(item);
                }
            }
            itemRepository.saveAll(insertions);
            source.setLastSuccessAt(now);
            source.setLastErrorMsg(null);
            sourceRepository.save(source);
            return FetchResult.success(sourceId, candidates.size(), insertions.size(), candidates.size() - insertions.size());
        } catch (Exception exception) {
            String message = limit(messageOf(exception), 1024);
            source.setLastErrorMsg(message);
            sourceRepository.save(source);
            return FetchResult.failure(sourceId, message);
        }
    }

    private FeedItem toItem(FeedSource source, SyndEntry entry, Instant fetchedAt) {
        String guid = limit(trim(entry.getUri()), 512);
        String link = limit(resolveLink(entry), 1024);
        String title = limit(firstNonBlank(entry.getTitle(), "(untitled)"), 512);
        Instant publishedAt = toInstant(entry.getPublishedDate() != null ? entry.getPublishedDate() : entry.getUpdatedDate());
        if (publishedAt == null) publishedAt = fetchedAt;

        FeedItem item = new FeedItem();
        item.setUserId(source.getUserId());
        item.setSource(source);
        item.setGuid(guid);
        item.setTitle(title);
        item.setLink(link);
        item.setAuthor(limit(entry.getAuthor(), 128));
        item.setSummary(value(entry.getDescription()));
        item.setContent(entry.getContents() == null ? item.getSummary() : entry.getContents().stream()
                .map(this::value).filter(this::hasText).findFirst().orElse(item.getSummary()));
        item.setPublishedAt(publishedAt);
        item.setFetchedAt(fetchedAt);
        item.setRawHash(hash(source.getId(), guid, link, title, publishedAt));
        return item;
    }

    private String resolveLink(SyndEntry entry) {
        if (hasText(entry.getLink())) return entry.getLink().trim();
        return entry.getLinks().stream().map(link -> link.getHref()).filter(this::hasText).findFirst().orElse(null);
    }

    private String hash(Long sourceId, String guid, String link, String title, Instant publishedAt) {
        String identity = hasText(guid) ? "guid:" + guid
                : hasText(link) ? "link:" + link
                : "weak:" + title + "|" + publishedAt;
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest((sourceId + "|" + identity).getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (Exception exception) {
            throw new IllegalStateException("无法生成文章去重标识", exception);
        }
    }

    private String value(SyndContent content) {
        return content == null ? null : content.getValue();
    }

    private Instant toInstant(Date date) {
        return date == null ? null : date.toInstant();
    }

    private String messageOf(Exception exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? exception.getClass().getSimpleName() : message;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String firstNonBlank(String first, String fallback) {
        return hasText(first) ? first.trim() : fallback;
    }

    private String limit(String value, int max) {
        if (value == null) return null;
        return value.length() <= max ? value : value.substring(0, max);
    }
}

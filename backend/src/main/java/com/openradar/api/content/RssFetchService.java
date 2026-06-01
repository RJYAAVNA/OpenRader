package com.openradar.api.content;

import com.openradar.api.source.Source;
import com.openradar.api.source.SourceRepository;
import com.rometools.rome.feed.synd.SyndContent;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class RssFetchService {
    private final SourceRepository sourceRepository;
    private final ContentRepository contentRepository;
    private final ContentClassifier classifier;

    public RssFetchService(SourceRepository sourceRepository, ContentRepository contentRepository, ContentClassifier classifier) {
        this.sourceRepository = sourceRepository;
        this.contentRepository = contentRepository;
        this.classifier = classifier;
    }

    @Transactional
    public RssFetchResult fetchAllEnabled() {
        RssFetchResult result = RssFetchResult.empty();
        for (Source source : sourceRepository.findByEnabledTrueOrderByNameAsc()) {
            result = result.plus(fetch(source));
        }
        return result;
    }

    @Transactional
    public RssFetchResult fetchSource(Long sourceId) {
        Source source = sourceRepository.findById(sourceId)
                .orElseThrow(() -> new NoSuchElementException("Source not found: " + sourceId));
        return fetch(source);
    }

    private RssFetchResult fetch(Source source) {
        int fetched = 0;
        int inserted = 0;
        int duplicate = 0;
        try (XmlReader reader = new XmlReader(URI.create(source.getUrl()).toURL())) {
            SyndFeed feed = new SyndFeedInput().build(reader);
            List<SyndEntry> entries = feed.getEntries();
            fetched = entries.size();
            for (SyndEntry entry : entries) {
                String url = resolveUrl(entry);
                if (url == null || url.isBlank() || contentRepository.existsByUrl(url)) {
                    duplicate++;
                    continue;
                }
                ContentItem item = toContentItem(source, entry, url);
                contentRepository.save(item);
                inserted++;
            }
            return new RssFetchResult(1, fetched, inserted, duplicate, 0);
        } catch (Exception exception) {
            return new RssFetchResult(1, fetched, inserted, duplicate, 1);
        }
    }

    private ContentItem toContentItem(Source source, SyndEntry entry, String url) {
        String body = cleanHtml(extractContent(entry));
        String title = entry.getTitle() == null || entry.getTitle().isBlank() ? "(untitled)" : cleanHtml(entry.getTitle());
        ContentItem item = new ContentItem();
        item.setSource(source);
        item.setTitle(limit(title, 512));
        item.setUrl(url);
        item.setAuthor(limit(entry.getAuthor(), 160));
        item.setPublishTime(toInstant(entry.getPublishedDate() != null ? entry.getPublishedDate() : entry.getUpdatedDate()));
        item.setContent(body);
        item.setSummary(classifier.summarize(body));
        item.setKeywords(classifier.keywords(title, body));
        item.setCategory(classifier.classify(title, body, source.getCategory()));
        item.setOpportunityType(classifier.opportunityType(title, body));
        item.setOpportunityReason(buildOpportunityReason(title, body));
        return item;
    }

    private String buildOpportunityReason(String title, String body) {
        String text = (title + " " + body).replaceAll("\\s+", " ").trim();
        if (text.length() > 140) {
            text = text.substring(0, 140) + "...";
        }
        return "该内容出现可行动信号：" + text;
    }

    private String resolveUrl(SyndEntry entry) {
        if (entry.getLink() != null && !entry.getLink().isBlank()) {
            return entry.getLink().trim();
        }
        if (!entry.getLinks().isEmpty()) {
            return entry.getLinks().getFirst().getHref();
        }
        return entry.getUri();
    }

    private String extractContent(SyndEntry entry) {
        if (entry.getContents() != null && !entry.getContents().isEmpty()) {
            return entry.getContents().stream()
                    .map(SyndContent::getValue)
                    .filter(value -> value != null && !value.isBlank())
                    .findFirst()
                    .orElse("");
        }
        if (entry.getDescription() != null) {
            return entry.getDescription().getValue();
        }
        return "";
    }

    private String cleanHtml(String html) {
        return html == null ? "" : Jsoup.parse(html).text().trim();
    }

    private Instant toInstant(Date date) {
        return date == null ? null : date.toInstant();
    }

    private String limit(String value, int max) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.length() <= max ? trimmed : trimmed.substring(0, max);
    }
}

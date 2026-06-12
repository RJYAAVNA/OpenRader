package com.openradar.api.feed;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "open_radar_feed_item")
public class FeedItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_id", nullable = false)
    private FeedSource source;
    @Column(length = 512)
    private String guid;
    @Column(nullable = false, length = 512)
    private String title;
    @Column(length = 1024)
    private String link;
    @Column(length = 128)
    private String author;
    @Column(columnDefinition = "text")
    private String summary;
    @Column(columnDefinition = "text")
    private String content;
    private Instant publishedAt;
    @Column(nullable = false)
    private Instant fetchedAt;
    @Column(length = 64)
    private String rawHash;
    @Column(length = 64)
    private String category;
    @Column(precision = 5, scale = 4)
    private java.math.BigDecimal categoryConfidence;
    @Column(nullable = false)
    private int readStatus;
    @Column(nullable = false)
    private int favoriteStatus;
    @Column(nullable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private Instant updatedAt;
    @Column(nullable = false)
    private int deleted;

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public FeedSource getSource() { return source; }
    public void setSource(FeedSource source) { this.source = source; }
    public String getGuid() { return guid; }
    public void setGuid(String guid) { this.guid = guid; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }
    public Instant getFetchedAt() { return fetchedAt; }
    public void setFetchedAt(Instant fetchedAt) { this.fetchedAt = fetchedAt; }
    public String getRawHash() { return rawHash; }
    public void setRawHash(String rawHash) { this.rawHash = rawHash; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public java.math.BigDecimal getCategoryConfidence() { return categoryConfidence; }
    public void setCategoryConfidence(java.math.BigDecimal categoryConfidence) { this.categoryConfidence = categoryConfidence; }
    public int getReadStatus() { return readStatus; }
    public void setReadStatus(int readStatus) { this.readStatus = readStatus; }
    public int getFavoriteStatus() { return favoriteStatus; }
    public void setFavoriteStatus(int favoriteStatus) { this.favoriteStatus = favoriteStatus; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public int getDeleted() { return deleted; }
    public void setDeleted(int deleted) { this.deleted = deleted; }
}

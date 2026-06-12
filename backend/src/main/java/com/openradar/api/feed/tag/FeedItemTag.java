package com.openradar.api.feed.tag;

import com.openradar.api.feed.FeedItem;
import com.openradar.api.feed.FeedSource;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "open_radar_feed_item_tag")
public class FeedItemTag {
    public static final int PENDING = 0;
    public static final int SUCCESS = 1;
    public static final int FAILED = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private FeedItem item;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_id", nullable = false)
    private FeedSource source;
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> topicTags = new ArrayList<>();
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> domainTags = new ArrayList<>();
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> intentTags = new ArrayList<>();
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> entities = new ArrayList<>();
    private Integer importanceScore;
    private Integer qualityScore;
    @Column(length = 1024)
    private String tagReason;
    @Column(length = 128)
    private String modelName;
    @Column(length = 32)
    private String promptVersion;
    @Column(nullable = false)
    private int tagStatus;
    @Column(length = 1024)
    private String errorMsg;
    @Column(nullable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private Instant updatedAt;
    @Column(nullable = false)
    private int deleted;

    @PrePersist void prePersist() { createdAt = Instant.now(); updatedAt = createdAt; }
    @PreUpdate void preUpdate() { updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public FeedItem getItem() { return item; }
    public void setItem(FeedItem item) { this.item = item; }
    public FeedSource getSource() { return source; }
    public void setSource(FeedSource source) { this.source = source; }
    public List<String> getTopicTags() { return topicTags; }
    public void setTopicTags(List<String> topicTags) { this.topicTags = topicTags; }
    public List<String> getDomainTags() { return domainTags; }
    public void setDomainTags(List<String> domainTags) { this.domainTags = domainTags; }
    public List<String> getIntentTags() { return intentTags; }
    public void setIntentTags(List<String> intentTags) { this.intentTags = intentTags; }
    public List<String> getEntities() { return entities; }
    public void setEntities(List<String> entities) { this.entities = entities; }
    public Integer getImportanceScore() { return importanceScore; }
    public void setImportanceScore(Integer importanceScore) { this.importanceScore = importanceScore; }
    public Integer getQualityScore() { return qualityScore; }
    public void setQualityScore(Integer qualityScore) { this.qualityScore = qualityScore; }
    public String getTagReason() { return tagReason; }
    public void setTagReason(String tagReason) { this.tagReason = tagReason; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public String getPromptVersion() { return promptVersion; }
    public void setPromptVersion(String promptVersion) { this.promptVersion = promptVersion; }
    public int getTagStatus() { return tagStatus; }
    public void setTagStatus(int tagStatus) { this.tagStatus = tagStatus; }
    public String getErrorMsg() { return errorMsg; }
    public void setErrorMsg(String errorMsg) { this.errorMsg = errorMsg; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public int getDeleted() { return deleted; }
}

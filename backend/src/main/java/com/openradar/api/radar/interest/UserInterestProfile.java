package com.openradar.api.radar.interest;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "open_radar_user_interest_profile")
public class UserInterestProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private Long userId;
    @Column(nullable = false, length = 30) private String interestType;
    @Column(nullable = false, length = 100) private String interestName;
    @Column(nullable = false, precision = 10, scale = 4) private BigDecimal score;
    @Column(nullable = false) private int behaviorCount;
    @Column(nullable = false, precision = 10, scale = 4) private BigDecimal percentage;
    @Column(nullable = false) private Instant analyzedAt;
    @Column(nullable = false) private Instant createdAt;
    @Column(nullable = false) private Instant updatedAt;
    @PrePersist void create() { createdAt = Instant.now(); updatedAt = createdAt; }
    @PreUpdate void update() { updatedAt = Instant.now(); }
    public Long getId() { return id; }
    public Long getUserId() { return userId; } public void setUserId(Long v) { userId = v; }
    public String getInterestType() { return interestType; } public void setInterestType(String v) { interestType = v; }
    public String getInterestName() { return interestName; } public void setInterestName(String v) { interestName = v; }
    public BigDecimal getScore() { return score; } public void setScore(BigDecimal v) { score = v; }
    public int getBehaviorCount() { return behaviorCount; } public void setBehaviorCount(int v) { behaviorCount = v; }
    public BigDecimal getPercentage() { return percentage; } public void setPercentage(BigDecimal v) { percentage = v; }
    public Instant getAnalyzedAt() { return analyzedAt; } public void setAnalyzedAt(Instant v) { analyzedAt = v; }
}

package com.openradar.api.opportunity;
import com.openradar.api.feed.FeedSource;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
@Entity @Table(name="open_radar_opportunity_signal")
public class OpportunitySignal{
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;
 @Column(nullable=false,length=500)private String title;
 @Column(columnDefinition="text")private String description;
 @Column(length=100)private String domain;
 @JdbcTypeCode(SqlTypes.JSON)private List<String> evidence=new ArrayList<>();
 @Column(columnDefinition="text")private String suggestion;
 @Column(precision=10,scale=4)private BigDecimal score;
 @Column(nullable=false,length=30)private String status="ACTIVE";
 @Column(nullable=false)private Instant generatedAt;@Column(nullable=false)private Instant createdAt;
 @ManyToMany(fetch=FetchType.EAGER)@JoinTable(name="open_radar_opportunity_signal_source",joinColumns=@JoinColumn(name="signal_id"),inverseJoinColumns=@JoinColumn(name="source_id"))
 private Set<FeedSource> sources=new LinkedHashSet<>();
 @PrePersist void create(){generatedAt=Instant.now();createdAt=generatedAt;}
 public Long getId(){return id;}public String getTitle(){return title;}public void setTitle(String v){title=v;}
 public String getDescription(){return description;}public void setDescription(String v){description=v;}public String getDomain(){return domain;}public void setDomain(String v){domain=v;}
 public List<String> getEvidence(){return evidence;}public void setEvidence(List<String>v){evidence=v;}public String getSuggestion(){return suggestion;}public void setSuggestion(String v){suggestion=v;}
 public BigDecimal getScore(){return score;}public void setScore(BigDecimal v){score=v;}public String getStatus(){return status;}public Instant getGeneratedAt(){return generatedAt;}
 public Set<FeedSource> getSources(){return sources;}public void setSources(Set<FeedSource>v){sources=v;}
}

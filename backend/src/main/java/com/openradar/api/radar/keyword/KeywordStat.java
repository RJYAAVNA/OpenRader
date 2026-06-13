package com.openradar.api.radar.keyword;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;

@Entity @Table(name = "open_radar_keyword_stat")
public class KeywordStat {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=100) private String keyword;
    @Column(nullable=false,length=30) private String keywordType;
    @Column(nullable=false) private LocalDate statDate;
    @Column(nullable=false,length=30) private String periodType;
    @Column(nullable=false) private int articleCount;
    @Column(nullable=false) private int sourceCount;
    @Column(precision=10,scale=4) private BigDecimal growthRate;
    @Column(precision=10,scale=4) private BigDecimal heatScore;
    @Column(nullable=false) private Instant createdAt;
    @PrePersist void create(){ createdAt=Instant.now(); }
    public Long getId(){return id;} public String getKeyword(){return keyword;} public void setKeyword(String v){keyword=v;}
    public String getKeywordType(){return keywordType;} public void setKeywordType(String v){keywordType=v;}
    public LocalDate getStatDate(){return statDate;} public void setStatDate(LocalDate v){statDate=v;}
    public String getPeriodType(){return periodType;} public void setPeriodType(String v){periodType=v;}
    public int getArticleCount(){return articleCount;} public void setArticleCount(int v){articleCount=v;}
    public int getSourceCount(){return sourceCount;} public void setSourceCount(int v){sourceCount=v;}
    public BigDecimal getGrowthRate(){return growthRate;} public void setGrowthRate(BigDecimal v){growthRate=v;}
    public BigDecimal getHeatScore(){return heatScore;} public void setHeatScore(BigDecimal v){heatScore=v;}
}

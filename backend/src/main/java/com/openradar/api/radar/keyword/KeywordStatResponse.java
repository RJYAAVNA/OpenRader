package com.openradar.api.radar.keyword;
import java.math.BigDecimal;
import java.time.LocalDate;
public record KeywordStatResponse(String keyword,String keywordType,LocalDate statDate,String periodType,
                                  int articleCount,int sourceCount,BigDecimal growthRate,BigDecimal heatScore){
    public static KeywordStatResponse from(KeywordStat v){return new KeywordStatResponse(v.getKeyword(),v.getKeywordType(),
            v.getStatDate(),v.getPeriodType(),v.getArticleCount(),v.getSourceCount(),v.getGrowthRate(),v.getHeatScore());}
}

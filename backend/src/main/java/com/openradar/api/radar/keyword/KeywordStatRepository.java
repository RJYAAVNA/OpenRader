package com.openradar.api.radar.keyword;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
public interface KeywordStatRepository extends JpaRepository<KeywordStat,Long>{
    void deleteByStatDateAndPeriodType(LocalDate date,String period);
    List<KeywordStat> findByStatDateAndPeriodTypeOrderByHeatScoreDesc(LocalDate date,String period);
}

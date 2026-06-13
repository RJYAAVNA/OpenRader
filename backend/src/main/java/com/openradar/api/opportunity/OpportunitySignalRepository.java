package com.openradar.api.opportunity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;import java.util.List;
public interface OpportunitySignalRepository extends JpaRepository<OpportunitySignal,Long>{
 List<OpportunitySignal> findByGeneratedAtGreaterThanEqualOrderByScoreDescGeneratedAtDesc(Instant since);
 void deleteByGeneratedAtGreaterThanEqual(Instant since);
}

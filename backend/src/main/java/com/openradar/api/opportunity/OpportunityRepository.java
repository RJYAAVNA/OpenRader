package com.openradar.api.opportunity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface OpportunityRepository extends JpaRepository<Opportunity, Long> {
    List<Opportunity> findByCreatedAtGreaterThanEqualOrderByConfidenceDescCreatedAtDesc(Instant since);

    void deleteByCreatedAtGreaterThanEqual(Instant since);

    List<Opportunity> findAllBySources_Id(Long sourceId);
}

package com.openradar.api.radar.interest;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserInterestProfileRepository extends JpaRepository<UserInterestProfile, Long> {
    List<UserInterestProfile> findByUserIdOrderByScoreDesc(long userId);
    void deleteByUserId(long userId);
}

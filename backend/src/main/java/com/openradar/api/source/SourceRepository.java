package com.openradar.api.source;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SourceRepository extends JpaRepository<Source, Long> {
    Optional<Source> findByUrl(String url);

    List<Source> findByEnabledTrueOrderByNameAsc();
}

package com.nfl.stats.repository;

import com.nfl.stats.model.Timeframe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TimeframeRepository extends JpaRepository<Timeframe, Long> {
}
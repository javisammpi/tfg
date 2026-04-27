package com.nfl.stats.repository;

import com.nfl.stats.model.Jornada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JornadaRepository extends JpaRepository<Jornada, Long> {
    List<Jornada> findByTimeframeId(Long timeframeId);
}

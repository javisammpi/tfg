package com.nfl.stats.repository;

import com.nfl.stats.model.Partido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PartidoRepository extends JpaRepository<Partido, Long> {
    List<Partido> findByJornadaId(Long jornadaId);
    List<Partido> findByEquipoLocalIdOrEquipoVisitanteId(Long localId, Long visitanteId);
    List<Partido> findByJornadaTimeframeApiSeason(String season);
}

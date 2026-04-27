package com.nfl.stats.repository;

import com.nfl.stats.model.Estadistica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EstadisticaRepository extends JpaRepository<Estadistica, Long> {
    List<Estadistica> findByPartidoId(Long partidoId);
    List<Estadistica> findByJugadorPlayerID(Long playerId);

    /**
     * Devuelve [totalYardas, totalTouchdowns, totalIntercepciones] para un jugador en una temporada.
     * La temporada se filtra desde el Timeframe asociado a la Jornada del Partido.
     */
    @Query("SELECT SUM(e.yardas), SUM(e.touchdowns), SUM(e.intercepciones) " +
           "FROM Estadistica e " +
           "WHERE e.jugador.playerID = :jugadorId " +
           "AND e.partido.jornada.timeframe.apiSeason = :season")
    Object[] findSeasonTotals(@Param("jugadorId") Long jugadorId, @Param("season") String season);
}

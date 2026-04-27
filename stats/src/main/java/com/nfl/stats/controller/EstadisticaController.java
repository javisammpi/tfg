package com.nfl.stats.controller;

import com.nfl.stats.model.Estadistica;
import com.nfl.stats.repository.EstadisticaRepository;
import com.nfl.stats.service.NflDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/estadisticas")
public class EstadisticaController {

    private final NflDataService nflDataService;
    private final EstadisticaRepository estadisticaRepository;

    public EstadisticaController(NflDataService nflDataService, EstadisticaRepository estadisticaRepository) {
        this.nflDataService = nflDataService;
        this.estadisticaRepository = estadisticaRepository;
    }

    /**
     * Endpoint para solicitar la carga de estadísticas desde la API externa (o mock).
     */
    @PostMapping("/fetch")
    public ResponseEntity<String> fetchEstadisticas() {
        nflDataService.fetchAndSaveEstadisticas();
        return ResponseEntity.ok("Estadisticas data fetch initiated.");
    }

    /**
     * Endpoint para obtener las estadísticas almacenadas en la base de datos.
     * Si se incluye el parámetro jugadorId, devuelve solo las estadísticas de ese jugador.
     * Si se incluye el parámetro partidoId, devuelve solo las estadísticas de ese partido.
     */
    @GetMapping
    public ResponseEntity<List<Estadistica>> getAllEstadisticas(
            @RequestParam(required = false) Long jugadorId,
            @RequestParam(required = false) Long partidoId) {
        
        if (jugadorId != null) {
            return ResponseEntity.ok(estadisticaRepository.findByJugadorPlayerID(jugadorId));
        } else if (partidoId != null) {
            return ResponseEntity.ok(estadisticaRepository.findByPartidoId(partidoId));
        }
        
        return ResponseEntity.ok(estadisticaRepository.findAll());
    }

    /**
     * Devuelve las estadísticas TOTALES ACUMULADAS de un jugador en toda una temporada.
     * Responde con un JSON: { yardas: X, touchdowns: Y, intercepciones: Z }
     */
    @GetMapping("/resumen-temporada")
    public ResponseEntity<Map<String, Object>> getResumenTemporada(
            @RequestParam Long jugadorId,
            @RequestParam String season) {

        Object[] totals = estadisticaRepository.findSeasonTotals(jugadorId, season);

        Map<String, Object> resumen = new HashMap<>();
        if (totals != null && totals[0] != null) {
            resumen.put("yardas",        ((Number) totals[0]).longValue());
            resumen.put("touchdowns",    ((Number) totals[1]).longValue());
            resumen.put("intercepciones",((Number) totals[2]).longValue());
        } else {
            resumen.put("yardas", 0);
            resumen.put("touchdowns", 0);
            resumen.put("intercepciones", 0);
        }
        return ResponseEntity.ok(resumen);
    }
}


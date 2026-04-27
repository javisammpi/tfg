package com.nfl.stats.controller;

import com.nfl.stats.model.Partido;
import com.nfl.stats.repository.PartidoRepository;
import com.nfl.stats.service.NflDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/partidos")
public class PartidoController {

    private final NflDataService nflDataService;
    private final PartidoRepository partidoRepository;

    public PartidoController(NflDataService nflDataService, PartidoRepository partidoRepository) {
        this.nflDataService = nflDataService;
        this.partidoRepository = partidoRepository;
    }

    /**
     * Endpoint para solicitar la carga de partidos desde la API externa (o mock).
     */
    @PostMapping("/fetch")
    public ResponseEntity<String> fetchPartidos() {
        nflDataService.fetchAndSavePartidos();
        return ResponseEntity.ok("Partidos data fetch initiated.");
    }

    /**
     * Endpoint para obtener los partidos almacenados en la base de datos.
     * Si se incluye el parámetro jornadaId, devuelve solo los partidos de esa jornada.
     * Si se incluye el parámetro equipoId, devuelve los partidos donde ese equipo fue local o visitante.
     */
    @GetMapping
    public ResponseEntity<List<Partido>> getAllPartidos(
            @RequestParam(required = false) String season,
            @RequestParam(required = false) Long jornadaId,
            @RequestParam(required = false) Long equipoId) {
        
        if (season != null && !season.isBlank()) {
            return ResponseEntity.ok(partidoRepository.findByJornadaTimeframeApiSeason(season));
        } else if (jornadaId != null) {
            return ResponseEntity.ok(partidoRepository.findByJornadaId(jornadaId));
        } else if (equipoId != null) {
            return ResponseEntity.ok(partidoRepository.findByEquipoLocalIdOrEquipoVisitanteId(equipoId, equipoId));
        }
        
        // Por defecto devuelve la última temporada (2025)
        return ResponseEntity.ok(partidoRepository.findByJornadaTimeframeApiSeason("2025"));
    }
}

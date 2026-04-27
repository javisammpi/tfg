package com.nfl.stats.controller;

import com.nfl.stats.model.Jornada;
import com.nfl.stats.repository.JornadaRepository;
import com.nfl.stats.service.NflDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/jornadas")
public class JornadaController {

    private final NflDataService nflDataService;
    private final JornadaRepository jornadaRepository;

    public JornadaController(NflDataService nflDataService, JornadaRepository jornadaRepository) {
        this.nflDataService = nflDataService;
        this.jornadaRepository = jornadaRepository;
    }

    /**
     * Endpoint para solicitar la carga de jornadas desde la API externa (o mock).
     */
    @PostMapping("/fetch")
    public ResponseEntity<String> fetchJornadas() {
        nflDataService.fetchAndSaveJornadas();
        return ResponseEntity.ok("Jornadas data fetch initiated.");
    }

    /**
     * Endpoint para obtener las jornadas almacenadas en la base de datos.
     * Si se incluye el parámetro timeframeId, devuelve solo las jornadas de esa temporada.
     */
    @GetMapping
    public ResponseEntity<List<Jornada>> getAllJornadas(@RequestParam(required = false) Long timeframeId) {
        if (timeframeId != null) {
            return ResponseEntity.ok(jornadaRepository.findByTimeframeId(timeframeId));
        }
        return ResponseEntity.ok(jornadaRepository.findAll());
    }
}

package com.nfl.stats.controller;

import com.nfl.stats.service.NflDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/init")
public class InitController {

    private final NflDataService nflDataService;

    public InitController(NflDataService nflDataService) {
        this.nflDataService = nflDataService;
    }

    /**
     * Endpoint maestro: carga equipos, jugadores y genera 3 temporadas completas (2023, 2024, 2025)
     * con partidos y estadísticas procedurales. Seguro de re-ejecutar.
     */
    @PostMapping("/setup")
    public ResponseEntity<String> setup() {
        nflDataService.setupAll();
        return ResponseEntity.ok("Setup completado. Recarga la web.");
    }
}

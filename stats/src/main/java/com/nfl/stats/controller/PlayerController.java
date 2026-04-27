package com.nfl.stats.controller;

import com.nfl.stats.model.Player;
import com.nfl.stats.repository.PlayerRepository;
import com.nfl.stats.service.NflDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/players")
public class PlayerController {

    private final NflDataService nflDataService;
    private final PlayerRepository playerRepository;

    public PlayerController(NflDataService nflDataService, PlayerRepository playerRepository) {
        this.nflDataService = nflDataService;
        this.playerRepository = playerRepository;
    }

    /**
     * Endpoint para solicitar la carga de jugadores desde la API externa.
     */
    @PostMapping("/fetch")
    public ResponseEntity<String> fetchPlayers() {
        nflDataService.fetchAndSavePlayers();
        return ResponseEntity.ok("Players data fetch initiated.");
    }

    /**
     * Endpoint para obtener los jugadores almacenados en la base de datos.
     * - season: filtra por temporada (obligatorio para obtener orden correcto)
     * - q: búsqueda opcional por nombre (case-insensitive, parcial)
     * Los resultados siempre vienen ordenados por equipo y luego por nombre.
     */
    @GetMapping
    public ResponseEntity<List<Player>> getAllPlayers(
            @RequestParam(required = false) String season,
            @RequestParam(required = false) String q) {

        if (season != null && !season.isBlank()) {
            if (q != null && !q.isBlank()) {
                return ResponseEntity.ok(
                    playerRepository.findBySeasonAndNameContainingIgnoreCaseOrderByTeamNameAscNameAsc(season, q)
                );
            }
            return ResponseEntity.ok(playerRepository.findBySeasonOrderByTeamNameAscNameAsc(season));
        }
        return ResponseEntity.ok(playerRepository.findAll());
    }
}
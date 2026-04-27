package com.nfl.stats.controller;

import com.nfl.stats.model.Team;
import com.nfl.stats.repository.TeamRepository;
import com.nfl.stats.service.NflDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

    private final NflDataService nflDataService;
    private final TeamRepository teamRepository;

    public TeamController(NflDataService nflDataService, TeamRepository teamRepository) {
        this.nflDataService = nflDataService;
        this.teamRepository = teamRepository;
    }

    @PostMapping("/fetch")
    public ResponseEntity<String> fetchTeams() {
        nflDataService.fetchAndSaveTeams();
        return ResponseEntity.ok("Teams data fetch initiated.");
    }

    @GetMapping
    public ResponseEntity<List<Team>> getAllTeams() {
        return ResponseEntity.ok(teamRepository.findAll());
    }
}
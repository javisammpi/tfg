package com.nfl.stats.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nfl.stats.dto.PartidoDTO;
import com.nfl.stats.dto.PlayerDTO;
import com.nfl.stats.dto.TeamDTO;
import com.nfl.stats.dto.TimeframeDTO;
import com.nfl.stats.dto.EstadisticaDTO;
import com.nfl.stats.model.*;
import com.nfl.stats.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class NflDataService {

    @PersistenceContext
    private EntityManager entityManager;

    private final RestTemplate restTemplate;
    private final PlayerRepository playerRepository;
    private final TeamRepository teamRepository;
    private final TimeframeRepository timeframeRepository;
    private final JornadaRepository jornadaRepository;
    private final PartidoRepository partidoRepository;
    private final EstadisticaRepository estadisticaRepository;

    @Value("${sportsdata.api.key}")
    private String apiKey;

    @Value("${sportsdata.api.base-url}")
    private String baseUrl;

    public NflDataService(RestTemplate restTemplate, PlayerRepository playerRepository, TeamRepository teamRepository,
                          TimeframeRepository timeframeRepository, JornadaRepository jornadaRepository,
                          PartidoRepository partidoRepository, EstadisticaRepository estadisticaRepository) {
        this.restTemplate = restTemplate;
        this.playerRepository = playerRepository;
        this.teamRepository = teamRepository;
        this.timeframeRepository = timeframeRepository;
        this.jornadaRepository = jornadaRepository;
        this.partidoRepository = partidoRepository;
        this.estadisticaRepository = estadisticaRepository;
    }

    private HttpEntity<String> getHeadersEntity() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Ocp-Apim-Subscription-Key", apiKey);
        return new HttpEntity<>("parameters", headers);
    }

    public void fetchAndSavePlayers() {
        String url = baseUrl + "/Players";
        try {
            ResponseEntity<PlayerDTO[]> response = restTemplate.exchange(url, HttpMethod.GET, getHeadersEntity(), PlayerDTO[].class);
            PlayerDTO[] playersFromApi = response.getBody();

            if (playersFromApi != null) {
                Arrays.stream(playersFromApi).forEach(playerDTO -> {
                    Player player = new Player();
                    player.setPlayerID(playerDTO.getPlayerID());
                    player.setName(playerDTO.getFirstName() + " " + playerDTO.getLastName());
                    player.setPosition(playerDTO.getPosition());
                    // Guardamos la posición real como "season" de forma temporal - se asignará abajo
                    player.setSeason(null); // Se asignará en setupAll
                    playerRepository.save(player);
                });
                System.out.println("Jugadores importados desde API Fantasy.");
            }
        } catch (Exception e) {
            System.out.println("Error procesando Players: " + e.getMessage());
        }
    }

    public void fetchAndSaveTeams() {
        String url = baseUrl + "/Teams";
        try {
            ResponseEntity<TeamDTO[]> response = restTemplate.exchange(url, HttpMethod.GET, getHeadersEntity(), TeamDTO[].class);
            TeamDTO[] teamsFromApi = response.getBody();

            if (teamsFromApi != null) {
                Arrays.stream(teamsFromApi).forEach(teamDTO -> {
                    Team team = new Team();
                    team.setId(teamDTO.getId());
                    team.setName(teamDTO.getName());
                    team.setCity(teamDTO.getCity());
                    teamRepository.save(team);
                });
                System.out.println("Equipos importados desde API Fantasy.");
            }
        } catch (Exception e) {
            System.out.println("Error procesando Teams: " + e.getMessage());
        }
    }

    /**
     * Método principal: genera todo el universo de datos procedurales en el orden correcto.
     * Crea temporadas 2023, 2024 y 2025 con semanas y partidos completos.
     */
    @Transactional
    public void setupAll() {
        // 1. Asegurarse que equipos y jugadores están cargados
        if (teamRepository.count() == 0) fetchAndSaveTeams();
        if (playerRepository.count() == 0) fetchAndSavePlayers();

        // 2. Limpiar datos transaccionales en orden correcto respetando FK:
        //    estadisticas → partidos → jornadas → timeframes
        estadisticaRepository.deleteAll();
        estadisticaRepository.flush();
        partidoRepository.deleteAll();
        partidoRepository.flush();
        jornadaRepository.deleteAll();
        jornadaRepository.flush();
        timeframeRepository.deleteAll();
        timeframeRepository.flush();

        // 3. Resetear la secuencia de timeframes (crea si no existe, luego resetea a 1)
        entityManager.createNativeQuery(
            "CREATE SEQUENCE IF NOT EXISTS timeframes_id_seq START WITH 1 INCREMENT BY 1"
        ).executeUpdate();
        entityManager.createNativeQuery(
            "ALTER SEQUENCE timeframes_id_seq RESTART WITH 1"
        ).executeUpdate();

        // 3. Distribuir jugadores en 3 temporadas (1/3 cada una, rotación histórica realista)
        List<Team> allTeams = new java.util.ArrayList<>(teamRepository.findAll());
        if (allTeams.size() < 2) {
            System.err.println("No hay equipos en la BD. Abortando setup.");
            return;
        }
        List<Player> allPlayers = new java.util.ArrayList<>(playerRepository.findAll());
        Collections.shuffle(allPlayers);
        int total = allPlayers.size();
        int third = total / 3;

        // Asignar season real y teamName a cada jugador en la BD
        // Los equipos se asignan en round-robin para simular fichajes históricos realistas
        int teamCount = allTeams.size();
        for (int i = 0; i < total; i++) {
            Player p = allPlayers.get(i);
            if (i < third) {
                p.setSeason("2023");
            } else if (i < third * 2) {
                p.setSeason("2024");
            } else {
                p.setSeason("2025");
            }
            // Asignar equipo en round-robin
            p.setTeamName(allTeams.get(i % teamCount).getName());
            playerRepository.save(p);
        }
        playerRepository.flush();

        // Listas de IDs por temporada (en memoria, sin queries adicionales)
        List<Long> ids2023 = allPlayers.subList(0, third).stream().map(Player::getPlayerID).collect(java.util.stream.Collectors.toList());
        List<Long> ids2024 = allPlayers.subList(third, third * 2).stream().map(Player::getPlayerID).collect(java.util.stream.Collectors.toList());
        List<Long> ids2025 = allPlayers.subList(third * 2, total).stream().map(Player::getPlayerID).collect(java.util.stream.Collectors.toList());

        java.util.Map<String, List<Long>> playersBySeason = new java.util.HashMap<>();
        playersBySeason.put("2023", ids2023);
        playersBySeason.put("2024", ids2024);
        playersBySeason.put("2025", ids2025);

        // 4. Crear temporadas, semanas, partidos y estadísticas
        // allTeams ya está disponible desde el paso 3
        String[] seasons = {"2023", "2024", "2025"};
        int weekCount = 18;
        long gameId = 10000L;
        final int STATS_PER_GAME = 6; // QB, RB, WR x2 por partido

        for (String season : seasons) {
            Timeframe tf = new Timeframe();
            tf.setApiSeason(season);
            tf = timeframeRepository.saveAndFlush(tf);

            List<Long> seasonPlayerIds = playersBySeason.get(season);

            for (int week = 1; week <= weekCount; week++) {
                Jornada jornada = new Jornada();
                jornada.setTimeframe(tf);
                jornada.setNumero(week);
                jornada = jornadaRepository.saveAndFlush(jornada);

                Collections.shuffle(allTeams);
                for (int i = 0; i < allTeams.size() - 1; i += 2) {
                    Partido partido = new Partido();
                    partido.setId(gameId++);
                    partido.setEquipoLocal(allTeams.get(i));
                    partido.setEquipoVisitante(allTeams.get(i + 1));
                    partido.setJornada(jornada);
                    partido.setMarcadorLocal((int)(Math.random() * 38) + 6);
                    partido.setMarcadorVisitante((int)(Math.random() * 38) + 6);
                    partido.setEstado("Final");
                    partidoRepository.save(partido);

                    // Generar STATS_PER_GAME estadísticas únicas por partido
                    if (!seasonPlayerIds.isEmpty()) {
                        java.util.Set<Long> used = new java.util.HashSet<>();
                        int generated = 0;
                        int attempts = 0;
                        while (generated < STATS_PER_GAME && attempts < STATS_PER_GAME * 3) {
                            attempts++;
                            Long pid = seasonPlayerIds.get((int)(Math.random() * seasonPlayerIds.size()));
                            if (used.contains(pid)) continue;
                            used.add(pid);
                            Estadistica st = new Estadistica();
                            st.setJugador(entityManager.getReference(Player.class, pid));
                            st.setPartido(partido);
                            st.setYardas((int)(Math.random() * 320) + 10);
                            st.setTouchdowns((int)(Math.random() * 4));
                            st.setIntercepciones((int)(Math.random() * 2));
                            estadisticaRepository.save(st);
                            generated++;
                        }
                    }
                }
            }
            System.out.println("Temporada " + season + ": " + weekCount + " semanas, " + seasonPlayerIds.size() + " jugadores.");
        }
        System.out.println("Setup completo. Partidos: " + partidoRepository.count() + ", Stats: " + estadisticaRepository.count());
    }

    // Mantenemos los métodos legacy por compatibilidad con el resto de controllers
    public void fetchAndSaveJornadas() { 
        setupAll(); 
    }

    public void fetchAndSavePartidos() { 
        setupAll(); 
    }

    public void fetchAndSaveEstadisticas() { 
        // Solo no hace el setup completo - regenera estadísticas
        System.out.println("Para regenerar, usa /init/setup"); 
    }
}
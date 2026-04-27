package com.nfl.stats.repository;

import com.nfl.stats.model.Player;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {
    List<Player> findBySeason(String season);
    List<Player> findBySeasonOrderByTeamNameAscNameAsc(String season);
    List<Player> findBySeasonAndNameContainingIgnoreCaseOrderByTeamNameAscNameAsc(String season, String name);
}
package com.nfl.stats.dto;

import lombok.Data;

@Data
public class PartidoDTO {
    private Long gameKey;
    private Long homeTeamID;
    private Long awayTeamID;
    private Integer season;
    private Integer week;
    private String date; // "2023-09-07T20:20:00"
    private Integer homeScore;
    private Integer awayScore;
    private String status;
}

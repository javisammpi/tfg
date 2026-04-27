package com.nfl.stats.dto;

import lombok.Data;

@Data
public class EstadisticaDTO {
    private Long playerID;
    private Long gameKey;
    private Integer passingYards;
    private Integer rushingYards;
    private Integer receivingYards;
    private Integer passingTouchdowns;
    private Integer rushingTouchdowns;
    private Integer receivingTouchdowns;
    private Integer passingInterceptions;
}

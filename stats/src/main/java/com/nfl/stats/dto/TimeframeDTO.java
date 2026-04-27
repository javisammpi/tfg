package com.nfl.stats.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class TimeframeDTO {
    private Long id;
    private LocalDate startDate;
    private LocalDate endDate;
    private String apiSeason;
}
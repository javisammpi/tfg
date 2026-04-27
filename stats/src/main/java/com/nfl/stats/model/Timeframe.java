package com.nfl.stats.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "timeframes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Timeframe {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "timeframes_seq")
    @SequenceGenerator(name = "timeframes_seq", sequenceName = "timeframes_id_seq", allocationSize = 1)
    private Long id;

    private LocalDate startDate;

    private LocalDate endDate;

    private String apiSeason;
}
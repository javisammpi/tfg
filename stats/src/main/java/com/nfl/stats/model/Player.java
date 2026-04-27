package com.nfl.stats.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "player")
@Data
public class Player {

    @Id
    private Long playerID;

    private String name;

    private String position;

    private String season;

    @Column(name = "team_name")
    private String teamName;
}
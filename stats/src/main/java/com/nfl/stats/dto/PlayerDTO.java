package com.nfl.stats.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlayerDTO {
    @JsonProperty("PlayerID")
    private Long playerID;

    @JsonProperty("FirstName")
    private String firstName;
    
    @JsonProperty("LastName")
    private String lastName;

    @JsonProperty("Name")
    private String name;

    @JsonProperty("Position")
    private String position;

    @JsonProperty("FantasyPosition")
    private String fantasyPosition;

    @JsonProperty("Season")
    private String season;
}
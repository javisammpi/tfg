package com.nfl.stats.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TeamDTO {
    @JsonProperty("TeamID")
    private Long id;
    
    @JsonProperty("Key")
    private String key;

    @JsonProperty("Name")
    private String name;

    @JsonProperty("City")
    private String city;
}
package com.nfl.stats.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "partidos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Partido {

    @Id
    private Long id; // Identificador proveniente típicamente de la API

    @ManyToOne
    @JoinColumn(name = "equipo_local_id")
    private Team equipoLocal;

    @ManyToOne
    @JoinColumn(name = "equipo_visitante_id")
    private Team equipoVisitante;

    @ManyToOne
    @JoinColumn(name = "jornada_id")
    private Jornada jornada;

    private LocalDateTime fecha;
    
    private String estado;
    
    private Integer marcadorLocal;
    
    private Integer marcadorVisitante;
}

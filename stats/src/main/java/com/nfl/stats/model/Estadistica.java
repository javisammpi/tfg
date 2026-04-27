package com.nfl.stats.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "estadisticas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Estadistica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "jugador_id")
    private Player jugador;

    @ManyToOne
    @JoinColumn(name = "partido_id")
    private Partido partido;

    private Integer yardas;
    
    private Integer touchdowns;
    
    private Integer intercepciones;
}

package com.cinerankai.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Modelo de domínio com as estatísticas calculadas sobre os filmes.
 * Sem anotações de framework — cálculos puros de domínio.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovieStatistics {

    private Integer totalMovies;
    private Double averageRating;
    private Movie bestMovie;
    private Movie worstMovie;
    private Map<String, Long> moviesByGenre;
}

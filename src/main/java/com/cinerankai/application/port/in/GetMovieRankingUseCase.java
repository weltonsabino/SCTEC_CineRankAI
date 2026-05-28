package com.cinerankai.application.port.in;

import com.cinerankai.domain.model.Movie;

import java.util.List;

/**
 * Port de entrada para o caso de uso de geração do ranking de filmes.
 * Retorna filmes ordenados por nota decrescente com critério de desempate por ID.
 */
public interface GetMovieRankingUseCase {

    /**
     * Retorna todos os filmes ordenados por nota decrescente.
     * Em caso de empate, ordena por ID crescente (ordem de cadastro).
     *
     * @return lista de filmes ordenada para o ranking
     */
    List<Movie> execute();
}

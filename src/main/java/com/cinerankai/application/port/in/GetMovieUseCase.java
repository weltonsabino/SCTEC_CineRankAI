package com.cinerankai.application.port.in;

import com.cinerankai.domain.model.Movie;

/**
 * Port de entrada para o caso de uso de busca de filme por ID.
 */
public interface GetMovieUseCase {

    /**
     * Busca um filme pelo seu identificador.
     *
     * @param id identificador do filme
     * @return filme encontrado
     * @throws com.cinerankai.application.exception.MovieNotFoundException se o filme não existir
     */
    Movie execute(Long id);
}

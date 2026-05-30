package com.cinerankai.application.port.out;

import java.util.Optional;

import com.cinerankai.domain.model.Movie;

/**
 * Port de saída para busca de filme por ID.
 */
public interface FindMovieByIdPort {

    /**
     * Busca um filme pelo seu identificador.
     *
     * @param id identificador do filme
     * @return Optional com o filme, ou vazio se não encontrado
     */
    Optional<Movie> findById(Long id);
}

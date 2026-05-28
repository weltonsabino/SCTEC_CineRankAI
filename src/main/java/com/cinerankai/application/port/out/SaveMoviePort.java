package com.cinerankai.application.port.out;

import com.cinerankai.domain.model.Movie;

/**
 * Port de saída para persistência de filme.
 */
public interface SaveMoviePort {

    /**
     * Persiste um filme no repositório.
     *
     * @param movie filme a ser salvo
     * @return filme salvo com ID gerado
     */
    Movie save(Movie movie);
}

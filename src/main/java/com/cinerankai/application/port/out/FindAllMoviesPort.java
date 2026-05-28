package com.cinerankai.application.port.out;

import java.util.List;

import com.cinerankai.domain.model.Movie;

/**
 * Port de saída para listagem de todos os filmes.
 */
public interface FindAllMoviesPort {

    /**
     * Retorna todos os filmes persistidos.
     *
     * @return lista de filmes
     */
    List<Movie> findAll();
}

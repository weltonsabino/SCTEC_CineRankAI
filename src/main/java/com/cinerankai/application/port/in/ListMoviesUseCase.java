package com.cinerankai.application.port.in;

import java.util.List;

import com.cinerankai.domain.model.Movie;

/**
 * Port de entrada para o caso de uso de listagem de todos os filmes.
 */
public interface ListMoviesUseCase {

    /**
     * Retorna todos os filmes cadastrados.
     *
     * @return lista de filmes (vazia se não houver nenhum)
     */
    List<Movie> execute();
}

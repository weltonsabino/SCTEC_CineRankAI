package com.cinerankai.application.port.in;

import com.cinerankai.domain.model.Movie;

/**
 * Port de entrada para o caso de uso de cadastro de filme.
 */
public interface CreateMovieUseCase {

    /**
     * Cadastra um novo filme no sistema.
     *
     * @param movie dados do filme a ser cadastrado
     * @return filme cadastrado com ID gerado
     * @throws com.cinerankai.application.exception.DuplicateMovieException se já existir filme com mesmo título e ano
     */
    Movie execute(Movie movie);
}

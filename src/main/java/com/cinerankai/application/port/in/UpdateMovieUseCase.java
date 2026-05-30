package com.cinerankai.application.port.in;

import com.cinerankai.domain.model.Movie;

/**
 * Port de entrada para o caso de uso de atualização de filme.
 */
public interface UpdateMovieUseCase {

    /**
     * Atualiza os dados de um filme existente.
     *
     * @param id    identificador do filme a ser atualizado
     * @param movie novos dados do filme
     * @return filme atualizado
     * @throws com.cinerankai.application.exception.MovieNotFoundException  se o filme não existir
     * @throws com.cinerankai.application.exception.DuplicateMovieException se a atualização gerar duplicata
     */
    Movie execute(Long id, Movie movie);
}

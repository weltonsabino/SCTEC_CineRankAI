package com.cinerankai.application.port.in;

/**
 * Port de entrada para o caso de uso de remoção de filme.
 */
public interface DeleteMovieUseCase {

    /**
     * Remove um filme pelo seu identificador.
     *
     * @param id identificador do filme a ser removido
     * @throws com.cinerankai.application.exception.MovieNotFoundException se o filme não existir
     */
    void execute(Long id);
}

package com.cinerankai.application.port.out;

/**
 * Port de saída para remoção de filme.
 */
public interface DeleteMoviePort {

    /**
     * Remove um filme pelo seu identificador.
     *
     * @param id identificador do filme a ser removido
     */
    void deleteById(Long id);
}

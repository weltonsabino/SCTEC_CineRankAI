package com.cinerankai.application.port.in;

import com.cinerankai.domain.model.MovieStatistics;

/**
 * Port de entrada para o caso de uso de estatísticas de filmes.
 */
public interface GetMovieStatisticsUseCase {

    /**
     * Calcula e retorna as estatísticas agregadas dos filmes cadastrados.
     *
     * @return estatísticas calculadas; valores zerados/nulos se não houver filmes
     */
    MovieStatistics execute();
}

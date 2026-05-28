package com.cinerankai.application.service;

import org.springframework.stereotype.Service;

import com.cinerankai.application.exception.DuplicateMovieException;
import com.cinerankai.application.port.in.CreateMovieUseCase;
import com.cinerankai.application.port.out.ExistsMovieByTitleAndYearPort;
import com.cinerankai.application.port.out.SaveMoviePort;
import com.cinerankai.domain.model.Movie;

/**
 * Implementação do caso de uso de cadastro de filme.
 * Valida duplicatas e delega a persistência ao port de saída.
 */
@Service
public class CreateMovieService implements CreateMovieUseCase {

    private final SaveMoviePort saveMoviePort;
    private final ExistsMovieByTitleAndYearPort existsMovieByTitleAndYearPort;

    public CreateMovieService(SaveMoviePort saveMoviePort,
                              ExistsMovieByTitleAndYearPort existsMovieByTitleAndYearPort) {
        this.saveMoviePort = saveMoviePort;
        this.existsMovieByTitleAndYearPort = existsMovieByTitleAndYearPort;
    }

    @Override
    public Movie execute(Movie movie) {
        if (existsMovieByTitleAndYearPort.existsByTitleAndYear(movie.getTitle(), movie.getReleaseYear())) {
            throw new DuplicateMovieException(movie.getTitle(), movie.getReleaseYear());
        }
        return saveMoviePort.save(movie);
    }
}

package com.cinerankai.application.service;

import org.springframework.stereotype.Service;

import com.cinerankai.application.exception.MovieNotFoundException;
import com.cinerankai.application.port.in.GetMovieUseCase;
import com.cinerankai.application.port.out.FindMovieByIdPort;
import com.cinerankai.domain.model.Movie;

/**
 * Implementação do caso de uso de busca de filme por ID.
 */
@Service
public class GetMovieService implements GetMovieUseCase {

    private final FindMovieByIdPort findMovieByIdPort;

    public GetMovieService(FindMovieByIdPort findMovieByIdPort) {
        this.findMovieByIdPort = findMovieByIdPort;
    }

    @Override
    public Movie execute(Long id) {
        return findMovieByIdPort.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
    }
}

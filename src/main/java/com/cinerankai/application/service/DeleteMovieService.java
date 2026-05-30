package com.cinerankai.application.service;

import org.springframework.stereotype.Service;

import com.cinerankai.application.exception.MovieNotFoundException;
import com.cinerankai.application.port.in.DeleteMovieUseCase;
import com.cinerankai.application.port.out.DeleteMoviePort;
import com.cinerankai.application.port.out.FindMovieByIdPort;

/**
 * Implementação do caso de uso de remoção de filme.
 * Verifica existência antes de deletar.
 */
@Service
public class DeleteMovieService implements DeleteMovieUseCase {

    private final FindMovieByIdPort findMovieByIdPort;
    private final DeleteMoviePort deleteMoviePort;

    public DeleteMovieService(FindMovieByIdPort findMovieByIdPort,
                              DeleteMoviePort deleteMoviePort) {
        this.findMovieByIdPort = findMovieByIdPort;
        this.deleteMoviePort = deleteMoviePort;
    }

    @Override
    public void execute(Long id) {
        findMovieByIdPort.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
        deleteMoviePort.deleteById(id);
    }
}

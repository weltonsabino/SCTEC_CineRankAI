package com.cinerankai.application.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cinerankai.application.port.in.ListMoviesUseCase;
import com.cinerankai.application.port.out.FindAllMoviesPort;
import com.cinerankai.domain.model.Movie;

/**
 * Implementação do caso de uso de listagem de todos os filmes.
 */
@Service
public class ListMoviesService implements ListMoviesUseCase {

    private final FindAllMoviesPort findAllMoviesPort;

    public ListMoviesService(FindAllMoviesPort findAllMoviesPort) {
        this.findAllMoviesPort = findAllMoviesPort;
    }

    @Override
    public List<Movie> execute() {
        return findAllMoviesPort.findAll();
    }
}

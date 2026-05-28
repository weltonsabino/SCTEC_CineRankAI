package com.cinerankai.application.service;

import com.cinerankai.application.port.in.GetMovieRankingUseCase;
import com.cinerankai.application.port.out.FindAllMoviesPort;
import com.cinerankai.domain.model.Movie;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Implementação do caso de uso de ranking de filmes.
 * Busca todos os filmes e os ordena por nota decrescente.
 * Critério de desempate: ID crescente (ordem de cadastro).
 */
@Service
public class GetMovieRankingService implements GetMovieRankingUseCase {

    private final FindAllMoviesPort findAllMoviesPort;

    public GetMovieRankingService(FindAllMoviesPort findAllMoviesPort) {
        this.findAllMoviesPort = findAllMoviesPort;
    }

    @Override
    public List<Movie> execute() {
        return findAllMoviesPort.findAll()
                .stream()
                .sorted(Comparator.comparingDouble(Movie::getRating)
                        .reversed()
                        .thenComparingLong(Movie::getId))
                .toList();
    }
}

package com.cinerankai.application.service;

import com.cinerankai.application.port.in.GetMovieStatisticsUseCase;
import com.cinerankai.application.port.out.FindAllMoviesPort;
import com.cinerankai.domain.model.Movie;
import com.cinerankai.domain.model.MovieStatistics;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementação do caso de uso de estatísticas de filmes.
 * Todos os cálculos são feitos em memória via Java Streams — sem queries SQL agregadas.
 */
@Service
public class GetMovieStatisticsService implements GetMovieStatisticsUseCase {

    private final FindAllMoviesPort findAllMoviesPort;

    public GetMovieStatisticsService(FindAllMoviesPort findAllMoviesPort) {
        this.findAllMoviesPort = findAllMoviesPort;
    }

    @Override
    public MovieStatistics execute() {
        List<Movie> movies = findAllMoviesPort.findAll();

        if (movies.isEmpty()) {
            return emptyStatistics();
        }

        double averageRating = Math.round(
                movies.stream().mapToDouble(Movie::getRating).average().orElse(0.0) * 100.0
        ) / 100.0;

        // Para melhor filme: maior rating; em empate, menor ID (ID DESC no comparador → menor ID é "maior")
        Comparator<Movie> byRatingAscThenIdDesc = Comparator
                .comparingDouble(Movie::getRating)
                .thenComparing(Comparator.comparingLong(Movie::getId).reversed());

        // Para pior filme: menor rating; em empate, menor ID (ID ASC no comparador → menor ID é "menor")
        Comparator<Movie> byRatingAscThenIdAsc = Comparator
                .comparingDouble(Movie::getRating)
                .thenComparingLong(Movie::getId);

        Movie bestMovie = movies.stream()
                .max(byRatingAscThenIdDesc)
                .orElse(null);
        Movie worstMovie = movies.stream()
                .min(byRatingAscThenIdAsc)
                .orElse(null);

        Map<String, Long> byGenre = movies.stream()
                .collect(Collectors.groupingBy(Movie::getGenre, Collectors.counting()));

        return MovieStatistics.builder()
                .totalMovies(movies.size())
                .averageRating(averageRating)
                .bestMovie(bestMovie)
                .worstMovie(worstMovie)
                .moviesByGenre(byGenre)
                .build();
    }

    private MovieStatistics emptyStatistics() {
        return MovieStatistics.builder()
                .totalMovies(0)
                .averageRating(0.0)
                .bestMovie(null)
                .worstMovie(null)
                .moviesByGenre(Map.of())
                .build();
    }
}

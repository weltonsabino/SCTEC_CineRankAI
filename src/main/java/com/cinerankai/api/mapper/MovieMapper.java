package com.cinerankai.api.mapper;

import com.cinerankai.api.dto.request.CreateMovieRequest;
import com.cinerankai.api.dto.request.UpdateMovieRequest;
import com.cinerankai.api.dto.response.GenreCountResponse;
import com.cinerankai.api.dto.response.MovieRankingResponse;
import com.cinerankai.api.dto.response.MovieResponse;
import com.cinerankai.api.dto.response.MovieStatisticsResponse;
import com.cinerankai.application.exception.InvalidGenreException;
import com.cinerankai.domain.model.Genre;
import com.cinerankai.domain.model.Movie;
import com.cinerankai.domain.model.MovieStatistics;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * Mapper responsável pela conversão entre DTOs de API e o modelo de domínio Movie.
 */
@Component
public class MovieMapper {

    /**
     * Converte um CreateMovieRequest para o modelo de domínio.
     *
     * @param request DTO de criação
     * @return modelo de domínio
     */
    public Movie toDomain(CreateMovieRequest request) {
        return Movie.builder()
                .title(request.getTitle())
                .genres(parseGenres(request.getGenres()))
                .director(request.getDirector())
                .releaseYear(request.getReleaseYear())
                .rating(request.getRating())
                .comment(request.getComment())
                .build();
    }

    /**
     * Converte um UpdateMovieRequest para o modelo de domínio.
     *
     * @param request DTO de atualização
     * @return modelo de domínio
     */
    public Movie toDomain(UpdateMovieRequest request) {
        return Movie.builder()
                .title(request.getTitle())
                .genres(parseGenres(request.getGenres()))
                .director(request.getDirector())
                .releaseYear(request.getReleaseYear())
                .rating(request.getRating())
                .comment(request.getComment())
                .build();
    }

    /**
     * Converte um modelo de domínio para o DTO de resposta.
     *
     * @param movie modelo de domínio
     * @return DTO de resposta
     */
    public MovieResponse toResponse(Movie movie) {
        return MovieResponse.builder()
                .id(movie.getId())
                .title(movie.getTitle())
                .genres(toStringList(movie.getGenres()))
                .director(movie.getDirector())
                .releaseYear(movie.getReleaseYear())
                .rating(movie.getRating())
                .comment(movie.getComment())
                .createdAt(movie.getCreatedAt())
                .updatedAt(movie.getUpdatedAt())
                .build();
    }

    /**
     * Converte um modelo de domínio para o DTO de ranking, incluindo a posição.
     *
     * @param movie    modelo de domínio
     * @param position posição no ranking (começa em 1)
     * @return DTO de ranking
     */
    public MovieRankingResponse toRankingResponse(Movie movie, int position) {
        return MovieRankingResponse.builder()
                .position(position)
                .id(movie.getId())
                .title(movie.getTitle())
                .genres(toStringList(movie.getGenres()))
                .director(movie.getDirector())
                .releaseYear(movie.getReleaseYear())
                .rating(movie.getRating())
                .comment(movie.getComment())
                .build();
    }

    /**
     * Converte um MovieStatistics (domínio) para o DTO de resposta de estatísticas.
     * A lista moviesByGenre é ordenada por count decrescente.
     *
     * @param stats modelo de domínio com as estatísticas calculadas
     * @return DTO de resposta
     */
    public MovieStatisticsResponse toStatisticsResponse(MovieStatistics stats) {
        List<GenreCountResponse> genreList = stats.getMoviesByGenre().entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .map(entry -> GenreCountResponse.builder()
                        .genre(entry.getKey())
                        .count(entry.getValue())
                        .build())
                .toList();

        return MovieStatisticsResponse.builder()
                .totalMovies(stats.getTotalMovies())
                .averageRating(stats.getAverageRating())
                .bestMovie(stats.getBestMovie() != null
                        ? toResponse(stats.getBestMovie()) : null)
                .worstMovie(stats.getWorstMovie() != null
                        ? toResponse(stats.getWorstMovie()) : null)
                .moviesByGenre(genreList)
                .build();
    }

    /**
     * Converte lista de strings para lista de Genre enum, com validação e deduplicação.
     */
    private List<Genre> parseGenres(List<String> genreStrings) {
        if (genreStrings == null || genreStrings.isEmpty()) {
            return List.of();
        }
        LinkedHashSet<Genre> uniqueGenres = new LinkedHashSet<>();
        for (String genreStr : genreStrings) {
            try {
                uniqueGenres.add(Genre.valueOf(genreStr.trim().toUpperCase()));
            } catch (IllegalArgumentException ex) {
                throw new InvalidGenreException(genreStr);
            }
        }
        return new ArrayList<>(uniqueGenres);
    }

    /**
     * Converte lista de Genre enum para lista de strings.
     */
    private List<String> toStringList(List<Genre> genres) {
        if (genres == null) {
            return List.of();
        }
        return genres.stream().map(Genre::name).toList();
    }
}

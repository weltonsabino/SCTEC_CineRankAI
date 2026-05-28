package com.cinerankai.api.mapper;

import com.cinerankai.api.dto.request.CreateMovieRequest;
import com.cinerankai.api.dto.request.UpdateMovieRequest;
import com.cinerankai.api.dto.response.MovieRankingResponse;
import com.cinerankai.api.dto.response.MovieResponse;
import com.cinerankai.domain.model.Movie;
import org.springframework.stereotype.Component;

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
                .genre(request.getGenre())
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
                .genre(request.getGenre())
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
                .genre(movie.getGenre())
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
                .genre(movie.getGenre())
                .director(movie.getDirector())
                .releaseYear(movie.getReleaseYear())
                .rating(movie.getRating())
                .comment(movie.getComment())
                .build();
    }
}

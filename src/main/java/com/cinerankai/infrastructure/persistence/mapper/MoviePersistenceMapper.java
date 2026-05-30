package com.cinerankai.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.cinerankai.domain.model.Movie;
import com.cinerankai.infrastructure.persistence.entity.MovieEntity;

/**
 * Mapper responsável pela conversão entre o modelo de domínio Movie e a entidade JPA MovieEntity.
 */
@Component
public class MoviePersistenceMapper {

    /**
     * Converte um modelo de domínio para entidade JPA.
     *
     * @param movie modelo de domínio
     * @return entidade JPA
     */
    public MovieEntity toEntity(Movie movie) {
        return MovieEntity.builder()
                .id(movie.getId())
                .title(movie.getTitle())
                .genres(movie.getGenres())
                .director(movie.getDirector())
                .releaseYear(movie.getReleaseYear())
                .rating(movie.getRating())
                .comment(movie.getComment())
                .createdAt(movie.getCreatedAt())
                .updatedAt(movie.getUpdatedAt())
                .build();
    }

    /**
     * Converte uma entidade JPA para modelo de domínio.
     *
     * @param entity entidade JPA
     * @return modelo de domínio
     */
    public Movie toDomain(MovieEntity entity) {
        return Movie.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .genres(entity.getGenres())
                .director(entity.getDirector())
                .releaseYear(entity.getReleaseYear())
                .rating(entity.getRating())
                .comment(entity.getComment())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}

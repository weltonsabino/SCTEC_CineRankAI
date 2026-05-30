package com.cinerankai.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.cinerankai.application.port.out.DeleteMoviePort;
import com.cinerankai.application.port.out.ExistsMovieByTitleAndYearPort;
import com.cinerankai.application.port.out.FindAllMoviesPort;
import com.cinerankai.application.port.out.FindMovieByIdPort;
import com.cinerankai.application.port.out.SaveMoviePort;
import com.cinerankai.domain.model.Movie;
import com.cinerankai.infrastructure.persistence.mapper.MoviePersistenceMapper;
import com.cinerankai.infrastructure.persistence.repository.MovieJpaRepository;

/**
 * Adapter de persistência que implementa todos os ports de saída do domínio de filmes.
 * Converte entre modelo de domínio e entidade JPA via MoviePersistenceMapper.
 */
@Component
public class MoviePersistenceAdapter implements SaveMoviePort, FindMovieByIdPort,
        FindAllMoviesPort, DeleteMoviePort, ExistsMovieByTitleAndYearPort {

    private final MovieJpaRepository jpaRepository;
    private final MoviePersistenceMapper mapper;

    public MoviePersistenceAdapter(MovieJpaRepository jpaRepository, MoviePersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Movie save(Movie movie) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(movie)));
    }

    @Override
    public Optional<Movie> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Movie> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByTitleAndYear(String title, Integer releaseYear) {
        return jpaRepository.existsByTitleAndReleaseYear(title, releaseYear);
    }
}

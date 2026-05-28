package com.cinerankai.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cinerankai.infrastructure.persistence.entity.MovieEntity;

/**
 * Repositório Spring Data JPA para a entidade MovieEntity.
 * Geração automática de implementações pelo Spring Data.
 */
public interface MovieJpaRepository extends JpaRepository<MovieEntity, Long> {

    /**
     * Verifica se existe um filme com o título e ano de lançamento informados.
     *
     * @param title       título do filme
     * @param releaseYear ano de lançamento
     * @return true se existir, false caso contrário
     */
    boolean existsByTitleAndReleaseYear(String title, Integer releaseYear);
}

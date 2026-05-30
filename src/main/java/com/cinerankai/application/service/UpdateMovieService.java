package com.cinerankai.application.service;

import org.springframework.stereotype.Service;

import com.cinerankai.application.exception.DuplicateMovieException;
import com.cinerankai.application.exception.MovieNotFoundException;
import com.cinerankai.application.port.in.UpdateMovieUseCase;
import com.cinerankai.application.port.out.ExistsMovieByTitleAndYearPort;
import com.cinerankai.application.port.out.FindMovieByIdPort;
import com.cinerankai.application.port.out.SaveMoviePort;
import com.cinerankai.domain.model.Movie;

/**
 * Implementação do caso de uso de atualização de filme.
 * Verifica existência, valida duplicata com outro ID e persiste as alterações.
 */
@Service
public class UpdateMovieService implements UpdateMovieUseCase {

    private final FindMovieByIdPort findMovieByIdPort;
    private final SaveMoviePort saveMoviePort;
    private final ExistsMovieByTitleAndYearPort existsMovieByTitleAndYearPort;

    public UpdateMovieService(FindMovieByIdPort findMovieByIdPort,
                              SaveMoviePort saveMoviePort,
                              ExistsMovieByTitleAndYearPort existsMovieByTitleAndYearPort) {
        this.findMovieByIdPort = findMovieByIdPort;
        this.saveMoviePort = saveMoviePort;
        this.existsMovieByTitleAndYearPort = existsMovieByTitleAndYearPort;
    }

    @Override
    public Movie execute(Long id, Movie updatedData) {
        Movie existing = findMovieByIdPort.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));

        boolean titleOrYearChanged = !existing.getTitle().equals(updatedData.getTitle())
                || !existing.getReleaseYear().equals(updatedData.getReleaseYear());

        if (titleOrYearChanged
                && existsMovieByTitleAndYearPort.existsByTitleAndYear(
                        updatedData.getTitle(), updatedData.getReleaseYear())) {
            throw new DuplicateMovieException(
                    updatedData.getTitle(), updatedData.getReleaseYear());
        }

        existing.setTitle(updatedData.getTitle());
        existing.setGenres(updatedData.getGenres());
        existing.setDirector(updatedData.getDirector());
        existing.setReleaseYear(updatedData.getReleaseYear());
        existing.setRating(updatedData.getRating());
        existing.setComment(updatedData.getComment());

        return saveMoviePort.save(existing);
    }
}

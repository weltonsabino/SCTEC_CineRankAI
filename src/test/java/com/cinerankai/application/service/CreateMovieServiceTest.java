package com.cinerankai.application.service;

import com.cinerankai.application.exception.DuplicateMovieException;
import com.cinerankai.application.port.out.ExistsMovieByTitleAndYearPort;
import com.cinerankai.application.port.out.SaveMoviePort;
import com.cinerankai.domain.model.Genre;
import com.cinerankai.domain.model.Movie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateMovieService")
class CreateMovieServiceTest {

    @Mock
    private SaveMoviePort saveMoviePort;

    @Mock
    private ExistsMovieByTitleAndYearPort existsMovieByTitleAndYearPort;

    @InjectMocks
    private CreateMovieService createMovieService;

    private Movie movie;

    @BeforeEach
    void setUp() {
        movie = Movie.builder()
                .title("O Poderoso Chefão")
                .genres(List.of(Genre.DRAMA))
                .director("Francis Ford Coppola")
                .releaseYear(1972)
                .rating(9.5)
                .comment("Obra-prima")
                .build();
    }

    @Test
    @DisplayName("deve cadastrar filme com sucesso quando não há duplicata")
    void deveCadastrarFilmeComSucesso() {
        // Arrange
        Movie saved = Movie.builder().id(1L).title(movie.getTitle())
                .genres(movie.getGenres()).director(movie.getDirector())
                .releaseYear(movie.getReleaseYear()).rating(movie.getRating())
                .comment(movie.getComment()).build();

        when(existsMovieByTitleAndYearPort.existsByTitleAndYear(
                movie.getTitle(), movie.getReleaseYear()))
                .thenReturn(false);
        when(saveMoviePort.save(movie)).thenReturn(saved);

        // Act
        Movie result = createMovieService.execute(movie);

        // Assert
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("O Poderoso Chefão");
        verify(saveMoviePort).save(movie);
    }

    @Test
    @DisplayName("deve lançar DuplicateMovieException quando filme já existe")
    void deveLancarExcecaoQuandoFilmeDuplicado() {
        // Arrange
        when(existsMovieByTitleAndYearPort.existsByTitleAndYear(
                movie.getTitle(), movie.getReleaseYear()))
                .thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> createMovieService.execute(movie))
                .isInstanceOf(DuplicateMovieException.class)
                .hasMessageContaining("O Poderoso Chefão");

        verify(saveMoviePort, never()).save(any());
    }
}

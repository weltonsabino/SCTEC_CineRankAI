package com.cinerankai.application.service;

import com.cinerankai.application.exception.MovieNotFoundException;
import com.cinerankai.application.port.out.FindMovieByIdPort;
import com.cinerankai.domain.model.Genre;
import com.cinerankai.domain.model.Movie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetMovieService")
class GetMovieServiceTest {

    @Mock
    private FindMovieByIdPort findMovieByIdPort;

    @InjectMocks
    private GetMovieService getMovieService;

    @Test
    @DisplayName("deve retornar filme quando ID existe")
    void deveRetornarFilmeQuandoIdExiste() {
        // Arrange
        Movie movie = Movie.builder().id(1L).title("Inception")
                .genres(List.of(Genre.SCI_FI))
                .director("Christopher Nolan").releaseYear(2010).rating(9.0).build();
        when(findMovieByIdPort.findById(1L)).thenReturn(Optional.of(movie));

        // Act
        Movie result = getMovieService.execute(1L);

        // Assert
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Inception");
    }

    @Test
    @DisplayName("deve lançar MovieNotFoundException quando ID não existe")
    void deveLancarExcecaoQuandoIdNaoExiste() {
        // Arrange
        when(findMovieByIdPort.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> getMovieService.execute(99L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessageContaining("99");
    }
}

package com.cinerankai.application.service;

import com.cinerankai.application.exception.MovieNotFoundException;
import com.cinerankai.application.port.out.DeleteMoviePort;
import com.cinerankai.application.port.out.FindMovieByIdPort;
import com.cinerankai.domain.model.Movie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeleteMovieService")
class DeleteMovieServiceTest {

    @Mock
    private FindMovieByIdPort findMovieByIdPort;

    @Mock
    private DeleteMoviePort deleteMoviePort;

    @InjectMocks
    private DeleteMovieService deleteMovieService;

    @Test
    @DisplayName("deve deletar filme quando ID existe")
    void deveDeletarFilmeQuandoIdExiste() {
        // Arrange
        Movie movie = Movie.builder().id(1L).title("Matrix").build();
        when(findMovieByIdPort.findById(1L)).thenReturn(Optional.of(movie));

        // Act
        deleteMovieService.execute(1L);

        // Assert
        verify(deleteMoviePort).deleteById(1L);
    }

    @Test
    @DisplayName("deve lançar MovieNotFoundException quando ID não existe")
    void deveLancarExcecaoQuandoIdNaoExiste() {
        // Arrange
        when(findMovieByIdPort.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> deleteMovieService.execute(99L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessageContaining("99");

        verify(deleteMoviePort, never()).deleteById(99L);
    }
}

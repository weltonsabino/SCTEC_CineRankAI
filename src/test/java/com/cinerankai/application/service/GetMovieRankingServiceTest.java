package com.cinerankai.application.service;

import com.cinerankai.application.port.out.FindAllMoviesPort;
import com.cinerankai.domain.model.Movie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetMovieRankingService")
class GetMovieRankingServiceTest {

    @Mock
    private FindAllMoviesPort findAllMoviesPort;

    @InjectMocks
    private GetMovieRankingService getMovieRankingService;

    @Test
    @DisplayName("deve retornar lista vazia quando não há filmes cadastrados")
    void deveRetornarListaVaziaQuandoNaoHaFilmes() {
        // Arrange
        when(findAllMoviesPort.findAll()).thenReturn(List.of());

        // Act
        List<Movie> result = getMovieRankingService.execute();

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("deve ordenar filmes por nota decrescente")
    void deveOrdenarFilmesPorNotaDecrescente() {
        // Arrange
        Movie movieA = Movie.builder().id(1L).title("Filme A").rating(7.0).build();
        Movie movieB = Movie.builder().id(2L).title("Filme B").rating(9.5).build();
        Movie movieC = Movie.builder().id(3L).title("Filme C").rating(8.0).build();
        when(findAllMoviesPort.findAll()).thenReturn(List.of(movieA, movieB, movieC));

        // Act
        List<Movie> result = getMovieRankingService.execute();

        // Assert
        assertThat(result).hasSize(3);
        assertThat(result.get(0).getRating()).isEqualTo(9.5);
        assertThat(result.get(1).getRating()).isEqualTo(8.0);
        assertThat(result.get(2).getRating()).isEqualTo(7.0);
    }

    @Test
    @DisplayName("deve usar ID crescente como critério de desempate")
    void deveUsarIdCrescenteComoDesempate() {
        // Arrange
        Movie movieA = Movie.builder().id(3L).title("Filme A").rating(8.0).build();
        Movie movieB = Movie.builder().id(1L).title("Filme B").rating(8.0).build();
        Movie movieC = Movie.builder().id(2L).title("Filme C").rating(8.0).build();
        when(findAllMoviesPort.findAll()).thenReturn(List.of(movieA, movieB, movieC));

        // Act
        List<Movie> result = getMovieRankingService.execute();

        // Assert
        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(1).getId()).isEqualTo(2L);
        assertThat(result.get(2).getId()).isEqualTo(3L);
    }

    @Test
    @DisplayName("deve retornar único filme quando há apenas um cadastrado")
    void deveRetornarUnicoFilme() {
        // Arrange
        Movie movie = Movie.builder().id(1L).title("Único").rating(8.5).build();
        when(findAllMoviesPort.findAll()).thenReturn(List.of(movie));

        // Act
        List<Movie> result = getMovieRankingService.execute();

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Único");
    }
}

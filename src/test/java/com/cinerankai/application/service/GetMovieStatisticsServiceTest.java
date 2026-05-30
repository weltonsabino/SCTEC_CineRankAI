package com.cinerankai.application.service;

import com.cinerankai.application.port.out.FindAllMoviesPort;
import com.cinerankai.domain.model.Genre;
import com.cinerankai.domain.model.Movie;
import com.cinerankai.domain.model.MovieStatistics;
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
@DisplayName("GetMovieStatisticsService")
class GetMovieStatisticsServiceTest {

    @Mock
    private FindAllMoviesPort findAllMoviesPort;

    @InjectMocks
    private GetMovieStatisticsService getMovieStatisticsService;

    @Test
    @DisplayName("deve retornar estatísticas zeradas quando não há filmes cadastrados")
    void deveRetornarEstatisticasZeradasQuandoSemFilmes() {
        // Arrange
        when(findAllMoviesPort.findAll()).thenReturn(List.of());

        // Act
        MovieStatistics result = getMovieStatisticsService.execute();

        // Assert
        assertThat(result.getTotalMovies()).isEqualTo(0);
        assertThat(result.getAverageRating()).isEqualTo(0.0);
        assertThat(result.getBestMovie()).isNull();
        assertThat(result.getWorstMovie()).isNull();
        assertThat(result.getMoviesByGenre()).isEmpty();
    }

    @Test
    @DisplayName("deve calcular média geral corretamente")
    void deveCalcularMediaGeralCorretamente() {
        // Arrange
        Movie movieA = Movie.builder().id(1L).title("Filme A")
                .genres(List.of(Genre.DRAMA)).rating(8.0).build();
        Movie movieB = Movie.builder().id(2L).title("Filme B")
                .genres(List.of(Genre.DRAMA)).rating(9.0).build();
        when(findAllMoviesPort.findAll()).thenReturn(List.of(movieA, movieB));

        // Act
        MovieStatistics result = getMovieStatisticsService.execute();

        // Assert
        assertThat(result.getAverageRating()).isEqualTo(8.5);
    }

    @Test
    @DisplayName("deve arredondar média para 2 casas decimais")
    void deveArredondarMediaParaDuasCasasDecimais() {
        // Arrange
        Movie movieA = Movie.builder().id(1L).title("Filme A")
                .genres(List.of(Genre.DRAMA)).rating(7.0).build();
        Movie movieB = Movie.builder().id(2L).title("Filme B")
                .genres(List.of(Genre.DRAMA)).rating(8.0).build();
        Movie movieC = Movie.builder().id(3L).title("Filme C")
                .genres(List.of(Genre.DRAMA)).rating(9.0).build();
        when(findAllMoviesPort.findAll()).thenReturn(List.of(movieA, movieB, movieC));

        // Act
        MovieStatistics result = getMovieStatisticsService.execute();

        // Assert — média = 8.0 exato neste caso
        assertThat(result.getAverageRating()).isEqualTo(8.0);
    }

    @Test
    @DisplayName("deve identificar o melhor filme (maior nota)")
    void deveIdentificarMelhorFilme() {
        // Arrange
        Movie movieA = Movie.builder().id(1L).title("Filme A")
                .genres(List.of(Genre.DRAMA)).rating(7.0).build();
        Movie movieB = Movie.builder().id(2L).title("Filme B")
                .genres(List.of(Genre.ACTION)).rating(9.5).build();
        Movie movieC = Movie.builder().id(3L).title("Filme C")
                .genres(List.of(Genre.DRAMA)).rating(8.0).build();
        when(findAllMoviesPort.findAll()).thenReturn(List.of(movieA, movieB, movieC));

        // Act
        MovieStatistics result = getMovieStatisticsService.execute();

        // Assert
        assertThat(result.getBestMovie()).isNotNull();
        assertThat(result.getBestMovie().getRating()).isEqualTo(9.5);
        assertThat(result.getBestMovie().getTitle()).isEqualTo("Filme B");
    }

    @Test
    @DisplayName("deve identificar o pior filme (menor nota)")
    void deveIdentificarPiorFilme() {
        // Arrange
        Movie movieA = Movie.builder().id(1L).title("Filme A")
                .genres(List.of(Genre.DRAMA)).rating(7.0).build();
        Movie movieB = Movie.builder().id(2L).title("Filme B")
                .genres(List.of(Genre.ACTION)).rating(9.5).build();
        Movie movieC = Movie.builder().id(3L).title("Filme C")
                .genres(List.of(Genre.DRAMA)).rating(8.0).build();
        when(findAllMoviesPort.findAll()).thenReturn(List.of(movieA, movieB, movieC));

        // Act
        MovieStatistics result = getMovieStatisticsService.execute();

        // Assert
        assertThat(result.getWorstMovie()).isNotNull();
        assertThat(result.getWorstMovie().getRating()).isEqualTo(7.0);
        assertThat(result.getWorstMovie().getTitle()).isEqualTo("Filme A");
    }

    @Test
    @DisplayName("deve usar ID menor como critério de desempate no melhor filme")
    void deveUsarIdMenorComoDesempateMelhorFilme() {
        // Arrange — mesma nota, IDs diferentes
        Movie movieA = Movie.builder().id(3L).title("Filme A")
                .genres(List.of(Genre.DRAMA)).rating(9.5).build();
        Movie movieB = Movie.builder().id(1L).title("Filme B")
                .genres(List.of(Genre.DRAMA)).rating(9.5).build();
        when(findAllMoviesPort.findAll()).thenReturn(List.of(movieA, movieB));

        // Act
        MovieStatistics result = getMovieStatisticsService.execute();

        // Assert — ID menor vence o desempate
        assertThat(result.getBestMovie().getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("deve usar ID menor como critério de desempate no pior filme")
    void deveUsarIdMenorComoDesempatePiorFilme() {
        // Arrange — mesma nota, IDs diferentes
        Movie movieA = Movie.builder().id(3L).title("Filme A")
                .genres(List.of(Genre.DRAMA)).rating(5.0).build();
        Movie movieB = Movie.builder().id(1L).title("Filme B")
                .genres(List.of(Genre.DRAMA)).rating(5.0).build();
        when(findAllMoviesPort.findAll()).thenReturn(List.of(movieA, movieB));

        // Act
        MovieStatistics result = getMovieStatisticsService.execute();

        // Assert — ID menor vence o desempate
        assertThat(result.getWorstMovie().getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("deve calcular contagem de filmes por gênero")
    void deveCalcularContagemPorGenero() {
        // Arrange
        Movie movieA = Movie.builder().id(1L).title("Filme A")
                .genres(List.of(Genre.DRAMA)).rating(8.0).build();
        Movie movieB = Movie.builder().id(2L).title("Filme B")
                .genres(List.of(Genre.ACTION)).rating(7.0).build();
        Movie movieC = Movie.builder().id(3L).title("Filme C")
                .genres(List.of(Genre.DRAMA)).rating(9.0).build();
        when(findAllMoviesPort.findAll()).thenReturn(List.of(movieA, movieB, movieC));

        // Act
        MovieStatistics result = getMovieStatisticsService.execute();

        // Assert
        assertThat(result.getMoviesByGenre()).containsEntry("DRAMA", 2L);
        assertThat(result.getMoviesByGenre()).containsEntry("ACTION", 1L);
    }

    @Test
    @DisplayName("deve retornar totalMovies correto")
    void deveRetornarTotalMoviesCorreto() {
        // Arrange
        Movie movieA = Movie.builder().id(1L).title("Filme A")
                .genres(List.of(Genre.DRAMA)).rating(8.0).build();
        Movie movieB = Movie.builder().id(2L).title("Filme B")
                .genres(List.of(Genre.ACTION)).rating(7.0).build();
        when(findAllMoviesPort.findAll()).thenReturn(List.of(movieA, movieB));

        // Act
        MovieStatistics result = getMovieStatisticsService.execute();

        // Assert
        assertThat(result.getTotalMovies()).isEqualTo(2);
    }

    @Test
    @DisplayName("deve retornar estatísticas corretas para único filme cadastrado")
    void deveRetornarEstatisticasParaUnicoFilme() {
        // Arrange
        Movie movie = Movie.builder().id(1L).title("Único")
                .genres(List.of(Genre.DRAMA)).rating(8.5).build();
        when(findAllMoviesPort.findAll()).thenReturn(List.of(movie));

        // Act
        MovieStatistics result = getMovieStatisticsService.execute();

        // Assert
        assertThat(result.getTotalMovies()).isEqualTo(1);
        assertThat(result.getAverageRating()).isEqualTo(8.5);
        assertThat(result.getBestMovie().getTitle()).isEqualTo("Único");
        assertThat(result.getWorstMovie().getTitle()).isEqualTo("Único");
        assertThat(result.getMoviesByGenre()).containsEntry("DRAMA", 1L);
    }
}

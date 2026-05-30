package com.cinerankai.api.controller;

import com.cinerankai.api.dto.request.CreateMovieRequest;
import com.cinerankai.api.mapper.MovieMapper;
import com.cinerankai.application.exception.DuplicateMovieException;
import com.cinerankai.application.exception.MovieNotFoundException;
import com.cinerankai.application.port.in.CreateMovieUseCase;
import com.cinerankai.application.port.in.DeleteMovieUseCase;
import com.cinerankai.application.port.in.GetMovieRankingUseCase;
import com.cinerankai.application.port.in.GetMovieStatisticsUseCase;
import com.cinerankai.application.port.in.GetMovieUseCase;
import com.cinerankai.application.port.in.ListMoviesUseCase;
import com.cinerankai.application.port.in.UpdateMovieUseCase;
import com.cinerankai.domain.model.Genre;
import com.cinerankai.domain.model.Movie;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovieController.class)
@DisplayName("MovieController")
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CreateMovieUseCase createMovieUseCase;

    @MockBean
    private ListMoviesUseCase listMoviesUseCase;

    @MockBean
    private GetMovieUseCase getMovieUseCase;

    @MockBean
    private UpdateMovieUseCase updateMovieUseCase;

    @MockBean
    private DeleteMovieUseCase deleteMovieUseCase;

    @MockBean
    private GetMovieRankingUseCase getMovieRankingUseCase;

    @MockBean
    private GetMovieStatisticsUseCase getMovieStatisticsUseCase;

    @MockBean
    private MovieMapper movieMapper;

    private Movie buildMovie() {
        return Movie.builder()
                .id(1L)
                .title("O Poderoso Chefão")
                .genres(List.of(Genre.DRAMA))
                .director("Francis Ford Coppola")
                .releaseYear(1972)
                .rating(9.5)
                .comment("Obra-prima")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private CreateMovieRequest buildCreateRequest() {
        return CreateMovieRequest.builder()
                .title("O Poderoso Chefão")
                .genres(List.of("DRAMA"))
                .director("Francis Ford Coppola")
                .releaseYear(1972)
                .rating(9.5)
                .comment("Obra-prima")
                .build();
    }

    @Test
    @DisplayName("POST /movies deve retornar 201 quando dados válidos")
    void deveRetornar201AoCadastrarFilme() throws Exception {
        // Arrange
        Movie movie = buildMovie();
        CreateMovieRequest request = buildCreateRequest();

        when(movieMapper.toDomain(any(CreateMovieRequest.class))).thenReturn(movie);
        when(createMovieUseCase.execute(any())).thenReturn(movie);
        when(movieMapper.toResponse(any())).thenReturn(
                com.cinerankai.api.dto.response.MovieResponse.builder()
                        .id(1L).title("O Poderoso Chefão")
                        .genres(List.of("DRAMA"))
                        .director("Francis Ford Coppola").releaseYear(1972)
                        .rating(9.5).comment("Obra-prima")
                        .createdAt(movie.getCreatedAt())
                        .updatedAt(movie.getUpdatedAt())
                        .build());

        // Act & Assert
        mockMvc.perform(post("/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("O Poderoso Chefão"));
    }

    @Test
    @DisplayName("POST /movies deve retornar 400 quando título ausente")
    void deveRetornar400QuandoTituloAusente() throws Exception {
        // Arrange
        CreateMovieRequest request = CreateMovieRequest.builder()
                .genres(List.of("DRAMA")).director("Diretor")
                .releaseYear(2000).rating(8.0).build();

        // Act & Assert
        mockMvc.perform(post("/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /movies deve retornar 409 quando filme duplicado")
    void deveRetornar409QuandoFilmeDuplicado() throws Exception {
        // Arrange
        CreateMovieRequest request = buildCreateRequest();
        when(movieMapper.toDomain(any(CreateMovieRequest.class))).thenReturn(buildMovie());
        when(createMovieUseCase.execute(any()))
                .thenThrow(new DuplicateMovieException("O Poderoso Chefão", 1972));

        // Act & Assert
        mockMvc.perform(post("/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("GET /movies deve retornar 200 com lista de filmes")
    void deveRetornar200ComListaDeFilmes() throws Exception {
        // Arrange
        Movie movie = buildMovie();
        when(listMoviesUseCase.execute()).thenReturn(List.of(movie));
        when(movieMapper.toResponse(any())).thenReturn(
                com.cinerankai.api.dto.response.MovieResponse.builder()
                        .id(1L).title("O Poderoso Chefão").build());

        // Act & Assert
        mockMvc.perform(get("/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("O Poderoso Chefão"));
    }

    @Test
    @DisplayName("GET /movies/{id} deve retornar 404 quando filme não existe")
    void deveRetornar404QuandoFilmeNaoEncontrado() throws Exception {
        // Arrange
        when(getMovieUseCase.execute(99L)).thenThrow(new MovieNotFoundException(99L));

        // Act & Assert
        mockMvc.perform(get("/movies/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Filme não encontrado com id: 99"));
    }

    @Test
    @DisplayName("DELETE /movies/{id} deve retornar 204 quando filme existe")
    void deveRetornar204AoDeletarFilme() throws Exception {
        // Act & Assert
        mockMvc.perform(delete("/movies/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /movies/{id} deve retornar 404 quando filme não existe")
    void deveRetornar404AoDeletarFilmeInexistente() throws Exception {
        // Arrange
        doThrow(new MovieNotFoundException(99L)).when(deleteMovieUseCase).execute(99L);

        // Act & Assert
        mockMvc.perform(delete("/movies/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /movies/{id} deve retornar 200 quando atualização bem-sucedida")
    void deveRetornar200AoAtualizarFilme() throws Exception {
        // Arrange
        Movie movie = buildMovie();
        com.cinerankai.api.dto.request.UpdateMovieRequest request =
                com.cinerankai.api.dto.request.UpdateMovieRequest.builder()
                        .title("O Poderoso Chefão").genres(List.of("DRAMA"))
                        .director("Francis Ford Coppola").releaseYear(1972)
                        .rating(9.5).comment("Atualizado").build();

        when(movieMapper.toDomain(
                any(com.cinerankai.api.dto.request.UpdateMovieRequest.class)))
                .thenReturn(movie);
        when(updateMovieUseCase.execute(eq(1L), any())).thenReturn(movie);
        when(movieMapper.toResponse(any())).thenReturn(
                com.cinerankai.api.dto.response.MovieResponse.builder()
                        .id(1L).title("O Poderoso Chefão").build());

        // Act & Assert
        mockMvc.perform(put("/movies/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @DisplayName("GET /movies/ranking deve retornar 200 com lista ordenada por nota")
    void deveRetornar200ComRankingOrdenado() throws Exception {
        // Arrange
        Movie movieA = Movie.builder().id(1L).title("Filme A").rating(9.5).build();
        Movie movieB = Movie.builder().id(2L).title("Filme B").rating(7.0).build();

        when(getMovieRankingUseCase.execute()).thenReturn(List.of(movieA, movieB));
        when(movieMapper.toRankingResponse(movieA, 1)).thenReturn(
                com.cinerankai.api.dto.response.MovieRankingResponse.builder()
                        .position(1).id(1L).title("Filme A").rating(9.5).build());
        when(movieMapper.toRankingResponse(movieB, 2)).thenReturn(
                com.cinerankai.api.dto.response.MovieRankingResponse.builder()
                        .position(2).id(2L).title("Filme B").rating(7.0).build());

        // Act & Assert
        mockMvc.perform(get("/movies/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].position").value(1))
                .andExpect(jsonPath("$[0].title").value("Filme A"))
                .andExpect(jsonPath("$[0].rating").value(9.5))
                .andExpect(jsonPath("$[1].position").value(2))
                .andExpect(jsonPath("$[1].title").value("Filme B"));
    }

    @Test
    @DisplayName("GET /movies/ranking deve retornar 200 com lista vazia")
    void deveRetornar200ComListaVaziaNoRanking() throws Exception {
        // Arrange
        when(getMovieRankingUseCase.execute()).thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/movies/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("GET /movies/statistics deve retornar 200 com estatísticas")
    void deveRetornar200ComEstatisticas() throws Exception {
        // Arrange
        com.cinerankai.domain.model.MovieStatistics stats =
                com.cinerankai.domain.model.MovieStatistics.builder()
                        .totalMovies(2)
                        .averageRating(8.75)
                        .bestMovie(Movie.builder().id(1L).title("Filme A")
                                .rating(9.5).build())
                        .worstMovie(Movie.builder().id(2L).title("Filme B")
                                .rating(8.0).build())
                        .moviesByGenre(java.util.Map.of("DRAMA", 2L))
                        .build();

        com.cinerankai.api.dto.response.MovieStatisticsResponse response =
                com.cinerankai.api.dto.response.MovieStatisticsResponse.builder()
                        .totalMovies(2)
                        .averageRating(8.75)
                        .bestMovie(com.cinerankai.api.dto.response.MovieResponse
                                .builder()
                                .id(1L).title("Filme A").rating(9.5).build())
                        .worstMovie(com.cinerankai.api.dto.response.MovieResponse
                                .builder()
                                .id(2L).title("Filme B").rating(8.0).build())
                        .moviesByGenre(List.of(
                                com.cinerankai.api.dto.response.GenreCountResponse
                                        .builder()
                                        .genre("DRAMA").count(2L).build()))
                        .build();

        when(getMovieStatisticsUseCase.execute()).thenReturn(stats);
        when(movieMapper.toStatisticsResponse(stats)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/movies/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMovies").value(2))
                .andExpect(jsonPath("$.averageRating").value(8.75))
                .andExpect(jsonPath("$.bestMovie.title").value("Filme A"))
                .andExpect(jsonPath("$.worstMovie.title").value("Filme B"))
                .andExpect(jsonPath("$.moviesByGenre[0].genre").value("DRAMA"))
                .andExpect(jsonPath("$.moviesByGenre[0].count").value(2));
    }

    @Test
    @DisplayName("GET /movies/statistics deve retornar 200 com valores zerados")
    void deveRetornar200ComEstatisticasVazias() throws Exception {
        // Arrange
        com.cinerankai.domain.model.MovieStatistics stats =
                com.cinerankai.domain.model.MovieStatistics.builder()
                        .totalMovies(0)
                        .averageRating(0.0)
                        .bestMovie(null)
                        .worstMovie(null)
                        .moviesByGenre(java.util.Map.of())
                        .build();

        com.cinerankai.api.dto.response.MovieStatisticsResponse response =
                com.cinerankai.api.dto.response.MovieStatisticsResponse.builder()
                        .totalMovies(0)
                        .averageRating(0.0)
                        .bestMovie(null)
                        .worstMovie(null)
                        .moviesByGenre(List.of())
                        .build();

        when(getMovieStatisticsUseCase.execute()).thenReturn(stats);
        when(movieMapper.toStatisticsResponse(stats)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/movies/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMovies").value(0))
                .andExpect(jsonPath("$.averageRating").value(0.0))
                .andExpect(jsonPath("$.bestMovie").doesNotExist())
                .andExpect(jsonPath("$.worstMovie").doesNotExist())
                .andExpect(jsonPath("$.moviesByGenre").isArray())
                .andExpect(jsonPath("$.moviesByGenre").isEmpty());
    }
}

package com.cinerankai.api.exception.handler;

import com.cinerankai.api.controller.MovieController;
import com.cinerankai.api.dto.request.CreateMovieRequest;
import com.cinerankai.api.mapper.MovieMapper;
import com.cinerankai.application.exception.DuplicateMovieException;
import com.cinerankai.application.exception.InvalidGenreException;
import com.cinerankai.application.exception.MovieNotFoundException;
import com.cinerankai.application.port.in.CreateMovieUseCase;
import com.cinerankai.application.port.in.DeleteMovieUseCase;
import com.cinerankai.application.port.in.GetMovieRankingUseCase;
import com.cinerankai.application.port.in.GetMovieStatisticsUseCase;
import com.cinerankai.application.port.in.GetMovieUseCase;
import com.cinerankai.application.port.in.ListMoviesUseCase;
import com.cinerankai.application.port.in.UpdateMovieUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes do GlobalExceptionHandler via MockMvc.
 * Valida que cada tipo de exceção retorna o status HTTP e o formato ErrorResponse corretos.
 */
@WebMvcTest(MovieController.class)
@DisplayName("GlobalExceptionHandler")
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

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

    @Test
    @DisplayName("deve retornar 404 com ErrorResponse quando MovieNotFoundException for lançada")
    void deveRetornar404QuandoMovieNotFoundExceptionLancada() throws Exception {
        when(getMovieUseCase.execute(42L)).thenThrow(new MovieNotFoundException(42L));

        mockMvc.perform(get("/movies/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Filme não encontrado com id: 42"))
                .andExpect(jsonPath("$.path").value("/movies/42"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("deve retornar 409 com ErrorResponse quando DuplicateMovieException for lançada")
    void deveRetornar409QuandoDuplicateMovieExceptionLancada() throws Exception {
        when(movieMapper.toDomain(any(com.cinerankai.api.dto.request.CreateMovieRequest.class))).thenReturn(null);
        when(createMovieUseCase.execute(any()))
                .thenThrow(new DuplicateMovieException("Matrix", 1999));

        String body = """
                {
                  "title": "Matrix",
                  "genres": ["SCI_FI"],
                  "director": "Wachowski",
                  "releaseYear": 1999,
                  "rating": 9.0
                }
                """;

        mockMvc.perform(post("/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Filme já cadastrado com este título e ano: Matrix (1999)"))
                .andExpect(jsonPath("$.path").value("/movies"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("deve retornar 400 com lista de erros quando Bean Validation falhar")
    void deveRetornar400QuandoValidacaoFalhar() throws Exception {
        String bodyInvalido = """
                {
                  "genres": ["DRAMA"],
                  "director": "Diretor",
                  "releaseYear": 2000,
                  "rating": 8.0
                }
                """;

        mockMvc.perform(post("/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/movies"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("deve retornar 400 com mensagem de múltiplos campos inválidos")
    void deveRetornar400ComMultiplosCamposInvalidos() throws Exception {
        String bodyVazio = "{}";

        mockMvc.perform(post("/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyVazio))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("deve retornar 404 com ErrorResponse ao deletar filme inexistente")
    void deveRetornar404AoDeletarFilmeInexistente() throws Exception {
        doThrow(new MovieNotFoundException(99L)).when(deleteMovieUseCase).execute(99L);

        mockMvc.perform(delete("/movies/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Filme não encontrado com id: 99"))
                .andExpect(jsonPath("$.path").value("/movies/99"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("deve retornar 500 com mensagem genérica para exceções inesperadas")
    void deveRetornar500ParaExcecaoGenerica() throws Exception {
        when(getMovieUseCase.execute(1L)).thenThrow(new RuntimeException("Erro inesperado"));

        mockMvc.perform(get("/movies/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("Erro interno do servidor. Tente novamente mais tarde."))
                .andExpect(jsonPath("$.path").value("/movies/1"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("deve retornar 400 quando body da requisição for JSON malformado")
    void deveRetornar400QuandoJsonMalformado() throws Exception {
        mockMvc.perform(post("/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ invalid json }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message")
                        .value("Requisição inválida: corpo da requisição ausente ou malformado."))
                .andExpect(jsonPath("$.path").value("/movies"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("deve retornar 400 com mensagem descritiva quando gênero inválido")
    void deveRetornar400QuandoGeneroInvalido() throws Exception {
        when(movieMapper.toDomain(any(CreateMovieRequest.class)))
                .thenThrow(new InvalidGenreException("INVALIDO"));

        String body = """
                {
                  "title": "Filme Teste",
                  "genres": ["INVALIDO"],
                  "director": "Diretor",
                  "releaseYear": 2020,
                  "rating": 7.0
                }
                """;

        mockMvc.perform(post("/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.containsString("Gênero inválido: INVALIDO")))
                .andExpect(jsonPath("$.path").value("/movies"))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}

package com.cinerankai.api.controller;

import com.cinerankai.api.dto.request.CreateMovieRequest;
import com.cinerankai.api.dto.request.UpdateMovieRequest;
import com.cinerankai.api.dto.response.GenreResponse;
import com.cinerankai.api.dto.response.MovieRankingResponse;
import com.cinerankai.api.dto.response.MovieResponse;
import com.cinerankai.api.dto.response.MovieStatisticsResponse;
import com.cinerankai.api.mapper.MovieMapper;
import com.cinerankai.application.port.in.CreateMovieUseCase;
import com.cinerankai.application.port.in.DeleteMovieUseCase;
import com.cinerankai.application.port.in.GetMovieRankingUseCase;
import com.cinerankai.application.port.in.GetMovieStatisticsUseCase;
import com.cinerankai.application.port.in.GetMovieUseCase;
import com.cinerankai.application.port.in.ListMoviesUseCase;
import com.cinerankai.application.port.in.UpdateMovieUseCase;
import com.cinerankai.domain.model.Genre;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Controller REST para gerenciamento de filmes.
 * Responsabilidade: receber requests, validar entrada, delegar aos use cases e retornar responses.
 */
@RestController
@RequestMapping("/movies")
@Tag(name = "Movies",
        description = "Gerenciamento de filmes — cadastro, consulta, atualização e remoção")
public class MovieController {

    private final CreateMovieUseCase createMovieUseCase;
    private final ListMoviesUseCase listMoviesUseCase;
    private final GetMovieUseCase getMovieUseCase;
    private final UpdateMovieUseCase updateMovieUseCase;
    private final DeleteMovieUseCase deleteMovieUseCase;
    private final GetMovieRankingUseCase getMovieRankingUseCase;
    private final GetMovieStatisticsUseCase getMovieStatisticsUseCase;
    private final MovieMapper movieMapper;

    public MovieController(CreateMovieUseCase createMovieUseCase,
                           ListMoviesUseCase listMoviesUseCase,
                           GetMovieUseCase getMovieUseCase,
                           UpdateMovieUseCase updateMovieUseCase,
                           DeleteMovieUseCase deleteMovieUseCase,
                           GetMovieRankingUseCase getMovieRankingUseCase,
                           GetMovieStatisticsUseCase getMovieStatisticsUseCase,
                           MovieMapper movieMapper) {
        this.createMovieUseCase = createMovieUseCase;
        this.listMoviesUseCase = listMoviesUseCase;
        this.getMovieUseCase = getMovieUseCase;
        this.updateMovieUseCase = updateMovieUseCase;
        this.deleteMovieUseCase = deleteMovieUseCase;
        this.getMovieRankingUseCase = getMovieRankingUseCase;
        this.getMovieStatisticsUseCase = getMovieStatisticsUseCase;
        this.movieMapper = movieMapper;
    }

    @PostMapping
    @Operation(summary = "Cadastrar filme",
            description = "Registra um novo filme com sua avaliação")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Filme cadastrado com sucesso"),
            @ApiResponse(responseCode = "400",
                    description = "Dados inválidos ou campos obrigatórios ausentes"),
            @ApiResponse(responseCode = "409",
                    description = "Já existe um filme com o mesmo título e ano")
    })
    public ResponseEntity<MovieResponse> create(
            @Valid @RequestBody CreateMovieRequest request) {
        var movie = movieMapper.toDomain(request);
        var saved = createMovieUseCase.execute(movie);
        return ResponseEntity.status(HttpStatus.CREATED).body(movieMapper.toResponse(saved));
    }

    @GetMapping
    @Operation(summary = "Listar filmes",
            description = "Retorna todos os filmes cadastrados")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Lista retornada com sucesso (pode ser vazia)")
    })
    public ResponseEntity<List<MovieResponse>> listAll() {
        var movies = listMoviesUseCase.execute().stream()
                .map(movieMapper::toResponse)
                .toList();
        return ResponseEntity.ok(movies);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar filme por ID",
            description = "Retorna os detalhes de um filme específico")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Filme encontrado"),
            @ApiResponse(responseCode = "404", description = "Filme não encontrado")
    })
    public ResponseEntity<MovieResponse> getById(
            @Parameter(description = "ID do filme", required = true)
            @PathVariable Long id) {
        var movie = getMovieUseCase.execute(id);
        return ResponseEntity.ok(movieMapper.toResponse(movie));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar filme",
            description = "Atualiza todos os dados de um filme existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Filme atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Filme não encontrado"),
            @ApiResponse(responseCode = "409",
                    description = "Já existe outro filme com o mesmo título e ano")
    })
    public ResponseEntity<MovieResponse> update(
            @Parameter(description = "ID do filme", required = true)
            @PathVariable Long id,
            @Valid @RequestBody UpdateMovieRequest request) {
        var updatedData = movieMapper.toDomain(request);
        var updated = updateMovieUseCase.execute(id, updatedData);
        return ResponseEntity.ok(movieMapper.toResponse(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover filme", description = "Remove um filme do sistema")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Filme removido com sucesso"),
            @ApiResponse(responseCode = "404", description = "Filme não encontrado")
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID do filme", required = true)
            @PathVariable Long id) {
        deleteMovieUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/genres")
    @Operation(summary = "Listar gêneros disponíveis",
            description = "Retorna todos os gêneros cinematográficos aceitos pelo sistema")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de gêneros retornada")
    })
    public ResponseEntity<List<GenreResponse>> listGenres() {
        List<GenreResponse> genres = Arrays.stream(Genre.values())
                .map(g -> new GenreResponse(g.name(), g.getDisplayName()))
                .toList();
        return ResponseEntity.ok(genres);
    }

    @GetMapping("/ranking")
    @Operation(
            summary = "Ranking de filmes por nota",
            description = "Retorna todos os filmes ordenados por nota decrescente."
                    + " Em caso de empate, ordena por ID crescente (ordem de cadastro)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Ranking retornado com sucesso (pode ser lista vazia)")
    })
    public ResponseEntity<List<MovieRankingResponse>> ranking() {
        var ranked = getMovieRankingUseCase.execute();
        var response = IntStream.range(0, ranked.size())
                .mapToObj(i -> movieMapper.toRankingResponse(ranked.get(i), i + 1))
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics")
    @Operation(
            summary = "Estatísticas dos filmes",
            description = "Retorna estatísticas agregadas: total de filmes, média das notas,"
                    + " melhor e pior filme avaliado, e contagem por gênero."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Estatísticas retornadas com sucesso")
    })
    public ResponseEntity<MovieStatisticsResponse> statistics() {
        var stats = getMovieStatisticsUseCase.execute();
        return ResponseEntity.ok(movieMapper.toStatisticsResponse(stats));
    }
}

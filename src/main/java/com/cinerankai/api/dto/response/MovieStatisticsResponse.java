package com.cinerankai.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO de resposta com as estatísticas agregadas dos filmes cadastrados.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Estatísticas agregadas dos filmes cadastrados")
public class MovieStatisticsResponse {

    @Schema(description = "Total de filmes cadastrados", example = "10")
    private Integer totalMovies;

    @Schema(description = "Média aritmética das notas (2 casas decimais)", example = "7.85")
    private Double averageRating;

    @Schema(description = "Filme com a maior nota (null se não houver filmes)")
    private MovieResponse bestMovie;

    @Schema(description = "Filme com a menor nota (null se não houver filmes)")
    private MovieResponse worstMovie;

    @Schema(description = "Contagem de filmes por gênero, ordenada por quantidade decrescente")
    private List<GenreCountResponse> moviesByGenre;
}

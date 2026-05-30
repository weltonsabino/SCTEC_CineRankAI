package com.cinerankai.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * DTO auxiliar com a contagem de filmes por gênero.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Contagem de filmes por gênero")
public class GenreCountResponse {

    @Schema(description = "Nome do gênero", example = "Drama")
    private String genre;

    @Schema(description = "Quantidade de filmes neste gênero", example = "5")
    private Long count;
}

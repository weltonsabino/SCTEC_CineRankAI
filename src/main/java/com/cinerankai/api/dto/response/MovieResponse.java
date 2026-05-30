package com.cinerankai.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de saída com os dados de um filme.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados de um filme cadastrado")
public class MovieResponse {

    @Schema(description = "Identificador único do filme", example = "1")
    private Long id;

    @Schema(description = "Título do filme", example = "O Poderoso Chefão")
    private String title;

    @Schema(description = "Lista de gêneros do filme", example = "[\"ACTION\", \"THRILLER\"]")
    private List<String> genres;

    @Schema(description = "Nome do diretor", example = "Francis Ford Coppola")
    private String director;

    @Schema(description = "Ano de lançamento", example = "1972")
    private Integer releaseYear;

    @Schema(description = "Nota atribuída (0.0 a 10.0)", example = "9.5")
    private Double rating;

    @Schema(description = "Comentário sobre o filme", example = "Um clássico absoluto do cinema.")
    private String comment;

    @Schema(description = "Data e hora de cadastro")
    private LocalDateTime createdAt;

    @Schema(description = "Data e hora da última atualização")
    private LocalDateTime updatedAt;
}

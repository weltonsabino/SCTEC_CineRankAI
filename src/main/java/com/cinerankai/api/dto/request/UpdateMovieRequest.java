package com.cinerankai.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO de entrada para atualização de filme.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados para atualização de um filme existente")
public class UpdateMovieRequest {

    @NotBlank(message = "O título é obrigatório")
    @Size(max = 255, message = "O título deve ter no máximo 255 caracteres")
    @Schema(description = "Título do filme", example = "O Poderoso Chefão",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @NotEmpty(message = "Pelo menos um gênero é obrigatório")
    @Size(max = 5, message = "Um filme pode ter no máximo 5 gêneros")
    @Schema(description = "Lista de gêneros do filme (máximo 5)",
            example = "[\"ACTION\", \"THRILLER\"]",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> genres;

    @NotBlank(message = "O diretor é obrigatório")
    @Size(max = 255, message = "O nome do diretor deve ter no máximo 255 caracteres")
    @Schema(description = "Nome do diretor", example = "Francis Ford Coppola",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String director;

    @NotNull(message = "O ano de lançamento é obrigatório")
    @Min(value = 1888, message = "O ano de lançamento deve ser a partir de 1888")
    @Max(value = 2100, message = "O ano de lançamento não pode ser superior a 2100")
    @Schema(description = "Ano de lançamento do filme", example = "1972",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer releaseYear;

    @NotNull(message = "A nota é obrigatória")
    @DecimalMin(value = "0.0", message = "A nota deve ser no mínimo 0.0")
    @DecimalMax(value = "10.0", message = "A nota deve ser no máximo 10.0")
    @Schema(description = "Nota atribuída ao filme (0.0 a 10.0)", example = "9.5",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Double rating;

    @Size(max = 2000, message = "O comentário deve ter no máximo 2000 caracteres")
    @Schema(description = "Comentário opcional sobre o filme",
            example = "Um clássico absoluto do cinema.")
    private String comment;
}

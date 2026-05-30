package com.cinerankai.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * DTO de resposta com informações de um gênero disponível.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Gênero cinematográfico disponível")
public class GenreResponse {

    @Schema(description = "Valor do enum (para envio na API)", example = "ACTION")
    private String value;

    @Schema(description = "Nome de exibição do gênero", example = "Ação")
    private String label;
}

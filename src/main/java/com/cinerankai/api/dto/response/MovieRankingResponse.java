package com.cinerankai.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * DTO de resposta para o ranking de filmes.
 * Inclui a posição no ranking além dos dados básicos do filme.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovieRankingResponse {

    private Integer position;
    private Long id;
    private String title;
    private String genre;
    private String director;
    private Integer releaseYear;
    private Double rating;
    private String comment;
}

package com.cinerankai.application.port.out;

/**
 * Port de saída para verificação de duplicata de filme por título e ano.
 */
public interface ExistsMovieByTitleAndYearPort {

    /**
     * Verifica se já existe um filme com o título e ano informados.
     *
     * @param title       título do filme
     * @param releaseYear ano de lançamento
     * @return true se já existir, false caso contrário
     */
    boolean existsByTitleAndYear(String title, Integer releaseYear);
}

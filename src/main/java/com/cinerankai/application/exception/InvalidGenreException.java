package com.cinerankai.application.exception;

import com.cinerankai.domain.model.Genre;

import java.util.Arrays;

/**
 * Exceção lançada quando um gênero inválido é informado.
 */
public class InvalidGenreException extends RuntimeException {

    public InvalidGenreException(String genre) {
        super("Gênero inválido: " + genre + ". Valores aceitos: "
                + String.join(", ", Arrays.stream(Genre.values())
                        .map(Enum::name).toList()));
    }
}

package com.cinerankai.application.exception;

/**
 * Exceção lançada quando já existe um filme com o mesmo título e ano de lançamento.
 */
public class DuplicateMovieException extends RuntimeException {

    public DuplicateMovieException(String title, Integer releaseYear) {
        super("Filme já cadastrado com este título e ano: " + title + " (" + releaseYear + ")");
    }
}

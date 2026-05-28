package com.cinerankai.application.exception;

/**
 * Exceção lançada quando um filme não é encontrado pelo ID informado.
 */
public class MovieNotFoundException extends RuntimeException {

    public MovieNotFoundException(Long id) {
        super("Filme não encontrado com id: " + id);
    }
}

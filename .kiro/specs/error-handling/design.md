# Design Document

## Overview

O `error-handling` implementa um único `@ControllerAdvice` que intercepta todas as exceções lançadas pelos controllers e use cases, convertendo-as em respostas JSON padronizadas. O `ErrorResponse` é o único DTO criado neste domínio — as exceções de negócio já existem em `movie-management`.

---

## Architecture

```
Exception lançada em qualquer camada
              │
              ▼
┌─────────────────────────────────────────────────────┐
│  api/exception/handler/GlobalExceptionHandler        │
│  (@ControllerAdvice)                                 │
│                                                      │
│  @ExceptionHandler(MovieNotFoundException)           │
│  → 404 Not Found                                     │
│                                                      │
│  @ExceptionHandler(DuplicateMovieException)          │
│  → 409 Conflict                                      │
│                                                      │
│  @ExceptionHandler(MethodArgumentNotValidException)  │
│  → 400 Bad Request                                   │
│                                                      │
│  @ExceptionHandler(Exception)                        │
│  → 500 Internal Server Error                         │
└──────────────────┬──────────────────────────────────┘
                   │ retorna
                   ▼
┌─────────────────────────────────────────────────────┐
│  api/dto/response/ErrorResponse                      │
│  { timestamp, status, error, message, path }         │
└─────────────────────────────────────────────────────┘
                   │
                   ▼
         ResponseEntity<ErrorResponse>
         Content-Type: application/json
```

---

## Fluxo de Execução

**Exemplo: GET /movies/99 (filme não encontrado)**

1. `MovieController.findById(99)` chama `GetMovieUseCase.execute(99)`
2. `GetMovieService` chama `FindMovieByIdPort.findById(99)` → `Optional.empty()`
3. `GetMovieService` lança `MovieNotFoundException("Filme não encontrado com id: 99")`
4. Spring intercepta a exceção e a encaminha ao `GlobalExceptionHandler`
5. `handleMovieNotFoundException()` é invocado
6. Cria `ErrorResponse` com `status=404`, `error="Not Found"`, `message="Filme não encontrado com id: 99"`, `path="/movies/99"`
7. Retorna `ResponseEntity.status(404).body(errorResponse)`

---

## Components and Interfaces

### 1. `api/dto/response/ErrorResponse.java`

```java
package com.cinerankai.api.dto.response;

import java.time.LocalDateTime;

/**
 * DTO padronizado para respostas de erro da API.
 * Todos os erros retornam este formato JSON.
 */
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    // Construtor completo, getters (ou @Builder/@Getter via Lombok)
}
```

---

### 2. `api/exception/handler/GlobalExceptionHandler.java`

```java
package com.cinerankai.api.exception.handler;

import com.cinerankai.api.dto.response.ErrorResponse;
import com.cinerankai.application.exception.DuplicateMovieException;
import com.cinerankai.application.exception.MovieNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Handler global de exceções para todos os controllers REST.
 * Converte exceções em respostas JSON padronizadas com status HTTP adequado.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Trata filmes não encontrados → 404 Not Found.
     */
    @ExceptionHandler(MovieNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleMovieNotFoundException(
            MovieNotFoundException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI());
    }

    /**
     * Trata filmes duplicados → 409 Conflict.
     */
    @ExceptionHandler(DuplicateMovieException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateMovieException(
            DuplicateMovieException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI());
    }

    /**
     * Trata erros de validação Bean Validation → 400 Bad Request.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return buildResponse(HttpStatus.BAD_REQUEST, message, request.getRequestURI());
    }

    /**
     * Trata qualquer exceção não mapeada → 500 Internal Server Error.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno do servidor. Tente novamente mais tarde.",
                request.getRequestURI());
    }

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String message, String path) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(path)
                .build();
        return ResponseEntity.status(status).body(error);
    }
}
```

---

## Data Models

### `ErrorResponse`

| Campo | Tipo | Exemplo |
|-------|------|---------|
| `timestamp` | `LocalDateTime` | `"2026-05-26T00:30:00"` |
| `status` | `int` | `404` |
| `error` | `String` | `"Not Found"` |
| `message` | `String` | `"Filme não encontrado com id: 42"` |
| `path` | `String` | `"/movies/42"` |

---

## File Structure

```
src/main/java/com/cinerankai/
└── api/
    ├── dto/
    │   └── response/
    │       └── ErrorResponse.java                    ← novo DTO
    └── exception/
        └── handler/
            └── GlobalExceptionHandler.java           ← @RestControllerAdvice
```

---

## Error Handling

Este domínio é o próprio handler de erros. Mapeamento completo:

| Exceção | Status HTTP | Mensagem |
|---------|-------------|----------|
| `MovieNotFoundException` | `404 Not Found` | Mensagem da exceção |
| `DuplicateMovieException` | `409 Conflict` | Mensagem da exceção |
| `MethodArgumentNotValidException` | `400 Bad Request` | Lista de erros de campo |
| `Exception` (genérico) | `500 Internal Server Error` | Mensagem genérica |

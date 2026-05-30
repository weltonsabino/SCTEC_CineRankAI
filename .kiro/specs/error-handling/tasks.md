# Implementation Plan: error-handling

## Overview

Implementar o tratamento centralizado de exceções HTTP: criar o `ErrorResponse` DTO e o `GlobalExceptionHandler` com `@RestControllerAdvice` que mapeia todas as exceções de negócio e validação para respostas JSON padronizadas.

---

## Task Dependency Graph

```json
{
  "waves": [
    { "wave": 1, "tasks": ["1"] },
    { "wave": 2, "tasks": ["2"] }
  ]
}
```

---

## Tasks

### 1. Criar DTO `ErrorResponse`

- [ ] Criar `api/dto/response/ErrorResponse.java` com campos: `timestamp` (LocalDateTime), `status` (int), `error` (String), `message` (String), `path` (String)
- [ ] Adicionar `@Builder`, `@Getter`, `@NoArgsConstructor`, `@AllArgsConstructor` via Lombok

**Requirements:** 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7

---

### 2. Criar `GlobalExceptionHandler`

- [ ] Criar `api/exception/handler/GlobalExceptionHandler.java` anotado com `@RestControllerAdvice`
- [ ] Implementar `handleMovieNotFoundException(MovieNotFoundException, HttpServletRequest)` → `404 Not Found`
- [ ] Implementar `handleDuplicateMovieException(DuplicateMovieException, HttpServletRequest)` → `409 Conflict`
- [ ] Implementar `handleValidationException(MethodArgumentNotValidException, HttpServletRequest)` → `400 Bad Request` com lista de erros de campo separados por `"; "`
- [ ] Implementar `handleGenericException(Exception, HttpServletRequest)` → `500 Internal Server Error` com mensagem genérica
- [ ] Criar método privado `buildResponse(HttpStatus, String message, String path)` que constrói o `ErrorResponse` e retorna `ResponseEntity`
- [ ] Usar `HttpServletRequest.getRequestURI()` para preencher o campo `path`

**Requirements:** 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7, 2.1, 2.2, 2.3, 3.1, 3.2, 3.3, 4.1, 4.2, 4.3, 4.4, 5.1, 5.2, 5.3, 5.4

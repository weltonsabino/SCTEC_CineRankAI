# Design Document

## Overview

O `movie-management` implementa o CRUD completo de filmes seguindo Clean Architecture + Hexagonal. O fluxo parte do `MovieController` (adapter de entrada), passa pelos use cases (application), acessa o domínio puro (`Movie`) e persiste via adapter de saída (`MoviePersistenceAdapter` → `MovieJpaRepository`).

Nenhuma camada interna conhece detalhes de HTTP ou JPA — toda comunicação entre camadas é feita via interfaces (ports) e DTOs.

---

## Architecture

```
HTTP Request
     │
     ▼
┌─────────────────────────────────────────────────────┐
│  adapter/in/web                                      │
│  MovieController                                     │
│  CreateMovieRequest / UpdateMovieRequest             │
│  MovieResponse / MovieMapper (DTO ↔ Domain)          │
└──────────────────┬──────────────────────────────────┘
                   │ chama interface (port/in)
                   ▼
┌─────────────────────────────────────────────────────┐
│  application/port/in                                 │
│  CreateMovieUseCase / GetMovieUseCase                │
│  UpdateMovieUseCase / DeleteMovieUseCase             │
│  ListMoviesUseCase                                   │
├─────────────────────────────────────────────────────┤
│  application/service                                 │
│  CreateMovieService / GetMovieService                │
│  UpdateMovieService / DeleteMovieService             │
│  ListMoviesService                                   │
└──────────────────┬──────────────────────────────────┘
                   │ chama interface (port/out)
                   ▼
┌─────────────────────────────────────────────────────┐
│  application/port/out                                │
│  SaveMoviePort / FindMovieByIdPort                   │
│  FindAllMoviesPort / DeleteMoviePort                 │
│  ExistsMovieByTitleAndYearPort                       │
└──────────────────┬──────────────────────────────────┘
                   │ implementado por
                   ▼
┌─────────────────────────────────────────────────────┐
│  infrastructure/persistence                          │
│  MoviePersistenceAdapter (implementa todos os ports) │
│  MovieJpaRepository (Spring Data JPA)                │
│  MovieEntity (entidade JPA)                          │
│  MoviePersistenceMapper (Entity ↔ Domain)            │
└─────────────────────────────────────────────────────┘
                   │
                   ▼
              H2 Database
```

---

## Fluxo de Execução

**Exemplo: POST /movies (cadastrar filme)**

1. `MovieController.create()` recebe `CreateMovieRequest` validado com `@Valid`
2. `MovieMapper.toDomain(request)` converte DTO → `Movie` (domínio)
3. `CreateMovieUseCase.execute(movie)` é chamado
4. `CreateMovieService` verifica duplicata via `ExistsMovieByTitleAndYearPort`
5. Se duplicata → lança `DuplicateMovieException`
6. `SaveMoviePort.save(movie)` persiste o filme
7. `MoviePersistenceAdapter` converte `Movie` → `MovieEntity` via `MoviePersistenceMapper`
8. `MovieJpaRepository.save(entity)` persiste no H2
9. Retorna `MovieEntity` → `Movie` → `MovieResponse`
10. Controller retorna `ResponseEntity.status(201).body(movieResponse)`

---

## Components and Interfaces

### 1. `domain/model/Movie.java`

```java
package com.cinerankai.domain.model;

import java.time.LocalDateTime;

/**
 * Modelo de domínio puro representando um filme avaliado.
 * Sem anotações de framework — regras de negócio puras.
 */
public class Movie {

    private Long id;
    private String title;
    private String genre;
    private String director;
    private Integer releaseYear;
    private Double rating;
    private String comment;
    private LocalDateTime createdAt;

    // Construtor completo, getters e setters (ou @Builder via Lombok na implementação)
}
```

---

### 2. `application/port/in/CreateMovieUseCase.java`

```java
package com.cinerankai.application.port.in;

import com.cinerankai.domain.model.Movie;

/**
 * Port de entrada para o caso de uso de cadastro de filme.
 */
public interface CreateMovieUseCase {

    /**
     * Cadastra um novo filme no sistema.
     *
     * @param movie dados do filme a ser cadastrado
     * @return filme cadastrado com ID gerado
     * @throws com.cinerankai.application.exception.DuplicateMovieException se já existir filme com mesmo título e ano
     */
    Movie execute(Movie movie);
}
```

---

### 3. `application/port/out/SaveMoviePort.java`

```java
package com.cinerankai.application.port.out;

import com.cinerankai.domain.model.Movie;

/**
 * Port de saída para persistência de filme.
 */
public interface SaveMoviePort {

    /**
     * Persiste um filme no repositório.
     *
     * @param movie filme a ser salvo
     * @return filme salvo com ID gerado
     */
    Movie save(Movie movie);
}
```

---

### 4. `application/service/CreateMovieService.java`

```java
package com.cinerankai.application.service;

import com.cinerankai.application.exception.DuplicateMovieException;
import com.cinerankai.application.port.in.CreateMovieUseCase;
import com.cinerankai.application.port.out.ExistsMovieByTitleAndYearPort;
import com.cinerankai.application.port.out.SaveMoviePort;
import com.cinerankai.domain.model.Movie;
import org.springframework.stereotype.Service;

/**
 * Implementação do caso de uso de cadastro de filme.
 * Valida duplicatas e delega a persistência ao port de saída.
 */
@Service
public class CreateMovieService implements CreateMovieUseCase {

    private final SaveMoviePort saveMoviePort;
    private final ExistsMovieByTitleAndYearPort existsMovieByTitleAndYearPort;

    public CreateMovieService(SaveMoviePort saveMoviePort,
                               ExistsMovieByTitleAndYearPort existsMovieByTitleAndYearPort) {
        this.saveMoviePort = saveMoviePort;
        this.existsMovieByTitleAndYearPort = existsMovieByTitleAndYearPort;
    }

    @Override
    public Movie execute(Movie movie) {
        if (existsMovieByTitleAndYearPort.existsByTitleAndYear(movie.getTitle(), movie.getReleaseYear())) {
            throw new DuplicateMovieException(movie.getTitle(), movie.getReleaseYear());
        }
        return saveMoviePort.save(movie);
    }
}
```

---

### 5. `api/controller/MovieController.java`

```java
package com.cinerankai.api.controller;

import com.cinerankai.api.dto.request.CreateMovieRequest;
import com.cinerankai.api.dto.response.MovieResponse;
import com.cinerankai.api.mapper.MovieMapper;
import com.cinerankai.application.port.in.CreateMovieUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller REST para gerenciamento de filmes.
 * Responsabilidade: receber requests, validar entrada, delegar aos use cases e retornar responses.
 */
@RestController
@RequestMapping("/movies")
@Tag(name = "Movies", description = "Gerenciamento de filmes")
public class MovieController {

    private final CreateMovieUseCase createMovieUseCase;
    private final MovieMapper movieMapper;

    public MovieController(CreateMovieUseCase createMovieUseCase, MovieMapper movieMapper) {
        this.createMovieUseCase = createMovieUseCase;
        this.movieMapper = movieMapper;
    }

    @PostMapping
    @Operation(summary = "Cadastrar filme")
    @ApiResponse(responseCode = "201", description = "Filme cadastrado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "409", description = "Filme já cadastrado")
    public ResponseEntity<MovieResponse> create(@Valid @RequestBody CreateMovieRequest request) {
        var movie = movieMapper.toDomain(request);
        var saved = createMovieUseCase.execute(movie);
        return ResponseEntity.status(HttpStatus.CREATED).body(movieMapper.toResponse(saved));
    }
}
```

---

### 6. `infrastructure/persistence/MoviePersistenceAdapter.java`

```java
package com.cinerankai.infrastructure.persistence;

import com.cinerankai.application.port.out.*;
import com.cinerankai.domain.model.Movie;
import com.cinerankai.infrastructure.persistence.mapper.MoviePersistenceMapper;
import com.cinerankai.infrastructure.persistence.repository.MovieJpaRepository;
import org.springframework.stereotype.Component;

/**
 * Adapter de persistência que implementa todos os ports de saída do domínio de filmes.
 * Converte entre modelo de domínio e entidade JPA.
 */
@Component
public class MoviePersistenceAdapter implements SaveMoviePort, FindMovieByIdPort,
        FindAllMoviesPort, DeleteMoviePort, ExistsMovieByTitleAndYearPort {

    private final MovieJpaRepository jpaRepository;
    private final MoviePersistenceMapper mapper;

    public MoviePersistenceAdapter(MovieJpaRepository jpaRepository, MoviePersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Movie save(Movie movie) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(movie)));
    }

    // demais implementações dos ports
}
```

---

## Data Models

### `CreateMovieRequest`

| Campo | Tipo | Validação |
|-------|------|-----------|
| `title` | `String` | `@NotBlank` |
| `genre` | `String` | `@NotBlank` |
| `director` | `String` | `@NotBlank` |
| `releaseYear` | `Integer` | `@NotNull`, `@Min(1888)`, `@Max(ano atual)` |
| `rating` | `Double` | `@NotNull`, `@Min(0)`, `@Max(10)` |
| `comment` | `String` | opcional |

### `MovieResponse`

| Campo | Tipo |
|-------|------|
| `id` | `Long` |
| `title` | `String` |
| `genre` | `String` |
| `director` | `String` |
| `releaseYear` | `Integer` |
| `rating` | `Double` |
| `comment` | `String` |
| `createdAt` | `LocalDateTime` |

### `MovieEntity` (JPA)

| Campo | Tipo | Anotação |
|-------|------|----------|
| `id` | `Long` | `@Id @GeneratedValue` |
| `title` | `String` | `@Column(nullable=false)` |
| `genre` | `String` | `@Column(nullable=false)` |
| `director` | `String` | `@Column(nullable=false)` |
| `releaseYear` | `Integer` | `@Column(nullable=false)` |
| `rating` | `Double` | `@Column(nullable=false)` |
| `comment` | `String` | `@Column` |
| `createdAt` | `LocalDateTime` | `@Column` |

---

## File Structure

```
src/main/java/com/cinerankai/
├── api/
│   ├── controller/
│   │   └── MovieController.java
│   ├── dto/
│   │   ├── request/
│   │   │   ├── CreateMovieRequest.java
│   │   │   └── UpdateMovieRequest.java
│   │   └── response/
│   │       └── MovieResponse.java
│   └── mapper/
│       └── MovieMapper.java
├── application/
│   ├── port/
│   │   ├── in/
│   │   │   ├── CreateMovieUseCase.java
│   │   │   ├── GetMovieUseCase.java
│   │   │   ├── UpdateMovieUseCase.java
│   │   │   ├── DeleteMovieUseCase.java
│   │   │   └── ListMoviesUseCase.java
│   │   └── out/
│   │       ├── SaveMoviePort.java
│   │       ├── FindMovieByIdPort.java
│   │       ├── FindAllMoviesPort.java
│   │       ├── DeleteMoviePort.java
│   │       └── ExistsMovieByTitleAndYearPort.java
│   ├── service/
│   │   ├── CreateMovieService.java
│   │   ├── GetMovieService.java
│   │   ├── UpdateMovieService.java
│   │   ├── DeleteMovieService.java
│   │   └── ListMoviesService.java
│   └── exception/
│       ├── MovieNotFoundException.java
│       └── DuplicateMovieException.java
├── domain/
│   └── model/
│       └── Movie.java
└── infrastructure/
    └── persistence/
        ├── MoviePersistenceAdapter.java
        ├── entity/
        │   └── MovieEntity.java
        ├── repository/
        │   └── MovieJpaRepository.java
        └── mapper/
            └── MoviePersistenceMapper.java
```

---

## Error Handling

| Situação | Comportamento |
|----------|---------------|
| Campo obrigatório ausente | `400 Bad Request` — tratado pelo `@ControllerAdvice` (domínio `error-handling`) |
| `rating` fora do intervalo [0, 10] | `400 Bad Request` |
| `releaseYear` inválido | `400 Bad Request` |
| Filme não encontrado por ID | `404 Not Found` — `MovieNotFoundException` lançada no service |
| Filme duplicado (título + ano) | `409 Conflict` — `DuplicateMovieException` lançada no service |

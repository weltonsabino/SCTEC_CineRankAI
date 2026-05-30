# Design Document

## Overview

O `movie-statistics` é um domínio de leitura pura. Reutiliza `FindAllMoviesPort` do `movie-management`, aplica cálculos em memória via Java Streams e retorna um único DTO agregado `MovieStatisticsResponse`. Expõe um único endpoint `GET /movies/statistics`.

Não há nova infraestrutura de persistência — apenas um novo use case, novos DTOs de response e um novo método no controller existente.

---

## Architecture

```
GET /movies/statistics
        │
        ▼
┌─────────────────────────────────────────────────────┐
│  api/controller/MovieController                      │
│  (novo método: statistics())                         │
│  MovieStatisticsMapper (cálculos → DTOs)             │
└──────────────────┬──────────────────────────────────┘
                   │ chama
                   ▼
┌─────────────────────────────────────────────────────┐
│  application/port/in/GetMovieStatisticsUseCase       │
├─────────────────────────────────────────────────────┤
│  application/service/GetMovieStatisticsService       │
│  - busca todos via FindAllMoviesPort                 │
│  - calcula: total, média, melhor, pior, por gênero   │
│  - retorna MovieStatistics (modelo de domínio)       │
└──────────────────┬──────────────────────────────────┘
                   │ reutiliza port existente
                   ▼
┌─────────────────────────────────────────────────────┐
│  application/port/out/FindAllMoviesPort              │
│  (já implementado por MoviePersistenceAdapter)       │
└─────────────────────────────────────────────────────┘
```

---

## Fluxo de Execução

1. `MovieController.statistics()` recebe `GET /movies/statistics`
2. Chama `GetMovieStatisticsUseCase.execute()`
3. `GetMovieStatisticsService` chama `FindAllMoviesPort.findAll()` → `List<Movie>`
4. Se lista vazia → retorna `MovieStatistics` com valores zerados/nulos
5. Calcula `totalMovies = movies.size()`
6. Calcula `averageRating` via `movies.stream().mapToDouble(Movie::getRating).average()`
7. Calcula `bestMovie` via `movies.stream().max(Comparator.comparingDouble(Movie::getRating).thenComparing(Comparator.comparingLong(Movie::getId).reversed()))`
8. Calcula `worstMovie` via `movies.stream().min(...)` com mesma lógica
9. Calcula `moviesByGenre` via `Collectors.groupingBy(Movie::getGenre, Collectors.counting())`
10. Retorna `MovieStatistics` → controller converte para `MovieStatisticsResponse`

---

## Components and Interfaces

### 1. `domain/model/MovieStatistics.java`

```java
package com.cinerankai.domain.model;

import java.util.List;
import java.util.Map;

/**
 * Modelo de domínio com as estatísticas calculadas sobre os filmes.
 * Sem anotações de framework.
 */
public class MovieStatistics {

    private Integer totalMovies;
    private Double averageRating;
    private Movie bestMovie;
    private Movie worstMovie;
    private Map<String, Long> moviesByGenre;

    // Construtor, getters (ou @Builder via Lombok na implementação)
}
```

---

### 2. `application/port/in/GetMovieStatisticsUseCase.java`

```java
package com.cinerankai.application.port.in;

import com.cinerankai.domain.model.MovieStatistics;

/**
 * Port de entrada para o caso de uso de estatísticas de filmes.
 */
public interface GetMovieStatisticsUseCase {

    /**
     * Calcula e retorna as estatísticas agregadas dos filmes cadastrados.
     *
     * @return estatísticas calculadas; valores zerados/nulos se não houver filmes
     */
    MovieStatistics execute();
}
```

---

### 3. `application/service/GetMovieStatisticsService.java`

```java
package com.cinerankai.application.service;

import com.cinerankai.application.port.in.GetMovieStatisticsUseCase;
import com.cinerankai.application.port.out.FindAllMoviesPort;
import com.cinerankai.domain.model.Movie;
import com.cinerankai.domain.model.MovieStatistics;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementação do caso de uso de estatísticas.
 * Todos os cálculos são feitos em memória via Java Streams.
 */
@Service
public class GetMovieStatisticsService implements GetMovieStatisticsUseCase {

    private final FindAllMoviesPort findAllMoviesPort;

    public GetMovieStatisticsService(FindAllMoviesPort findAllMoviesPort) {
        this.findAllMoviesPort = findAllMoviesPort;
    }

    @Override
    public MovieStatistics execute() {
        List<Movie> movies = findAllMoviesPort.findAll();

        if (movies.isEmpty()) {
            return emptyStatistics();
        }

        double averageRating = Math.round(
            movies.stream().mapToDouble(Movie::getRating).average().orElse(0.0) * 100.0
        ) / 100.0;

        Comparator<Movie> byRatingThenId = Comparator
                .comparingDouble(Movie::getRating)
                .thenComparing(Comparator.comparingLong(Movie::getId).reversed());

        Movie bestMovie = movies.stream().max(byRatingThenId).orElse(null);
        Movie worstMovie = movies.stream().min(byRatingThenId).orElse(null);

        Map<String, Long> byGenre = movies.stream()
                .collect(Collectors.groupingBy(Movie::getGenre, Collectors.counting()));

        return MovieStatistics.builder()
                .totalMovies(movies.size())
                .averageRating(averageRating)
                .bestMovie(bestMovie)
                .worstMovie(worstMovie)
                .moviesByGenre(byGenre)
                .build();
    }

    private MovieStatistics emptyStatistics() {
        return MovieStatistics.builder()
                .totalMovies(0)
                .averageRating(0.0)
                .bestMovie(null)
                .worstMovie(null)
                .moviesByGenre(Map.of())
                .build();
    }
}
```

---

### 4. `api/dto/response/MovieStatisticsResponse.java`

```java
package com.cinerankai.api.dto.response;

import java.util.List;

/**
 * DTO de resposta com as estatísticas agregadas dos filmes.
 */
public class MovieStatisticsResponse {

    private Integer totalMovies;
    private Double averageRating;
    private MovieResponse bestMovie;
    private MovieResponse worstMovie;
    private List<GenreCountResponse> moviesByGenre;

    // Construtor, getters (ou @Builder/@Getter via Lombok)
}
```

---

### 5. `api/dto/response/GenreCountResponse.java`

```java
package com.cinerankai.api.dto.response;

/**
 * DTO auxiliar com a contagem de filmes por gênero.
 */
public class GenreCountResponse {

    private String genre;
    private Long count;

    // Construtor, getters (ou @Builder/@Getter via Lombok)
}
```

---

## Data Models

### `MovieStatisticsResponse`

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `totalMovies` | `Integer` | Total de filmes cadastrados |
| `averageRating` | `Double` | Média das notas (2 casas decimais) |
| `bestMovie` | `MovieResponse` | Filme com maior nota (null se vazio) |
| `worstMovie` | `MovieResponse` | Filme com menor nota (null se vazio) |
| `moviesByGenre` | `List<GenreCountResponse>` | Contagem por gênero, ordenada por count DESC |

### `GenreCountResponse`

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `genre` | `String` | Nome do gênero |
| `count` | `Long` | Quantidade de filmes neste gênero |

---

## File Structure

```
src/main/java/com/cinerankai/
├── api/
│   ├── controller/
│   │   └── MovieController.java              ← adicionar método statistics()
│   ├── dto/
│   │   └── response/
│   │       ├── MovieStatisticsResponse.java  ← novo DTO
│   │       └── GenreCountResponse.java       ← novo DTO auxiliar
│   └── mapper/
│       └── MovieMapper.java                  ← adicionar toStatisticsResponse()
├── application/
│   ├── port/
│   │   └── in/
│   │       └── GetMovieStatisticsUseCase.java ← novo port
│   └── service/
│       └── GetMovieStatisticsService.java    ← novo service
└── domain/
    └── model/
        └── MovieStatistics.java              ← novo modelo de domínio
```

---

## Error Handling

| Situação | Comportamento |
|----------|---------------|
| Nenhum filme cadastrado | `200 OK` com valores zerados/nulos — não é erro |
| Falha na consulta ao banco | `500 Internal Server Error` — tratado pelo `@ControllerAdvice` genérico |

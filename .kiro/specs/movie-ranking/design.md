# Design Document

## Overview

O `movie-ranking` é um domínio de leitura pura. Reutiliza o `FindAllMoviesPort` já definido em `movie-management` para buscar todos os filmes e aplica ordenação em memória no service. Expõe um único endpoint `GET /movies/ranking` que retorna a lista ordenada com posição calculada.

Não há nova entidade JPA, novo repositório ou nova tabela — apenas um novo use case, um novo DTO de response e um novo método no controller existente.

---

## Architecture

```
GET /movies/ranking
        │
        ▼
┌─────────────────────────────────────────────────────┐
│  api/controller/MovieController                      │
│  (novo método: ranking())                            │
│  MovieRankingMapper (Movie → MovieRankingResponse)   │
└──────────────────┬──────────────────────────────────┘
                   │ chama
                   ▼
┌─────────────────────────────────────────────────────┐
│  application/port/in/GetMovieRankingUseCase          │
├─────────────────────────────────────────────────────┤
│  application/service/GetMovieRankingService          │
│  - busca todos via FindAllMoviesPort                 │
│  - ordena por rating DESC, id ASC                    │
│  - atribui posição sequencial                        │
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

1. `MovieController.ranking()` recebe `GET /movies/ranking`
2. Chama `GetMovieRankingUseCase.execute()`
3. `GetMovieRankingService` chama `FindAllMoviesPort.findAll()` → lista de `Movie`
4. Ordena a lista: `Comparator.comparingDouble(Movie::getRating).reversed().thenComparingLong(Movie::getId)`
5. Itera a lista ordenada atribuindo `position = index + 1`
6. Retorna `List<Movie>` ordenada (posição é calculada no mapper ou no service)
7. `MovieRankingMapper.toRankingResponse(movie, position)` converte cada item
8. Controller retorna `ResponseEntity.ok(rankingList)`

---

## Components and Interfaces

### 1. `application/port/in/GetMovieRankingUseCase.java`

```java
package com.cinerankai.application.port.in;

import com.cinerankai.domain.model.Movie;
import java.util.List;

/**
 * Port de entrada para o caso de uso de geração do ranking de filmes.
 * Retorna filmes ordenados por nota decrescente com posição calculada.
 */
public interface GetMovieRankingUseCase {

    /**
     * Retorna todos os filmes ordenados por nota decrescente.
     * Em caso de empate, ordena por ID crescente.
     *
     * @return lista de filmes ordenada para o ranking
     */
    List<Movie> execute();
}
```

---

### 2. `application/service/GetMovieRankingService.java`

```java
package com.cinerankai.application.service;

import com.cinerankai.application.port.in.GetMovieRankingUseCase;
import com.cinerankai.application.port.out.FindAllMoviesPort;
import com.cinerankai.domain.model.Movie;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Implementação do caso de uso de ranking.
 * Busca todos os filmes e os ordena por nota decrescente.
 * Critério de desempate: ID crescente (ordem de cadastro).
 */
@Service
public class GetMovieRankingService implements GetMovieRankingUseCase {

    private final FindAllMoviesPort findAllMoviesPort;

    public GetMovieRankingService(FindAllMoviesPort findAllMoviesPort) {
        this.findAllMoviesPort = findAllMoviesPort;
    }

    @Override
    public List<Movie> execute() {
        return findAllMoviesPort.findAll()
                .stream()
                .sorted(Comparator.comparingDouble(Movie::getRating)
                        .reversed()
                        .thenComparingLong(Movie::getId))
                .toList();
    }
}
```

---

### 3. `api/dto/response/MovieRankingResponse.java`

```java
package com.cinerankai.api.dto.response;

/**
 * DTO de resposta para o ranking de filmes.
 * Inclui a posição do filme no ranking além dos dados básicos.
 */
public class MovieRankingResponse {

    private Integer position;
    private Long id;
    private String title;
    private String genre;
    private String director;
    private Integer releaseYear;
    private Double rating;
    private String comment;

    // Construtor, getters (ou @Builder/@Getter via Lombok na implementação)
}
```

---

### 4. Adição ao `MovieController` — método `ranking()`

```java
// Adicionado ao MovieController existente

@GetMapping("/ranking")
@Operation(summary = "Ranking de filmes por nota")
@ApiResponse(responseCode = "200", description = "Ranking retornado com sucesso")
public ResponseEntity<List<MovieRankingResponse>> ranking() {
    List<Movie> ranked = getMovieRankingUseCase.execute();
    List<MovieRankingResponse> response = IntStream.range(0, ranked.size())
            .mapToObj(i -> movieMapper.toRankingResponse(ranked.get(i), i + 1))
            .toList();
    return ResponseEntity.ok(response);
}
```

---

## Data Models

### `MovieRankingResponse`

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `position` | `Integer` | Posição no ranking (começa em 1) |
| `id` | `Long` | ID do filme |
| `title` | `String` | Título do filme |
| `genre` | `String` | Gênero |
| `director` | `String` | Diretor |
| `releaseYear` | `Integer` | Ano de lançamento |
| `rating` | `Double` | Nota (0–10) |
| `comment` | `String` | Comentário opcional |

---

## File Structure

```
src/main/java/com/cinerankai/
├── api/
│   ├── controller/
│   │   └── MovieController.java          ← adicionar método ranking()
│   ├── dto/
│   │   └── response/
│   │       └── MovieRankingResponse.java ← novo DTO
│   └── mapper/
│       └── MovieMapper.java              ← adicionar toRankingResponse()
└── application/
    ├── port/
    │   └── in/
    │       └── GetMovieRankingUseCase.java ← novo port
    └── service/
        └── GetMovieRankingService.java    ← novo service
```

---

## Error Handling

| Situação | Comportamento |
|----------|---------------|
| Nenhum filme cadastrado | `200 OK` com lista vazia `[]` — não é erro |
| Falha na consulta ao banco | `500 Internal Server Error` — tratado pelo `@ControllerAdvice` genérico |

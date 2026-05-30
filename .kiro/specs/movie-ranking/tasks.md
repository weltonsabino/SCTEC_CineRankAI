# Implementation Plan: movie-ranking

## Overview

Implementar o endpoint `GET /movies/ranking` que retorna filmes ordenados por nota decrescente com posição calculada. Reutiliza `FindAllMoviesPort` do domínio `movie-management` — não cria nova infraestrutura de persistência.

---

## Task Dependency Graph

```json
{
  "waves": [
    { "wave": 1, "tasks": ["1"] },
    { "wave": 2, "tasks": ["2"] },
    { "wave": 3, "tasks": ["3"] }
  ]
}
```

---

## Tasks

### 1. Criar port de entrada e service de ranking

- [ ] Criar `application/port/in/GetMovieRankingUseCase.java` com método `List<Movie> execute()`
- [ ] Criar `application/service/GetMovieRankingService.java` implementando `GetMovieRankingUseCase`
- [ ] Injetar `FindAllMoviesPort` via construtor em `GetMovieRankingService`
- [ ] Implementar ordenação: `Comparator.comparingDouble(Movie::getRating).reversed().thenComparingLong(Movie::getId)`
- [ ] Retornar lista imutável com `toList()`

**Requirements:** 1.1, 1.2, 1.3, 1.4, 2.1, 2.2, 2.3

---

### 2. Criar DTO `MovieRankingResponse`

- [ ] Criar `api/dto/response/MovieRankingResponse.java` com campos: `position` (Integer), `id` (Long), `title`, `genre`, `director`, `releaseYear`, `rating`, `comment`
- [ ] Adicionar `@Builder`, `@Getter`, `@AllArgsConstructor`, `@NoArgsConstructor` via Lombok
- [ ] Adicionar método `toRankingResponse(Movie movie, int position)` ao `MovieMapper` existente

**Requirements:** 1.5, 1.6

---

### 3. Adicionar endpoint de ranking ao `MovieController`

- [ ] Injetar `GetMovieRankingUseCase` via construtor no `MovieController` existente
- [ ] Adicionar método `ranking()` mapeado para `GET /movies/ranking`
- [ ] Usar `IntStream.range` para calcular posição e mapear para `MovieRankingResponse`
- [ ] Anotar com `@Operation(summary = "Ranking de filmes por nota")` e `@ApiResponse(responseCode = "200")`
- [ ] Retornar `ResponseEntity<List<MovieRankingResponse>>` com status `200 OK`

**Requirements:** 1.1, 1.2, 1.5, 1.6, 2.1

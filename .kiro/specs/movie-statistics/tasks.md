# Implementation Plan: movie-statistics

## Overview

Implementar o endpoint `GET /movies/statistics` que retorna métricas agregadas: total de filmes, média das notas, melhor e pior filme, e contagem por gênero. Reutiliza `FindAllMoviesPort` — sem nova infraestrutura de persistência.

---

## Task Dependency Graph

```json
{
  "waves": [
    { "wave": 1, "tasks": ["1", "2"] },
    { "wave": 2, "tasks": ["3"] },
    { "wave": 3, "tasks": ["4"] }
  ]
}
```

---

## Tasks

### 1. Criar modelo de domínio `MovieStatistics`

- [ ] Criar `domain/model/MovieStatistics.java` com campos: `totalMovies` (Integer), `averageRating` (Double), `bestMovie` (Movie), `worstMovie` (Movie), `moviesByGenre` (Map<String, Long>)
- [ ] Adicionar `@Builder`, `@Getter`, `@NoArgsConstructor`, `@AllArgsConstructor` via Lombok
- [ ] Garantir que a classe não tenha nenhuma anotação JPA ou Spring

**Requirements:** 1.2, 2.2, 2.3, 2.4, 2.5, 2.6

---

### 2. Criar DTOs de response

- [ ] Criar `api/dto/response/MovieStatisticsResponse.java` com campos: `totalMovies`, `averageRating`, `bestMovie` (MovieResponse), `worstMovie` (MovieResponse), `moviesByGenre` (List<GenreCountResponse>)
- [ ] Criar `api/dto/response/GenreCountResponse.java` com campos: `genre` (String), `count` (Long)
- [ ] Adicionar `@Builder`, `@Getter`, `@AllArgsConstructor`, `@NoArgsConstructor` em ambos via Lombok

**Requirements:** 1.2, 1.3, 1.4, 1.5, 1.6, 1.7

---

### 3. Criar port de entrada e service de estatísticas

- [ ] Criar `application/port/in/GetMovieStatisticsUseCase.java` com método `MovieStatistics execute()`
- [ ] Criar `application/service/GetMovieStatisticsService.java` implementando `GetMovieStatisticsUseCase`
- [ ] Injetar `FindAllMoviesPort` via construtor
- [ ] Implementar cálculo de `totalMovies` com `movies.size()`
- [ ] Implementar cálculo de `averageRating` com `mapToDouble().average()` arredondado para 2 casas decimais
- [ ] Implementar `bestMovie` com `stream().max(Comparator.comparingDouble(Movie::getRating)...)`
- [ ] Implementar `worstMovie` com `stream().min(...)` com mesma lógica de desempate por ID
- [ ] Implementar `moviesByGenre` com `Collectors.groupingBy(Movie::getGenre, Collectors.counting())`
- [ ] Implementar método `emptyStatistics()` para retornar valores zerados quando lista estiver vazia

**Requirements:** 1.1, 1.3, 1.4, 1.5, 1.6, 1.7, 2.1, 2.2, 2.3, 2.4, 2.5, 2.6, 3.1, 3.2

---

### 4. Adicionar mapper e endpoint de estatísticas ao `MovieController`

- [ ] Adicionar método `toStatisticsResponse(MovieStatistics stats)` ao `MovieMapper` existente — converte `MovieStatistics` para `MovieStatisticsResponse`, incluindo conversão de `moviesByGenre` (Map → List<GenreCountResponse> ordenada por count DESC)
- [ ] Injetar `GetMovieStatisticsUseCase` via construtor no `MovieController` existente
- [ ] Adicionar método `statistics()` mapeado para `GET /movies/statistics`
- [ ] Anotar com `@Operation(summary = "Estatísticas dos filmes")` e `@ApiResponse(responseCode = "200")`
- [ ] Retornar `ResponseEntity<MovieStatisticsResponse>` com status `200 OK`

**Requirements:** 1.1, 1.2, 1.7, 2.1, 3.1

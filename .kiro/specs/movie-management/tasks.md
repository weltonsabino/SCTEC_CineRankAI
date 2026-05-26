# Implementation Plan: movie-management

## Overview

Implementar o CRUD completo de filmes seguindo Clean Architecture + Hexagonal: modelo de domínio, ports de entrada e saída, services (use cases), DTOs, mapper, controller REST e adapter de persistência JPA.

---

## Task Dependency Graph

```json
{
  "waves": [
    { "wave": 1, "tasks": ["1", "2"] },
    { "wave": 2, "tasks": ["3", "4"] },
    { "wave": 3, "tasks": ["5"] },
    { "wave": 4, "tasks": ["6"] },
    { "wave": 5, "tasks": ["7"] }
  ]
}
```

---

## Tasks

### 1. Criar modelo de domínio `Movie`

- [ ] Criar `src/main/java/com/cinerankai/domain/model/Movie.java`
- [ ] Declarar campos: `id` (Long), `title` (String), `genre` (String), `director` (String), `releaseYear` (Integer), `rating` (Double), `comment` (String), `createdAt` (LocalDateTime)
- [ ] Adicionar `@Builder`, `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor` via Lombok
- [ ] Garantir que a classe não tenha nenhuma anotação JPA, Spring ou framework

**Requirements:** 1.9, 3.3

---

### 2. Criar exceções de domínio

- [ ] Criar `src/main/java/com/cinerankai/application/exception/MovieNotFoundException.java` estendendo `RuntimeException` com mensagem `"Filme não encontrado com id: {id}"`
- [ ] Criar `src/main/java/com/cinerankai/application/exception/DuplicateMovieException.java` estendendo `RuntimeException` com mensagem `"Filme já cadastrado com este título e ano"`

**Requirements:** 1.8, 3.2, 4.3, 5.2

---

### 3. Criar ports de entrada (use cases)

- [ ] Criar `application/port/in/CreateMovieUseCase.java` com método `Movie execute(Movie movie)`
- [ ] Criar `application/port/in/GetMovieUseCase.java` com método `Movie execute(Long id)`
- [ ] Criar `application/port/in/ListMoviesUseCase.java` com método `List<Movie> execute()`
- [ ] Criar `application/port/in/UpdateMovieUseCase.java` com método `Movie execute(Long id, Movie movie)`
- [ ] Criar `application/port/in/DeleteMovieUseCase.java` com método `void execute(Long id)`

**Requirements:** 1.1, 2.1, 3.1, 4.1, 5.1

---

### 4. Criar ports de saída

- [ ] Criar `application/port/out/SaveMoviePort.java` com método `Movie save(Movie movie)`
- [ ] Criar `application/port/out/FindMovieByIdPort.java` com método `Optional<Movie> findById(Long id)`
- [ ] Criar `application/port/out/FindAllMoviesPort.java` com método `List<Movie> findAll()`
- [ ] Criar `application/port/out/DeleteMoviePort.java` com método `void deleteById(Long id)`
- [ ] Criar `application/port/out/ExistsMovieByTitleAndYearPort.java` com método `boolean existsByTitleAndYear(String title, Integer year)`

**Requirements:** 1.8, 3.2, 4.3, 5.2

---

### 5. Criar services (implementações dos use cases)

- [ ] Criar `application/service/CreateMovieService.java` implementando `CreateMovieUseCase` — verificar duplicata via `ExistsMovieByTitleAndYearPort`, lançar `DuplicateMovieException` se existir, persistir via `SaveMoviePort`
- [ ] Criar `application/service/GetMovieService.java` implementando `GetMovieUseCase` — buscar via `FindMovieByIdPort`, lançar `MovieNotFoundException` se não encontrado
- [ ] Criar `application/service/ListMoviesService.java` implementando `ListMoviesUseCase` — retornar todos via `FindAllMoviesPort`
- [ ] Criar `application/service/UpdateMovieService.java` implementando `UpdateMovieUseCase` — verificar existência, verificar duplicata com outro ID, atualizar via `SaveMoviePort`
- [ ] Criar `application/service/DeleteMovieService.java` implementando `DeleteMovieUseCase` — verificar existência via `FindMovieByIdPort`, deletar via `DeleteMoviePort`

**Requirements:** 1.2, 1.8, 2.2, 3.1, 3.2, 4.1, 4.3, 5.1, 5.2

---

### 6. Criar entidade JPA, repositório e adapter de persistência

- [ ] Criar `infrastructure/persistence/entity/MovieEntity.java` com `@Entity`, `@Table(name="movies")`, `@Id`, `@GeneratedValue(strategy=IDENTITY)` e todos os campos mapeados
- [ ] Adicionar `@PrePersist` em `MovieEntity` para setar `createdAt = LocalDateTime.now()` automaticamente
- [ ] Criar `infrastructure/persistence/repository/MovieJpaRepository.java` estendendo `JpaRepository<MovieEntity, Long>` com método `boolean existsByTitleAndReleaseYear(String title, Integer releaseYear)`
- [ ] Criar `infrastructure/persistence/mapper/MoviePersistenceMapper.java` com métodos `toEntity(Movie)` e `toDomain(MovieEntity)`
- [ ] Criar `infrastructure/persistence/MoviePersistenceAdapter.java` implementando todos os 5 ports de saída, usando `MovieJpaRepository` e `MoviePersistenceMapper`

**Requirements:** 1.2, 1.8, 2.1, 3.1, 4.1, 5.1, 5.3

---

### 7. Criar DTOs, mapper de API e controller REST

- [ ] Criar `api/dto/request/CreateMovieRequest.java` com campos validados: `@NotBlank title`, `@NotBlank genre`, `@NotBlank director`, `@NotNull @Min(1888) releaseYear`, `@NotNull @DecimalMin("0.0") @DecimalMax("10.0") rating`, `comment` (opcional)
- [ ] Criar `api/dto/request/UpdateMovieRequest.java` com os mesmos campos e validações de `CreateMovieRequest`
- [ ] Criar `api/dto/response/MovieResponse.java` com todos os campos de retorno: `id`, `title`, `genre`, `director`, `releaseYear`, `rating`, `comment`, `createdAt`
- [ ] Criar `api/mapper/MovieMapper.java` com métodos: `toDomain(CreateMovieRequest)`, `toDomain(UpdateMovieRequest)`, `toResponse(Movie)`
- [ ] Criar `api/controller/MovieController.java` com os 5 endpoints: `POST /movies`, `GET /movies`, `GET /movies/{id}`, `PUT /movies/{id}`, `DELETE /movies/{id}`
- [ ] Anotar todos os endpoints com `@Operation`, `@ApiResponse` e agrupar com `@Tag(name="Movies")`
- [ ] Injetar use cases via construtor (sem `@Autowired` em campo)

**Requirements:** 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7, 1.9, 2.1, 2.2, 3.1, 3.2, 4.1, 4.5, 5.1, 5.2

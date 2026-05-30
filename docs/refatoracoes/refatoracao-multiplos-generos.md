# Refatoração — Suporte a Múltiplos Gêneros por Filme

## Contexto

O campo de gênero do filme era uma `String` simples (`genre`) em todas as camadas da aplicação — domínio, persistência, DTOs e frontend. Isso limitava cada filme a um único gênero e permitia qualquer texto livre sem validação, gerando inconsistência de dados (ex: "ação" vs "Ação" vs "ACTION").

A refatoração transformou o campo em uma lista de gêneros padronizados via enum, com validação backend, deduplicação automática e componente multi-select no frontend.

---

## Issue Relacionada

- [[TECH] Refatorar campo genero para suportar multiplos generos por filme #27](https://github.com/IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI/issues/27)

---

## Estado Anterior do Código

Antes da refatoração, o código estava:

- **Funcionalmente correto** — todos os testes passavam
- **Campo `genre`** — `String` única em `Movie`, `MovieEntity`, DTOs e frontend
- **Sem validação de valores** — qualquer texto era aceito como gênero
- **Sem padronização** — "Drama", "drama", "DRAMA" eram tratados como valores diferentes
- **Sem suporte a múltiplos gêneros** — um filme só podia ter um gênero
- **Frontend com input de texto** — campo livre sem sugestões ou seleção estruturada
- **Sem endpoint de gêneros** — frontend não tinha como consultar gêneros disponíveis
- **Persistência simples** — coluna `genre VARCHAR(100)` na tabela `movies`

---

## Evidência do Problema

Exemplo de request antes da refatoração:

```json
{
  "title": "Interestelar",
  "genre": "Ficção Científica",
  "director": "Christopher Nolan",
  "releaseYear": 2014,
  "rating": 9.5
}
```

Problemas:
- Filme limitado a um único gênero
- Sem validação — `"genre": "qualquer coisa"` era aceito
- Sem padronização — inconsistência entre cadastros
- Frontend com input de texto livre

---

## Prompt Utilizado

A refatoração foi realizada em 3 ciclos iterativos com suporte de IA:

**Ciclo 01 (Zero-Shot):**
> Preciso ajustar o cadastro de filmes. Hoje a aplicação permite informar apenas um gênero para cada filme, mas quero permitir mais de um gênero. Altere a aplicação para permitir cadastrar múltiplos gêneros em um filme. Atualize o que for necessário no backend e no frontend para isso funcionar.

**Ciclo 02 (Few-Shot):**
> Prompt estruturado com exemplos JSON (ANTES/DEPOIS), checklist técnico de 12 itens, 4 regras de validação, direcionamento arquitetural (Clean Architecture), requisitos de UX (multi-select, chips) e referência à issue #27 com lista de 27 gêneros sugeridos.

**Ciclo 03 (Refinamento):**
> Prompt dirigido para melhorias cirúrgicas: `@Size(max=5)`, teste para `InvalidGenreException`, ARIA labels, ordenação alfabética e atualização de documentação.

Prompts completos registrados em:
- `docs/prompts/2026-05-30_01-21-43_welton.md`
- `docs/prompts/2026-05-30_01-54-26_welton.md`
- `docs/prompts/2026-05-30_02-33-44_welton.md`

---

## Critério Técnico Aplicado

### Clean Architecture
Separação clara entre camadas: enum `Genre` no domínio, `@ElementCollection` na infraestrutura, DTOs na API, componente React no frontend. Nenhuma camada conhece detalhes da outra.

### Modelagem de Domínio
Enum `Genre` com 27 valores padronizados e `displayName` para exibição amigável. Garante type-safety e elimina inconsistência de dados.

### Validação em Camadas
- **Bean Validation (DTO):** `@NotEmpty` + `@Size(max = 5)`
- **Mapper (aplicação):** Conversão String→Genre com `InvalidGenreException` para valores inválidos
- **Deduplicação:** `LinkedHashSet` remove duplicatas mantendo ordem

### Persistência Compatível
`@ElementCollection` com `@Enumerated(EnumType.STRING)` — compatível com H2 e PostgreSQL. Tabela `movie_genres` com FK para `movies`.

### UX Profissional
Componente `GenreSelect` com chips visuais, checkboxes, ordenação alfabética (locale pt-BR) e ARIA labels completos para acessibilidade.

### Manutenção do Comportamento Funcional
Estatísticas e ranking continuam funcionando — `flatMap` dos gêneros garante contagem individual por gênero.

---

## Alterações Realizadas

### Arquivos Criados

| Arquivo | Descrição |
|---------|-----------|
| `src/main/java/com/cinerankai/domain/model/Genre.java` | Enum com 27 gêneros + displayName |
| `src/main/java/com/cinerankai/application/exception/InvalidGenreException.java` | Exceção para gêneros inválidos (400) |
| `src/main/java/com/cinerankai/api/dto/response/GenreResponse.java` | DTO com `value` + `label` |
| `frontend/src/components/GenreSelect/GenreSelect.tsx` | Componente multi-select com chips |
| `frontend/src/components/GenreSelect/GenreSelect.module.css` | Estilos + classe `.srOnly` |

### Arquivos Alterados — Backend

| Arquivo | Alteração |
|---------|-----------|
| `domain/model/Movie.java` | `String genre` → `List<Genre> genres` |
| `infrastructure/persistence/entity/MovieEntity.java` | `@Column String genre` → `@ElementCollection @Enumerated(STRING) List<Genre> genres` |
| `infrastructure/persistence/mapper/MoviePersistenceMapper.java` | `.genre()` → `.genres()` |
| `api/dto/request/CreateMovieRequest.java` | `@NotBlank String genre` → `@NotEmpty @Size(max=5) List<String> genres` |
| `api/dto/request/UpdateMovieRequest.java` | Mesma alteração |
| `api/dto/response/MovieResponse.java` | `String genre` → `List<String> genres` |
| `api/dto/response/MovieRankingResponse.java` | `String genre` → `List<String> genres` |
| `api/mapper/MovieMapper.java` | Métodos `parseGenres()` e `toStringList()` com validação e dedup |
| `api/controller/MovieController.java` | Novo endpoint `GET /movies/genres` |
| `api/exception/handler/GlobalExceptionHandler.java` | Handler para `InvalidGenreException` → 400 |
| `application/service/GetMovieStatisticsService.java` | `flatMap(genres).groupingBy(Genre::name)` |
| `application/service/UpdateMovieService.java` | `setGenre()` → `setGenres()` |

### Arquivos Alterados — Frontend

| Arquivo | Alteração |
|---------|-----------|
| `frontend/src/types/movie.ts` | `genre: string` → `genres: string[]` + interface `GenreOption` |
| `frontend/src/components/MovieForm/MovieForm.tsx` | Input texto → componente `GenreSelect` |
| `frontend/src/components/MovieList/MovieList.tsx` | `movie.genre` → `movie.genres.join(', ')` |
| `frontend/src/components/RankingList/RankingList.tsx` | `item.genre` → `item.genres.join(', ')` |
| `frontend/src/services/movieService.ts` | Adicionada função `getGenres()` |

### Arquivos Alterados — Testes

| Arquivo | Alteração |
|---------|-----------|
| `GetMovieStatisticsServiceTest.java` | `.genre("Drama")` → `.genres(List.of(Genre.DRAMA))` |
| `CreateMovieServiceTest.java` | Mesma migração |
| `GetMovieServiceTest.java` | Mesma migração |
| `MovieControllerTest.java` | DTOs com `List.of("DRAMA")`, domínio com `List.of(Genre.DRAMA)` |
| `GlobalExceptionHandlerTest.java` | JSON body com `"genres": [...]` + novo teste para gênero inválido |

### Documentação Atualizada

| Arquivo | Alteração |
|---------|-----------|
| `docs/database-diagram.md` | Tabela `movie_genres`, diagrama ER, validações |
| `docs/prd.md` | RN02 atualizada para refletir enum com limites |

---

## Resultado Após a Refatoração

- **Múltiplos gêneros por filme** — 1 a 5 gêneros de uma lista fixa de 27 opções
- **Validação completa** — gêneros inválidos retornam 400, duplicatas removidas, mínimo 1 obrigatório
- **Frontend profissional** — multi-select com chips, checkboxes, ordenação alfabética, ARIA completo
- **Novo endpoint** — `GET /movies/genres` retorna lista de gêneros disponíveis (value + label)
- **Estatísticas preservadas** — contagem por gênero via `flatMap`
- **Ranking preservado** — funciona normalmente com múltiplos gêneros
- **Persistência estruturada** — tabela `movie_genres` com enum STRING
- **Documentação atualizada** — diagrama de banco e PRD refletem a nova modelagem
- **Comportamento funcional preservado** — nenhuma funcionalidade existente quebrada

---

## Validação

```bash
mvn compile
# Resultado: BUILD SUCCESS — 0 Checkstyle violations

mvn test
# Resultado: BUILD SUCCESS — Tests run: 41, Failures: 0, Errors: 0, Skipped: 0

tsc --noEmit (frontend)
# Resultado: exit code 0 — 0 erros TypeScript
```

---

## Documentação Complementar

A refatoração foi realizada em 3 ciclos iterativos documentados em:

- `docs/requisito3ciclos/ciclo-01-zero-shot-generos.md`
- `docs/requisito3ciclos/ciclo-02-few-shot-generos.md`
- `docs/requisito3ciclos/ciclo-03-refinamento-final-generos.md`
- `docs/requisito3ciclos/analise-final-3-ciclos.md`

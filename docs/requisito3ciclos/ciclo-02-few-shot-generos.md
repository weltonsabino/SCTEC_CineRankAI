# Ciclo 02 — Few-Shot — Refatoração Estruturada de Gêneros

## Objetivo da Refatoração

### Problema Existente

Após o Ciclo 01 (Zero-Shot), a aplicação suportava múltiplos gêneros por filme, porém de forma **não estruturada**: gêneros eram strings livres (`List<String>`) sem nenhuma validação, normalização ou catálogo pré-definido.

### Limitações do Ciclo Zero-Shot

- Gêneros eram texto livre — qualquer string era aceita.
- Sem validação de valores permitidos.
- Possibilidade de duplicatas (ex: `["Drama", "Drama"]`).
- Inconsistência de dados (ex: "ação" vs "Ação" vs "ACTION").
- Frontend com input de texto e separação por vírgula — UX limitada.
- Ausência de catálogo estruturado de gêneros.
- Sem endpoint para consultar gêneros disponíveis.

### Objetivo do Refinamento

Substituir a implementação simplista por uma solução profissional com:
- Enum `Genre` no domínio com lista fixa de 27 gêneros.
- Validação backend que rejeita gêneros inválidos.
- Deduplicação automática de gêneros.
- Frontend com componente multi-select visual (chips).
- Endpoint dedicado para listar gêneros disponíveis.

---

## Tipo de Prompt

### Classificação: Few-Shot Prompting

O prompt utilizado neste ciclo foi do tipo **Few-Shot**, caracterizado por:

- **Exemplos concretos** de entrada/saída JSON (ANTES/DEPOIS).
- **Comportamento esperado** detalhado para backend e frontend.
- **Checklist técnico** com itens obrigatórios.
- **Critérios arquiteturais** explícitos (Clean Architecture, separação de responsabilidades).
- **Validações explícitas** (mínimo 1 gênero, gênero inválido retorna erro, sem duplicatas).
- **Exemplos JSON** de request/response esperados.
- **Direcionamento backend/frontend** separado com requisitos específicos para cada camada.
- **Referência à issue** do GitHub com lista de gêneros sugeridos.
- **Contexto do ciclo anterior** para orientar a melhoria.

### Diferenças em relação ao Zero-Shot

| Aspecto | Zero-Shot | Few-Shot |
|---------|-----------|----------|
| Exemplos | Nenhum | JSON ANTES/DEPOIS |
| Checklist | Nenhum | 12 itens técnicos |
| Validações | Não especificadas | 4 regras explícitas |
| Arquitetura | Não mencionada | Clean Architecture exigida |
| Frontend UX | "Atualize o frontend" | Multi-select, chips, seleção intuitiva |
| Persistência | Não mencionada | H2/JPA/PostgreSQL compatível |
| Testes | Não mencionados | Atualizar unitários, controller, serialização |

---

## Prompt Utilizado

```
Você é um engenheiro de software sênior especialista em:
- Java 21
- Spring Boot
- React
- TypeScript
- APIs REST
- Clean Architecture
- modelagem de domínio
- UX para formulários web
- refatoração guiada por IA
- documentação técnica
- JPA/Hibernate
- Swagger/OpenAPI
- testes automatizados
- Checkstyle

Contexto:
Estou desenvolvendo o projeto CineRank AI.
No ciclo anterior foi utilizado um prompt Zero-Shot para permitir múltiplos gêneros em filmes.
O resultado foi funcional, porém limitado e pouco refinado.

Problemas identificados no ciclo anterior:
- solução simplista;
- ausência de padronização dos gêneros;
- usuário podia digitar qualquer texto;
- ausência de validação;
- inconsistência de dados;
- ausência de experiência adequada no frontend;
- ausência de catálogo estruturado de gêneros;
- falta de modelagem adequada.

Agora quero realizar um segundo ciclo utilizando Few-Shot Prompting.

IMPORTANTE:
Antes de implementar:
1. Leia completamente a issue: [TECH] Refatorar campo genero para suportar multiplos generos por filme #27
2. Leia a issue no GitHub: https://github.com/IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI/issues/27
3. Leia os steerings existentes
4. Analise: backend atual, frontend atual, DTOs, entidades, persistência, Swagger, testes, integração frontend/backend.

Descrição da issue:
Refatorar toda a rotina de gênero no backend e frontend. Atualmente o campo gênero é um texto livre (string única), permitindo qualquer valor sem validação. A mudança deve transformar o campo em uma lista de gêneros pré-definidos, permitindo que um filme tenha múltiplos gêneros associados.

Objetivo técnico:
Substituir o modelo atual de gênero simples por um modelo estruturado e validado.

Exemplo esperado no backend:
ANTES: {"genre": "ação"}
DEPOIS: {"genres": ["ACTION","THRILLER"]}

Exemplo esperado no frontend:
- seleção múltipla;
- checkboxes ou multi-select ou chips/tags selecionáveis.

Checklist técnico obrigatório:
- Criar enum ou entidade Genre no domínio com lista fixa de gêneros
- Alterar modelo Movie para suportar múltiplos gêneros
- Implementar relação many-to-many ou @ElementCollection
- Atualizar MovieEntity
- Atualizar DTOs (CreateMovieRequest, UpdateMovieRequest, MovieResponse)
- Atualizar MovieMapper e MoviePersistenceMapper
- Adicionar validação: mínimo 1 gênero obrigatório
- Ajustar use cases (Create, Update, Get)
- Atualizar endpoint de estatísticas
- Refatorar frontend: substituir input texto, implementar multi-select
- Atualizar testes unitários e de controller
- Atualizar Swagger/OpenAPI

Validações esperadas:
- filme deve possuir ao menos um gênero;
- gênero inválido deve retornar erro adequado;
- evitar duplicidade de gêneros;
- validação deve existir no backend.

[Prompt completo registrado em docs/prompts/2026-05-30_01-54-26_welton.md]
```

---

## Contexto da Issue

### Issue: [TECH] Refatorar campo genero para suportar multiplos generos por filme #27

**Repositório**: IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI

**Descrição**: Refatorar toda a rotina de gênero no backend e frontend. Transformar o campo em uma lista de gêneros pré-definidos.

**Gêneros sugeridos na issue**:
Ação, Anime, Animação, Aventura, Clássicos, Comédia, Crime, Documentário, Drama, Esportes, Fantasia, Fé e espiritualidade, Ficção científica, Filmes estrangeiros, Guerra, Horror, Independentes, Infantis e família, LGBTQ+, Mistério, Musical, Música e musicais, Romance, Suspense, Terror, Thriller, Western

**Checklist técnico da issue**:
- Criar enum/entidade Genre no domínio
- Alterar modelo Movie para relação many-to-many
- Atualizar entidade JPA com @ElementCollection
- Ajustar DTOs para `List<String>`
- Atualizar mappers
- Adicionar validação: mínimo 1 gênero
- Ajustar use cases
- Atualizar endpoint de estatísticas
- Refatorar frontend: multi-select
- Atualizar exibição de gêneros
- Ajustar testes
- Atualizar documentação Swagger

---

## Estado Anterior da Aplicação

Após o Ciclo 01 (Zero-Shot), o estado era:

| Aspecto | Estado pós Zero-Shot |
|---------|---------------------|
| Modelo de domínio | `List<String> genres` — texto livre |
| Persistência | `@ElementCollection` com `List<String>` |
| Validação | `@NotEmpty` — apenas verifica se lista não é vazia |
| Gêneros válidos | Qualquer string aceita |
| Duplicatas | Permitidas |
| Frontend | Input de texto com separação por vírgula |
| UX | Limitada — sem autocomplete, sem sugestões |
| Consistência | Nenhuma — "Drama" ≠ "drama" ≠ "DRAMA" |
| Endpoint de gêneros | Inexistente |

---

## Alterações Geradas Pela IA

### Arquivos Criados

| Arquivo | Descrição |
|---------|-----------|
| `src/main/java/com/cinerankai/domain/model/Genre.java` | Enum com 27 gêneros padronizados + displayName |
| `src/main/java/com/cinerankai/application/exception/InvalidGenreException.java` | Exceção para gêneros inválidos (400) |
| `src/main/java/com/cinerankai/api/dto/response/GenreResponse.java` | DTO com `value` (enum name) + `label` (displayName) |
| `frontend/src/components/GenreSelect/GenreSelect.tsx` | Componente multi-select com chips visuais |
| `frontend/src/components/GenreSelect/GenreSelect.module.css` | Estilos do componente |

### Arquivos Alterados no Backend

| Arquivo | Alteração |
|---------|-----------|
| `domain/model/Movie.java` | `String genre` → `List<Genre> genres` |
| `infrastructure/persistence/entity/MovieEntity.java` | `@Column String genre` → `@ElementCollection @Enumerated(EnumType.STRING) List<Genre> genres` |
| `infrastructure/persistence/mapper/MoviePersistenceMapper.java` | `.genre()` → `.genres()` |
| `api/dto/request/CreateMovieRequest.java` | `@NotBlank String genre` → `@NotEmpty List<String> genres` |
| `api/dto/request/UpdateMovieRequest.java` | Mesma alteração |
| `api/dto/response/MovieResponse.java` | `String genre` → `List<String> genres` |
| `api/dto/response/MovieRankingResponse.java` | `String genre` → `List<String> genres` |
| `api/mapper/MovieMapper.java` | Adicionados métodos `parseGenres()` (String→Genre com validação e dedup) e `toStringList()` (Genre→String) |
| `application/service/GetMovieStatisticsService.java` | `groupingBy(Movie::getGenre)` → `flatMap(genres).groupingBy(Genre::name)` |
| `application/service/UpdateMovieService.java` | `setGenre()` → `setGenres()` |
| `api/exception/handler/GlobalExceptionHandler.java` | Handler para `InvalidGenreException` → 400 |
| `api/controller/MovieController.java` | Novo endpoint `GET /movies/genres` |

### Arquivos Alterados no Frontend

| Arquivo | Alteração |
|---------|-----------|
| `frontend/src/types/movie.ts` | `genre: string` → `genres: string[]` + nova interface `GenreOption` |
| `frontend/src/components/MovieForm/MovieForm.tsx` | Input texto → componente `GenreSelect` |
| `frontend/src/components/MovieList/MovieList.tsx` | `movie.genre` → `movie.genres.join(', ')` |
| `frontend/src/components/RankingList/RankingList.tsx` | `item.genre` → `item.genres.join(', ')` |
| `frontend/src/services/movieService.ts` | Adicionada função `getGenres()` + mantido objeto `movieService` |

### Arquivos de Teste Alterados

| Arquivo | Alteração |
|---------|-----------|
| `GetMovieStatisticsServiceTest.java` | `.genre("Drama")` → `.genres(List.of(Genre.DRAMA))` |
| `CreateMovieServiceTest.java` | Mesma migração |
| `GetMovieServiceTest.java` | Mesma migração |
| `MovieControllerTest.java` | DTOs com `List.of("DRAMA")`, domínio com `List.of(Genre.DRAMA)` |
| `GlobalExceptionHandlerTest.java` | JSON body `"genre": "..."` → `"genres": ["SCI_FI"]` |

### Mudanças na Persistência

- **Tabela `movie_genres`**: criada via `@ElementCollection` com `@Enumerated(EnumType.STRING)`
- **Coluna `genre`** na tabela `movies`: removida
- **Nova coluna**: `genre VARCHAR(50)` na tabela `movie_genres` armazena o nome do enum

---

## Problemas Encontrados Durante a Execução

### Problema 1: Serviço movieService sobrescrito no frontend

| Aspecto | Detalhe |
|---------|---------|
| **Descrição** | O subagent criou `movieService.ts` apenas com a função `getGenres`, sobrescrevendo o conteúdo original que continha o objeto `movieService` com métodos `findAll`, `create`, `remove`, `getRanking`, `getStatistics`. |
| **Causa provável** | O subagent não leu o conteúdo existente do arquivo antes de reescrevê-lo, focando apenas na nova funcionalidade. |
| **Como foi identificado** | Erro no navegador: `Uncaught SyntaxError: The requested module '/src/services/movieService.ts' does not provide an export named 'movieService'` |
| **Como foi corrigido** | Reescrita manual do arquivo restaurando o objeto `movieService` completo e adicionando `getGenres` como export adicional. |
| **Impacto** | Frontend completamente quebrado até a correção. Todas as páginas (Movies, Ranking, Statistics, MovieForm) dependiam do `movieService`. |

### Problema 2: Arquivo Movie.java revertido ao estado original

| Aspecto | Detalhe |
|---------|---------|
| **Descrição** | Ao iniciar o Ciclo 02, o arquivo `Movie.java` estava com `String genre` (singular) — as alterações do Ciclo 01 não estavam presentes. |
| **Causa provável** | As alterações do Ciclo 01 podem ter sido revertidas via Git ou não foram salvas no workspace. |
| **Como foi identificado** | Leitura do arquivo antes de iniciar as alterações do Ciclo 02. |
| **Como foi corrigido** | Implementação completa do Ciclo 02 partindo do estado original (com `String genre`). |
| **Impacto** | Nenhum — o Ciclo 02 foi implementado do zero, o que é até mais limpo. |

---

## Melhorias Obtidas em Relação ao Zero-Shot

| Aspecto | Zero-Shot (Ciclo 01) | Few-Shot (Ciclo 02) |
|---------|---------------------|---------------------|
| **Modelagem** | `List<String>` — texto livre | `Enum Genre` com 27 valores fixos |
| **Validação** | Apenas `@NotEmpty` | Rejeita gêneros inválidos (400) + deduplicação |
| **Consistência** | Nenhuma — case-sensitive | Enum garante padronização absoluta |
| **Duplicatas** | Permitidas | Removidas automaticamente (LinkedHashSet) |
| **Frontend UX** | Input texto com vírgula | Multi-select com chips visuais e checkboxes |
| **Endpoint de gêneros** | Inexistente | `GET /movies/genres` com value + label |
| **Persistência** | `@ElementCollection List<String>` | `@ElementCollection @Enumerated(STRING) List<Genre>` |
| **Swagger** | Sem exemplos adequados | Exemplos com `["ACTION", "THRILLER"]` |
| **Exceções** | Nenhuma específica | `InvalidGenreException` com lista de valores válidos |
| **Testes** | Atualizados mas sem validação de gênero | Testes com enum + validação |

### Por que o Few-Shot produziu resultado superior

1. **Exemplos concretos** no prompt guiaram a IA para a solução correta (enum vs string).
2. **Checklist técnico** garantiu que nenhuma camada fosse esquecida.
3. **Validações explícitas** resultaram em exceção customizada e deduplicação.
4. **Direcionamento de UX** produziu componente visual superior ao input de texto.
5. **Referência à issue** forneceu a lista exata de gêneros a implementar.

---

## Resultado Obtido

### Funcionalidade

- Filmes suportam 1 a N gêneros de uma lista fixa de 27 opções.
- Gêneros são armazenados como enum no banco (STRING).
- API aceita e retorna gêneros como array de strings (nomes do enum).
- Gêneros inválidos retornam 400 Bad Request com mensagem descritiva.
- Duplicatas são removidas automaticamente.

### Frontend

- Componente `GenreSelect` com checkboxes e chips visuais.
- Gêneros disponíveis carregados da API (`GET /movies/genres`).
- Seleção intuitiva — clicar para adicionar, X para remover.
- Validação: pelo menos 1 gênero deve ser selecionado.

### Estatísticas e Ranking

- Estatísticas contabilizam cada gênero individualmente via `flatMap`.
- Um filme com `[ACTION, DRAMA]` conta 1x em Ação e 1x em Drama.
- Ranking continua funcionando normalmente.

### Validação

- ✅ `mvn compile` — BUILD SUCCESS, 0 checkstyle violations
- ✅ `mvn test` — 40 tests, 0 failures
- ✅ `tsc --noEmit` — 0 TypeScript errors

---

## Avaliação Crítica do Resultado

### Pontos Positivos

- Modelagem com enum é robusta e type-safe.
- Validação backend completa (gênero inválido, lista vazia, duplicatas).
- Frontend com UX claramente superior ao Ciclo 01.
- Endpoint dedicado para listar gêneros facilita integração.
- Persistência com `@Enumerated(STRING)` é legível no banco.
- Solução compatível com H2 e PostgreSQL.

### Limitações Restantes

- **Enum é rígido** — adicionar novos gêneros requer deploy de nova versão.
- **Sem internacionalização** — displayName está hardcoded em português.
- **Sem ordenação de gêneros** — a lista é retornada na ordem do enum.
- **Sem limite máximo** — um filme pode ter todos os 27 gêneros.
- **Frontend não persiste seleção em edição** — formulário de edição não foi implementado com pré-seleção.
- **Sem testes específicos para InvalidGenreException** — cobertura poderia ser maior.
- **`@ElementCollection` tem limitações de performance** — delete-all + re-insert em cada update.

### Oportunidades de Melhoria (Ciclo 03)

- Migrar para entidade `Genre` com tabela própria (mais flexível que enum).
- Adicionar endpoint de busca/filtro por gênero.
- Implementar limite máximo de gêneros por filme.
- Adicionar testes de integração end-to-end.
- Melhorar acessibilidade do componente GenreSelect.

---

## Limitações Identificadas

1. **Rigidez do enum** — novos gêneros exigem alteração de código e redeploy.
2. **Sem limite máximo de gêneros** — filme pode ter 27 gêneros sem restrição.
3. **Performance do @ElementCollection** — Hibernate faz delete-all + re-insert.
4. **Sem filtro por gênero na API** — não há `GET /movies?genre=ACTION`.
5. **Sem testes de integração** — apenas unitários e controller.
6. **Frontend sem pré-seleção em edição** — formulário de update não implementado.
7. **Sem internacionalização** — labels fixos em português.

---

## Motivação Para o Ciclo 03

O Ciclo 03 (Refinamento Avançado) poderá abordar:

- **Migração para entidade Genre** — tabela própria com ID, nome, descrição.
- **Endpoint de filtro** — `GET /movies?genre=ACTION` para buscar filmes por gênero.
- **Limite máximo** — regra de negócio limitando gêneros por filme (ex: máximo 5).
- **Testes de integração** — `@SpringBootTest` com H2 validando fluxo completo.
- **Acessibilidade** — ARIA labels, keyboard navigation no GenreSelect.
- **Internacionalização** — suporte a múltiplos idiomas nos labels.
- **Performance** — avaliar `@ManyToMany` vs `@ElementCollection`.
- **Documentação Swagger aprimorada** — exemplos mais ricos, descrições detalhadas.

---

## Evidências

### Issue Relacionada

- [TECH] Refatorar campo genero para suportar multiplos generos por filme #27
- https://github.com/IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI/issues/27

### Arquivos Criados

- `src/main/java/com/cinerankai/domain/model/Genre.java`
- `src/main/java/com/cinerankai/application/exception/InvalidGenreException.java`
- `src/main/java/com/cinerankai/api/dto/response/GenreResponse.java`
- `frontend/src/components/GenreSelect/GenreSelect.tsx`
- `frontend/src/components/GenreSelect/GenreSelect.module.css`

### Arquivos Alterados

- `Movie.java`, `MovieEntity.java`, `MoviePersistenceMapper.java`
- `CreateMovieRequest.java`, `UpdateMovieRequest.java`
- `MovieResponse.java`, `MovieRankingResponse.java`
- `MovieMapper.java`, `MovieController.java`
- `GetMovieStatisticsService.java`, `UpdateMovieService.java`
- `GlobalExceptionHandler.java`
- `frontend/src/types/movie.ts`
- `frontend/src/components/MovieForm/MovieForm.tsx`
- `frontend/src/components/MovieList/MovieList.tsx`
- `frontend/src/components/RankingList/RankingList.tsx`
- `frontend/src/services/movieService.ts`
- Todos os arquivos de teste

### Endpoints Afetados

| Endpoint | Mudança |
|----------|---------|
| `POST /movies` | `genre` → `genres` (array de enum names) |
| `PUT /movies/{id}` | `genre` → `genres` (array de enum names) |
| `GET /movies` | Response com `genres` array |
| `GET /movies/{id}` | Response com `genres` array |
| `GET /movies/ranking` | Response com `genres` array |
| `GET /movies/statistics` | Contagem por gênero via flatMap |
| `GET /movies/genres` | **NOVO** — retorna lista de gêneros disponíveis |

### Telas Afetadas

| Tela | Mudança |
|------|---------|
| Cadastro de filme | Input texto → GenreSelect com chips |
| Lista de filmes | Exibição com `genres.join(', ')` |
| Ranking | Exibição com `genres.join(', ')` |

### Resultados de Validação

```
mvn compile → BUILD SUCCESS (0 checkstyle violations)
mvn test → Tests run: 40, Failures: 0, Errors: 0, Skipped: 0 → BUILD SUCCESS
tsc --noEmit → exit code 0 (sem erros TypeScript)
```

### Logs de Erro Relevantes

```
Uncaught SyntaxError: The requested module '/src/services/movieService.ts'
does not provide an export named 'movieService' (at MoviesPage.tsx:4:10)
→ Corrigido restaurando o objeto movieService completo no arquivo.
```

---

## Relação com o Projeto Avaliativo

Este documento demonstra:

- **Uso de Few-Shot Prompting** — técnica avançada com exemplos, checklist e critérios.
- **Refinamento em relação ao Zero-Shot** — melhoria mensurável em todas as dimensões.
- **Engenharia de prompts** — prompt estruturado com 50+ critérios técnicos.
- **Avaliação crítica da IA** — identificação honesta de limitações e problemas.
- **Melhoria iterativa** — evolução clara entre ciclos.
- **Rastreabilidade do desenvolvimento** — prompts registrados, problemas documentados.
- **Evolução da solução técnica** — de string livre para enum validado com UX profissional.

Este registro serve como **segundo ponto de comparação** na evolução dos 3 ciclos de geração com IA, demonstrando que prompts mais estruturados produzem soluções significativamente superiores.

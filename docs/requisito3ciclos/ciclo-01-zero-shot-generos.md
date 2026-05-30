# Ciclo 01 — Zero-Shot — Múltiplos Gêneros

## Objetivo da Alteração

### Problema Original

A aplicação CineRank AI permitia cadastrar apenas **um único gênero** por filme. O campo `genre` era uma `String` simples em todas as camadas (domínio, persistência, DTOs, frontend).

### Limitação Existente

- Um filme só podia pertencer a um gênero cinematográfico.
- Não era possível representar filmes que pertencem a múltiplas categorias (ex: "Ação" e "Suspense" simultaneamente).
- A modelagem não refletia a realidade do domínio cinematográfico, onde filmes frequentemente possuem múltiplos gêneros.

### Objetivo da Melhoria

Permitir que um filme seja cadastrado com **múltiplos gêneros** simultaneamente, atualizando backend e frontend para suportar uma lista de gêneros em vez de um valor único.

---

## Tipo de Prompt

### Classificação: Zero-Shot Prompting

O prompt utilizado neste ciclo foi do tipo **Zero-Shot**, caracterizado por:

- Continha apenas uma instrução simples e direta.
- **Não havia exemplos** de entrada/saída esperada.
- **Não havia refinamento** iterativo ou critérios de aceitação.
- **Não havia critérios técnicos detalhados** (ex: tipo de persistência, validações específicas, formato do JSON).
- **Não havia direcionamento arquitetural forte** (ex: criar entidade Genre separada, usar enum, normalizar tabela).
- O prompt delegou completamente à IA a decisão de como implementar a mudança.

---

## Prompt Utilizado

```
Preciso ajustar o cadastro de filmes.
Hoje a aplicação permite informar apenas um gênero para cada filme, mas quero permitir mais de um gênero.
Exemplo:
Um filme pode ser de ação e suspense ao mesmo tempo.
Altere a aplicação para permitir cadastrar múltiplos gêneros em um filme.
Atualize o que for necessário no backend e no frontend para isso funcionar.
```

---

## Estado Anterior da Aplicação

| Aspecto | Estado Anterior |
|---------|----------------|
| Campo de gênero | `String genre` — valor único |
| Entrada do usuário | Campo de texto livre, digitação manual |
| Seleção estruturada | Inexistente |
| Controle de gêneros válidos | Inexistente |
| Validação | `@NotBlank` — apenas verificava se não era vazio |
| Persistência | Coluna `genre VARCHAR(100)` na tabela `movies` |
| Frontend | Input de texto simples para um gênero |

---

## Alterações Geradas Pela IA

### Arquivos Alterados no Backend

| Arquivo | Alteração |
|---------|-----------|
| `domain/model/Movie.java` | `String genre` → `List<String> genres` |
| `infrastructure/persistence/entity/MovieEntity.java` | `@Column genre` → `@ElementCollection` com tabela `movie_genres` |
| `infrastructure/persistence/mapper/MoviePersistenceMapper.java` | `.genre()` → `.genres()` em ambas as direções |
| `api/dto/request/CreateMovieRequest.java` | `@NotBlank String genre` → `@NotEmpty List<String> genres` com validações inline |
| `api/dto/request/UpdateMovieRequest.java` | Mesma alteração do CreateMovieRequest |
| `api/dto/response/MovieResponse.java` | `String genre` → `List<String> genres` |
| `api/dto/response/MovieRankingResponse.java` | `String genre` → `List<String> genres` |
| `api/mapper/MovieMapper.java` | `.genre()` → `.genres()` em todos os métodos de conversão |
| `application/service/GetMovieStatisticsService.java` | `groupingBy(Movie::getGenre)` → `flatMap(genres).groupingBy(...)` |
| `application/service/UpdateMovieService.java` | `setGenre()` → `setGenres()` |

### Arquivos Alterados no Frontend

| Arquivo | Alteração |
|---------|-----------|
| `frontend/src/types/movie.ts` | `genre: string` → `genres: string[]` em todas as interfaces |
| `frontend/src/components/MovieForm/MovieForm.tsx` | Input único → input de texto com separação por vírgula |
| `frontend/src/components/MovieList/MovieList.tsx` | `movie.genre` → `movie.genres.join(', ')` |
| `frontend/src/components/RankingList/RankingList.tsx` | `item.genre` → `item.genres.join(', ')` |

### Arquivos de Teste Alterados

| Arquivo | Alteração |
|---------|-----------|
| `GetMovieStatisticsServiceTest.java` | `.genre("Drama")` → `.genres(List.of("Drama"))` |
| `CreateMovieServiceTest.java` | `.genre("Drama")` → `.genres(List.of("Drama"))` |
| `GetMovieServiceTest.java` | `.genre("Ficção Científica")` → `.genres(List.of("Ficção Científica"))` |
| `MovieControllerTest.java` | `.genre("Drama")` → `.genres(List.of("Drama"))` |
| `GlobalExceptionHandlerTest.java` | JSON body `"genre": "..."` → `"genres": [...]` |

### Mudanças de Estrutura no Banco de Dados

- **Nova tabela**: `movie_genres` (movie_id BIGINT, genre VARCHAR(100))
- **Foreign key**: `FK movie_genres.movie_id → movies.id`
- **Coluna removida**: `genre` da tabela `movies`

---

## Problemas Encontrados Durante a Execução

### Problema 1: Violação de Checkstyle — Linha com mais de 120 caracteres

| Aspecto | Detalhe |
|---------|---------|
| **Descrição** | As anotações de validação inline no tipo genérico (`List<@NotBlank(...) @Size(...) String>`) geraram linhas com 159 caracteres, excedendo o limite de 120 configurado no Checkstyle. |
| **Causa provável** | A IA colocou todas as anotações de validação em uma única linha dentro da declaração do tipo genérico. |
| **Como foi identificado** | Falha no goal `checkstyle:check` durante `mvn compile`. Mensagem: "A linha contém mais do que 120 caracteres (foram encontrados 159)." |
| **Arquivos afetados** | `CreateMovieRequest.java` (linha 37), `UpdateMovieRequest.java` (linha 37) |
| **Como foi corrigido** | Quebra da declaração em múltiplas linhas, colocando cada anotação em linha separada dentro do tipo genérico. |
| **Impacto** | Build bloqueado até correção. Sem impacto funcional. |

### Problema 2: Teste `GlobalExceptionHandlerTest` falhando — Status 400 em vez de 409

| Aspecto | Detalhe |
|---------|---------|
| **Descrição** | O teste `deveRetornar409QuandoDuplicateMovieExceptionLancada` enviava JSON com campo `"genre"` (singular), que após a migração tornou-se inválido (campo inexistente no DTO). A validação Bean Validation retornava 400 antes de chegar ao use case que lançaria 409. |
| **Causa provável** | O teste usava um JSON literal hardcoded com o campo antigo `"genre"` em vez do novo `"genres"`. A IA não atualizou esse teste específico na primeira passada. |
| **Como foi identificado** | Falha no `mvn test`: `Status expected:<409> but was:<400>`. |
| **Arquivo afetado** | `GlobalExceptionHandlerTest.java` |
| **Como foi corrigido** | Atualização do JSON body no teste: `"genre": "Ficção Científica"` → `"genres": ["Ficção Científica"]`. Também corrigido o body do teste de validação: `"genre": "Drama"` → `"genres": ["Drama"]`. |
| **Impacto** | 1 teste falhando de 40. Corrigido na segunda iteração. |

### Problema 3: Necessidade de múltiplas iterações para completar a migração

| Aspecto | Detalhe |
|---------|---------|
| **Descrição** | A IA não conseguiu migrar todos os arquivos em uma única passada. Foram necessárias buscas adicionais (`grep`) para encontrar referências remanescentes ao campo `genre` antigo. |
| **Causa provável** | O escopo da mudança era amplo (14+ arquivos) e a IA processou em etapas, deixando alguns arquivos para trás. |
| **Como foi identificado** | Busca com regex `getGenre\(\)|\.genre\b` após a primeira rodada de alterações. |
| **Como foi corrigido** | Iterações adicionais para corrigir `UpdateMovieService`, testes e o `GlobalExceptionHandlerTest`. |
| **Impacto** | Processo de implementação mais longo que o esperado. Sem impacto no resultado final. |

---

## Resultado Obtido

Após todas as correções iterativas:

- **Build**: SUCCESS (0 violações Checkstyle)
- **Testes**: 40/40 passando
- **TypeScript**: Sem erros de compilação no frontend
- **Banco de dados**: Hibernate gera automaticamente a tabela `movie_genres` com FK
- **API**: Aceita e retorna `genres` como array JSON (`["Ação", "Suspense"]`)
- **Frontend**: Campo de texto onde gêneros são separados por vírgula; exibição com `join(', ')`

---

## Avaliação Crítica do Resultado

### Pontos Positivos

- A funcionalidade básica foi implementada corretamente.
- A migração foi completa em todas as camadas (domínio → persistência → API → frontend).
- Os testes foram atualizados e passam integralmente.
- A persistência com `@ElementCollection` é funcional para o escopo atual.

### Problemas e Limitações da Solução

| Problema | Impacto |
|----------|---------|
| **Ausência de entidade `Genre` dedicada** | Gêneros são strings livres sem normalização. "Ação", "ação", "AÇÃO" seriam tratados como gêneros diferentes. |
| **Ausência de controle padronizado** | Não existe lista de gêneros válidos. O usuário pode digitar qualquer texto. |
| **Possível inconsistência de dados** | Sem normalização, as estatísticas por gênero podem fragmentar contagens (ex: "Ficção Científica" vs "ficção científica"). |
| **Falta de validação de duplicatas na lista** | O mesmo gênero pode ser adicionado múltiplas vezes ao mesmo filme (ex: `["Drama", "Drama"]`). |
| **UX limitada no frontend** | O campo é um input de texto livre com separação por vírgula. Não há autocomplete, tags visuais ou seleção de gêneros pré-definidos. |
| **`@ElementCollection` tem limitações de performance** | Para cada operação de update, o Hibernate deleta todos os gêneros e reinsere. Aceitável para o escopo atual, mas não escalável. |
| **Ausência de exemplos no prompt** | O prompt não especificou formato de entrada/saída, validações ou comportamento esperado em edge cases. |
| **Falta de direcionamento técnico** | A decisão de usar `List<String>` com `@ElementCollection` foi inteiramente da IA. Alternativas como enum ou entidade separada não foram consideradas. |

### Conclusão

O resultado foi **funcional, porém simplista**. A solução atende ao requisito básico (múltiplos gêneros por filme), mas carece de refinamento em normalização, validação e experiência do usuário.

---

## Limitações Identificadas

1. **Gêneros não normalizados** — texto livre sem padronização de case ou ortografia.
2. **Sem lista de gêneros válidos** — qualquer string é aceita como gênero.
3. **Duplicatas permitidas** — o mesmo gênero pode aparecer múltiplas vezes na lista.
4. **Frontend sem UX adequada** — input de texto com vírgula não é intuitivo para o usuário final.
5. **Sem busca/filtro por gênero** — a API não oferece endpoint para filtrar filmes por gênero.
6. **Estatísticas sensíveis a case** — "Drama" e "drama" seriam contados separadamente.
7. **Sem limite de gêneros por filme** — um filme pode ter 100 gêneros sem restrição.

---

## Motivação Para o Próximo Ciclo

O próximo ciclo utilizará **Few-Shot Prompting** para refinar a implementação, com:

- **Exemplos concretos** de entrada/saída esperada no prompt.
- **Critérios técnicos explícitos** (normalização, validação, limites).
- **Direcionamento arquitetural** (entidade Genre, enum, ou lista controlada).
- **Especificação de UX** (componente de tags, autocomplete, seleção múltipla).
- **Regras de negócio detalhadas** (máximo de gêneros, case-insensitive, sem duplicatas).
- **Formato de resposta da API** claramente definido.

A expectativa é que um prompt mais estruturado produza uma solução mais robusta, com menos iterações de correção e melhor qualidade arquitetural.

---

## Evidências

### Arquivos Alterados (Backend)

- `src/main/java/com/cinerankai/domain/model/Movie.java`
- `src/main/java/com/cinerankai/infrastructure/persistence/entity/MovieEntity.java`
- `src/main/java/com/cinerankai/infrastructure/persistence/mapper/MoviePersistenceMapper.java`
- `src/main/java/com/cinerankai/api/dto/request/CreateMovieRequest.java`
- `src/main/java/com/cinerankai/api/dto/request/UpdateMovieRequest.java`
- `src/main/java/com/cinerankai/api/dto/response/MovieResponse.java`
- `src/main/java/com/cinerankai/api/dto/response/MovieRankingResponse.java`
- `src/main/java/com/cinerankai/api/mapper/MovieMapper.java`
- `src/main/java/com/cinerankai/application/service/GetMovieStatisticsService.java`
- `src/main/java/com/cinerankai/application/service/UpdateMovieService.java`

### Arquivos Alterados (Frontend)

- `frontend/src/types/movie.ts`
- `frontend/src/components/MovieForm/MovieForm.tsx`
- `frontend/src/components/MovieList/MovieList.tsx`
- `frontend/src/components/RankingList/RankingList.tsx`

### Arquivos Alterados (Testes)

- `src/test/java/com/cinerankai/application/service/GetMovieStatisticsServiceTest.java`
- `src/test/java/com/cinerankai/application/service/CreateMovieServiceTest.java`
- `src/test/java/com/cinerankai/application/service/GetMovieServiceTest.java`
- `src/test/java/com/cinerankai/api/controller/MovieControllerTest.java`
- `src/test/java/com/cinerankai/api/exception/handler/GlobalExceptionHandlerTest.java`

### Endpoints Afetados

| Endpoint | Mudança |
|----------|---------|
| `POST /movies` | Request body: `genre` → `genres` (array) |
| `PUT /movies/{id}` | Request body: `genre` → `genres` (array) |
| `GET /movies` | Response: `genre` → `genres` (array) |
| `GET /movies/{id}` | Response: `genre` → `genres` (array) |
| `GET /movies/ranking` | Response: `genre` → `genres` (array) |
| `GET /movies/statistics` | Contagem por gênero agora considera flatMap de múltiplos gêneros |

### Telas Afetadas

| Tela | Mudança |
|------|---------|
| Cadastro de filme | Campo "Gênero" → "Gêneros (separados por vírgula)" |
| Lista de filmes | Exibição: valor único → lista separada por vírgula |
| Ranking | Exibição: valor único → lista separada por vírgula |

### Logs de Erro Relevantes

```
[ERROR] checkstyle: A linha contém mais do que 120 caracteres (foram encontrados 159).
  → CreateMovieRequest.java:37
  → UpdateMovieRequest.java:37

[ERROR] GlobalExceptionHandlerTest.deveRetornar409QuandoDuplicateMovieExceptionLancada
  → Status expected:<409> but was:<400>
```

### Evidência de Teste Manual

No teste manual, o campo de gênero permaneceu como **input de texto livre digitável**. É possível:
- Digitar qualquer texto como gênero.
- Adicionar o **mesmo gênero várias vezes** (ex: "Drama, Drama, Drama") sem nenhuma validação de duplicidade.
- Não há autocomplete, sugestões ou lista pré-definida de gêneros.

---

## Relação com o Projeto Avaliativo

Este documento registra:

- **Um ciclo completo de geração com IA** — desde o prompt até o resultado funcional.
- **Uso de Zero-Shot Prompting** — técnica mais simples, sem exemplos ou refinamento.
- **Análise crítica da saída gerada** — identificação de limitações e problemas da solução.
- **Problemas encontrados durante a execução** — erros de Checkstyle, falhas em testes e necessidade de iterações adicionais.
- **Necessidade de refinamento posterior** — motivação clara para o próximo ciclo com Few-Shot.
- **Evidência prática do processo iterativo com IA** — demonstra que prompts simples geram soluções funcionais mas incompletas, justificando a evolução para técnicas mais sofisticadas de engenharia de prompts.

Este registro serve como **baseline** para comparação com o Ciclo 02 (Few-Shot), permitindo avaliar quantitativamente e qualitativamente a diferença entre as abordagens.

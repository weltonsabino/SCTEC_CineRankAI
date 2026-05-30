# Requirements Document

## Introduction

O domínio `movie-statistics` é responsável por calcular e expor estatísticas agregadas sobre os filmes cadastrados no CineRank AI. Ele gera métricas como média geral das notas, contagem de filmes por gênero, e destaques do melhor e pior filme avaliado.

É um domínio de leitura pura — não cria, altera nem remove dados. Consome os filmes gerenciados pelo domínio `movie-management` e aplica cálculos em memória. Implementa a regra de negócio RN09 e RN11 do `product.md`.

---

## Glossário

| Termo | Definição |
|-------|-----------|
| Estatística | Conjunto de métricas calculadas sobre as avaliações cadastradas |
| Média geral | Média aritmética das notas de todos os filmes cadastrados |
| Contagem por gênero | Número de filmes cadastrados agrupados por gênero |
| Melhor filme | Filme com a maior nota entre todos os cadastrados |
| Pior filme | Filme com a menor nota entre todos os cadastrados |
| `MovieStatisticsResponse` | DTO de saída com todas as métricas calculadas |
| `GenreCountResponse` | DTO auxiliar com gênero e quantidade de filmes naquele gênero |
| `GetMovieStatisticsUseCase` | Interface do caso de uso que calcula e retorna as estatísticas |

---

## Restrições de Implementação

- Este domínio NÃO modifica dados — é exclusivamente de leitura
- Depende do domínio `movie-management` estar completo (reutiliza `FindAllMoviesPort` e `Movie`)
- Não cria nova entidade JPA, repositório ou tabela
- Os cálculos são feitos em memória — sem queries SQL agregadas nesta versão
- Em caso de empate na maior ou menor nota, o critério de desempate é o ID menor (primeiro cadastrado)

---

## Requirements

### Requirement 1: Gerar Estatísticas Gerais

**User Story:** Como usuário, quero consultar estatísticas dos filmes avaliados, para que eu possa ter uma visão geral do meu acervo de avaliações.

#### Acceptance Criteria

1. THE `GET /movies/statistics` endpoint SHALL retornar status `200 OK` com um `MovieStatisticsResponse`
2. THE `MovieStatisticsResponse` SHALL conter: `totalMovies`, `averageRating`, `bestMovie`, `worstMovie`, `moviesByGenre`
3. THE campo `totalMovies` SHALL ser o número inteiro de filmes cadastrados
4. THE campo `averageRating` SHALL ser a média aritmética das notas de todos os filmes, arredondada para 2 casas decimais
5. THE campo `bestMovie` SHALL ser o `MovieResponse` do filme com a maior nota; em caso de empate, o de menor ID
6. THE campo `worstMovie` SHALL ser o `MovieResponse` do filme com a menor nota; em caso de empate, o de menor ID
7. THE campo `moviesByGenre` SHALL ser uma lista de `GenreCountResponse` com `genre` e `count`, ordenada por `count` decrescente

---

### Requirement 2: Comportamento com Acervo Vazio

**User Story:** Como usuário, quero que as estatísticas sejam retornadas mesmo sem filmes cadastrados, para que a aplicação não retorne erro em estado inicial.

#### Acceptance Criteria

1. WHEN não houver filmes cadastrados, THE `GET /movies/statistics` SHALL retornar `200 OK`
2. WHEN não houver filmes cadastrados, THE `totalMovies` SHALL ser `0`
3. WHEN não houver filmes cadastrados, THE `averageRating` SHALL ser `0.0`
4. WHEN não houver filmes cadastrados, THE `bestMovie` SHALL ser `null`
5. WHEN não houver filmes cadastrados, THE `worstMovie` SHALL ser `null`
6. WHEN não houver filmes cadastrados, THE `moviesByGenre` SHALL ser lista vazia `[]`

---

### Requirement 3: Consistência com Remoção de Filmes

**User Story:** Como usuário, quero que as estatísticas reflitam imediatamente a remoção de um filme, para que os dados estejam sempre atualizados.

#### Acceptance Criteria

1. WHEN um filme for removido via `DELETE /movies/{id}`, THE estatísticas SHALL ser recalculadas na próxima consulta a `GET /movies/statistics`
2. THE estatísticas SHALL ser calculadas dinamicamente a cada requisição — sem cache nesta versão

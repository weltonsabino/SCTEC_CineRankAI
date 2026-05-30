# Requirements Document

## Introduction

O domínio `movie-ranking` é responsável por gerar e expor o ranking dos filmes cadastrados no CineRank AI, ordenados por nota de forma decrescente. É uma funcionalidade de consulta — não cria, altera nem remove dados. Consome os filmes gerenciados pelo domínio `movie-management` e os apresenta em ordem de avaliação.

Este domínio implementa as regras de negócio RN08 e RN11 definidas no `product.md`.

---

## Glossário

| Termo | Definição |
|-------|-----------|
| Ranking | Lista de filmes ordenada por nota de forma decrescente |
| Posição | Índice do filme no ranking, começando em 1 |
| `MovieRankingResponse` | DTO de saída com dados do filme enriquecidos com a posição no ranking |
| Nota | Valor decimal entre 0 e 10 que determina a posição do filme no ranking |
| Empate | Situação em que dois ou mais filmes possuem a mesma nota |
| `GetMovieRankingUseCase` | Interface do caso de uso que retorna o ranking ordenado |

---

## Restrições de Implementação

- Este domínio NÃO modifica dados — é exclusivamente de leitura
- Este domínio NÃO implementa paginação nesta versão
- Depende do domínio `movie-management` estar completo (reutiliza `FindAllMoviesPort` e `Movie`)
- Não cria nova entidade JPA — reutiliza `MovieEntity` via port de saída existente
- O critério de desempate (filmes com mesma nota) é por ordem de cadastro (ID crescente)

---

## Requirements

### Requirement 1: Gerar Ranking de Filmes

**User Story:** Como usuário, quero consultar o ranking dos filmes mais bem avaliados, para que eu possa descobrir quais filmes tiveram as melhores notas.

#### Acceptance Criteria

1. THE `GET /movies/ranking` endpoint SHALL retornar status `200 OK` com uma lista de `MovieRankingResponse`
2. THE lista retornada SHALL estar ordenada por `rating` de forma decrescente (maior nota primeiro)
3. WHEN dois filmes tiverem a mesma nota, THE ordenação SHALL usar o `id` de forma crescente como critério de desempate
4. WHEN não houver filmes cadastrados, THE endpoint SHALL retornar `200 OK` com lista vazia `[]`
5. THE `MovieRankingResponse` SHALL conter: `position`, `id`, `title`, `genre`, `director`, `releaseYear`, `rating`, `comment`
6. THE campo `position` SHALL ser um inteiro sequencial começando em `1` para o filme com maior nota

---

### Requirement 2: Consistência com Remoção de Filmes

**User Story:** Como usuário, quero que o ranking reflita imediatamente a remoção de um filme, para que o ranking esteja sempre atualizado.

#### Acceptance Criteria

1. WHEN um filme for removido via `DELETE /movies/{id}`, THE ranking SHALL não incluir o filme removido na próxima consulta a `GET /movies/ranking`
2. THE ranking SHALL ser calculado dinamicamente a cada requisição — sem cache ou pré-computação nesta versão
3. WHEN o único filme cadastrado for removido, THE `GET /movies/ranking` SHALL retornar lista vazia `[]`

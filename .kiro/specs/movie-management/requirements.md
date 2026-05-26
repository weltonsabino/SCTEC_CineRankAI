# Requirements Document

## Introduction

O domínio `movie-management` é o núcleo funcional do CineRank AI. Ele cobre o ciclo completo de vida de um filme na aplicação: cadastro, consulta, atualização e remoção. É a entidade central do sistema — todos os outros domínios (`movie-ranking`, `movie-statistics`) dependem dos dados gerenciados aqui.

Este domínio implementa as regras de negócio RN01 a RN07 e RN10 a RN14 definidas no `product.md`, seguindo Clean Architecture com separação entre domínio, use cases, adapters e infraestrutura.

---

## Glossário

| Termo | Definição |
|-------|-----------|
| Filme | Entidade central da aplicação representando um filme assistido, com título, gênero, diretor, ano, nota e comentário |
| Nota | Valor decimal entre 0 e 10 (inclusive) que representa a avaliação do usuário para um filme |
| Comentário | Texto opcional que o usuário pode registrar junto à avaliação de um filme |
| Gênero | Categoria do filme (ex: Ação, Drama, Comédia) — campo obrigatório |
| Diretor | Nome do diretor do filme — campo obrigatório |
| Ano de lançamento | Ano em que o filme foi lançado — deve ser um valor numérico válido entre 1888 e o ano atual |
| Duplicata | Filme com mesmo título e mesmo ano de lançamento já existente no sistema |
| `Movie` | Modelo de domínio puro, sem anotações JPA |
| `MovieEntity` | Entidade JPA mapeada para o banco de dados H2 |
| `CreateMovieRequest` | DTO de entrada para cadastro de filme |
| `UpdateMovieRequest` | DTO de entrada para atualização de filme |
| `MovieResponse` | DTO de saída com dados do filme para a API |
| `MovieRepository` | Interface de repositório definida no domínio |
| `MovieJpaRepository` | Interface Spring Data JPA na camada de infraestrutura |
| Use Case | Interface que define uma operação de negócio (ex: `CreateMovieUseCase`) |
| Port de saída | Interface que define como o domínio acessa infraestrutura (ex: `SaveMoviePort`) |

---

## Restrições de Implementação

- Este domínio NÃO implementa ranking nem estatísticas (cobertos por `movie-ranking` e `movie-statistics`)
- Este domínio NÃO implementa tratamento centralizado de exceções HTTP (coberto por `error-handling`)
- Entidades JPA (`MovieEntity`) ficam exclusivamente em `infrastructure.persistence.entity`
- O modelo de domínio (`Movie`) não deve ter anotações JPA, Spring ou qualquer framework
- Depende do domínio `project-setup` estar completo
- Não há autenticação — todos os endpoints são públicos nesta versão

---

## Requirements

### Requirement 1: Cadastrar Filme

**User Story:** Como usuário, quero cadastrar um filme com título, gênero, diretor, ano, nota e comentário, para que eu possa registrar minha avaliação pessoal.

#### Acceptance Criteria

1. THE `POST /movies` endpoint SHALL aceitar um body JSON com os campos: `title` (obrigatório), `genre` (obrigatório), `director` (obrigatório), `releaseYear` (obrigatório), `rating` (obrigatório), `comment` (opcional)
2. WHEN um filme for cadastrado com sucesso, THE endpoint SHALL retornar status `201 Created` com o `MovieResponse` no body
3. IF o campo `title` estiver vazio ou nulo, THEN THE endpoint SHALL retornar `400 Bad Request` com mensagem descritiva
4. IF o campo `genre` estiver vazio ou nulo, THEN THE endpoint SHALL retornar `400 Bad Request`
5. IF o campo `director` estiver vazio ou nulo, THEN THE endpoint SHALL retornar `400 Bad Request`
6. IF o campo `releaseYear` for menor que `1888` ou maior que o ano atual, THEN THE endpoint SHALL retornar `400 Bad Request`
7. IF o campo `rating` for menor que `0` ou maior que `10`, THEN THE endpoint SHALL retornar `400 Bad Request`
8. IF já existir um filme com o mesmo `title` e `releaseYear`, THEN THE endpoint SHALL retornar `409 Conflict` com mensagem `"Filme já cadastrado com este título e ano"`
9. THE `MovieResponse` retornado SHALL conter: `id`, `title`, `genre`, `director`, `releaseYear`, `rating`, `comment`, `createdAt`

---

### Requirement 2: Listar Filmes

**User Story:** Como usuário, quero listar todos os filmes cadastrados, para que eu possa visualizar meu acervo de avaliações.

#### Acceptance Criteria

1. THE `GET /movies` endpoint SHALL retornar status `200 OK` com uma lista de `MovieResponse`
2. WHEN não houver filmes cadastrados, THE endpoint SHALL retornar `200 OK` com lista vazia `[]`
3. THE lista retornada SHALL conter todos os filmes cadastrados, sem filtro ou paginação nesta versão
4. WHEN houver filmes cadastrados, THE response SHALL incluir todos os campos do `MovieResponse` para cada filme

---

### Requirement 3: Buscar Filme por ID

**User Story:** Como usuário, quero buscar um filme pelo seu ID, para que eu possa visualizar os detalhes completos de uma avaliação específica.

#### Acceptance Criteria

1. THE `GET /movies/{id}` endpoint SHALL retornar status `200 OK` com o `MovieResponse` do filme encontrado
2. IF o filme com o `id` informado não existir, THEN THE endpoint SHALL retornar `404 Not Found` com mensagem `"Filme não encontrado com id: {id}"`
3. THE `MovieResponse` retornado SHALL conter todos os campos do filme: `id`, `title`, `genre`, `director`, `releaseYear`, `rating`, `comment`, `createdAt`

---

### Requirement 4: Atualizar Filme

**User Story:** Como usuário, quero atualizar os dados de um filme já cadastrado, para que eu possa corrigir informações ou alterar minha avaliação.

#### Acceptance Criteria

1. THE `PUT /movies/{id}` endpoint SHALL aceitar um body JSON com os mesmos campos do cadastro e retornar `200 OK` com o `MovieResponse` atualizado
2. IF o filme com o `id` informado não existir, THEN THE endpoint SHALL retornar `404 Not Found`
3. IF a atualização resultar em duplicata (mesmo `title` e `releaseYear` de outro filme existente), THEN THE endpoint SHALL retornar `409 Conflict`
4. WHEN a atualização for bem-sucedida, THE `MovieResponse` retornado SHALL refletir os novos valores
5. THE validações de campos obrigatórios e limites de `rating` e `releaseYear` SHALL ser aplicadas da mesma forma que no cadastro

---

### Requirement 5: Remover Filme

**User Story:** Como usuário, quero remover um filme do sistema, para que eu possa manter meu acervo atualizado.

#### Acceptance Criteria

1. THE `DELETE /movies/{id}` endpoint SHALL retornar `204 No Content` quando o filme for removido com sucesso
2. IF o filme com o `id` informado não existir, THEN THE endpoint SHALL retornar `404 Not Found`
3. WHEN um filme for removido, THE sistema SHALL garantir que ele não apareça mais em listagens, ranking ou estatísticas

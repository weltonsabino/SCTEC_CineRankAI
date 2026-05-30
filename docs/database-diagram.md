---
inclusion: always
---

# Database Diagram — CineRank AI

> **Versão:** 1.0.0
> **Data:** 2026-05-26
> **Status:** Documento oficial de persistência
> **Repositório:** [IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI](https://github.com/IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI)

---

## Objetivo

Este documento descreve oficialmente a modelagem do banco de dados do CineRank AI. Seu propósito é:

- Registrar as decisões de modelagem relacional e justificá-las
- Servir como referência para implementação das entidades JPA e repositórios
- Documentar restrições, validações e regras de dados aplicadas na camada de persistência
- Orientar futuras evoluções do esquema sem perda de rastreabilidade

### Papel do Banco no Projeto

O banco de dados é a camada de persistência da API REST. Toda informação cadastrada — filmes, notas, comentários — é armazenada e recuperada por meio dele. O ranking e as estatísticas são calculados em memória pela camada de aplicação a partir dos dados persistidos, sem lógica SQL complexa.

### H2 Database

O CineRank AI utiliza **H2 Database** em modo in-memory durante o desenvolvimento e testes. O H2 é um banco relacional escrito em Java, embutido diretamente no processo da JVM — sem instalação externa, sem configuração de servidor, sem dependências de ambiente.

A URL de conexão padrão é `jdbc:h2:mem:cinerankai`. O console web do H2 é acessível em `http://localhost:8080/h2-console` durante a execução local.

### Migração Futura para PostgreSQL

A arquitetura foi projetada para suportar migração para PostgreSQL sem alteração de código de negócio. A troca requer apenas:

1. Substituição da dependência H2 por `postgresql` no `pom.xml`
2. Atualização das propriedades de conexão em `application.yml`
3. Ajuste do dialeto Hibernate (automático via Spring Boot auto-configuration)

Nenhuma alteração em use cases, domínio ou controllers é necessária — a separação entre domínio e infraestrutura garante esse isolamento.

---

## Estratégia de Persistência

### Spring Data JPA

O CineRank AI utiliza **Spring Data JPA** como abstração oficial de persistência. Essa escolha elimina a necessidade de SQL manual para operações CRUD padrão, reduz boilerplate e garante consistência nas operações de banco.

Os repositórios são definidos como interfaces que estendem `JpaRepository<T, ID>`. O Spring Data gera automaticamente as implementações em tempo de execução.

### Hibernate

**Hibernate** é o provedor JPA utilizado. Ele é responsável por:

- Traduzir operações JPA em SQL específico para o banco configurado
- Gerenciar o ciclo de vida das entidades (transient, persistent, detached)
- Executar o DDL automático via `spring.jpa.hibernate.ddl-auto`
- Aplicar o mapeamento objeto-relacional definido nas anotações JPA

Em desenvolvimento, a propriedade `ddl-auto: create-drop` garante que o esquema seja criado ao iniciar e destruído ao encerrar a aplicação.

### Persistência em Memória

Com H2 in-memory, os dados existem apenas durante a execução da JVM. Ao reiniciar a aplicação, o banco é recriado do zero. Esse comportamento é intencional nesta versão — simplifica o ambiente de desenvolvimento e garante isolamento entre execuções de testes.

### Separação entre Domínio e Entidade JPA

Uma decisão arquitetural central do CineRank AI é a **separação estrita** entre o modelo de domínio e a entidade JPA:

| Elemento | Localização | Anotações | Propósito |
|----------|-------------|-----------|-----------|
| `Movie` | `domain.model` | Nenhuma | Modelo de negócio puro |
| `MovieEntity` | `infrastructure.persistence.entity` | `@Entity`, `@Table`, `@Column` | Mapeamento relacional |
| `MoviePersistenceMapper` | `infrastructure.persistence.mapper` | Nenhuma | Conversão entre as duas representações |

Essa separação garante que o domínio não seja contaminado por detalhes de infraestrutura e que mudanças no esquema do banco não impactem as regras de negócio.

---

## Entidades Principais

### Movie

A entidade `Movie` é o único agregado raiz do CineRank AI na versão atual. Representa um filme cadastrado pelo usuário com sua avaliação associada.

| Atributo | Tipo Java | Coluna SQL | Descrição |
|----------|-----------|------------|-----------|
| `id` | `Long` | `id` | Identificador único gerado automaticamente |
| `title` | `String` | `title` | Título do filme — obrigatório, único por ano |
| `genres` | `List<Genre>` | tabela `movie_genres` | Gêneros cinematográficos — enum, 1 a 5 por filme |
| `director` | `String` | `director` | Nome do diretor — obrigatório |
| `releaseYear` | `Integer` | `release_year` | Ano de lançamento — entre 1888 e o ano atual |
| `rating` | `Double` | `rating` | Nota atribuída pelo usuário — entre 0.0 e 10.0 |
| `comment` | `String` | `comment` | Comentário opcional sobre o filme |
| `createdAt` | `LocalDateTime` | `created_at` | Data e hora de criação do registro |
| `updatedAt` | `LocalDateTime` | `updated_at` | Data e hora da última atualização |

#### Detalhamento dos Atributos

**`id`** — Chave primária gerada automaticamente pela estratégia `IDENTITY` do JPA. Tipo `Long` para suportar grandes volumes sem risco de overflow. Nunca exposto em requests de criação.

**`title`** — Título do filme conforme cadastrado pelo usuário. Obrigatório, não pode ser nulo ou vazio. Combinado com `releaseYear`, forma a restrição de unicidade que previne duplicatas (RN07).

**`genres`** — Lista de gêneros cinematográficos representados pelo enum `Genre` (ex: ACTION, DRAMA, COMEDY). Obrigatório — mínimo 1, máximo 5 gêneros por filme. Armazenados na tabela auxiliar `movie_genres` via `@ElementCollection` com `@Enumerated(EnumType.STRING)`. Duplicatas são removidas automaticamente. Gêneros inválidos são rejeitados com erro 400.

**`director`** — Nome do diretor do filme. Obrigatório. Permite futuras consultas e agrupamentos por diretor.

**`releaseYear`** — Ano de lançamento do filme. Deve ser um inteiro válido entre 1888 (primeiro filme da história) e o ano corrente. Combinado com `title` para unicidade.

**`rating`** — Nota atribuída pelo usuário, representando sua avaliação pessoal do filme. Valor decimal entre 0.0 e 10.0 inclusive. Campo central para o ranking e as estatísticas.

**`comment`** — Comentário textual opcional. Pode ser nulo ou vazio. Sem limite rígido de tamanho na versão atual, mas recomenda-se `TEXT` ou `VARCHAR(2000)` para controle.

**`createdAt`** — Timestamp de criação do registro. Preenchido automaticamente na inserção. Não pode ser alterado após a criação. Utilizado para rastreabilidade e desempate no ranking (filmes com mesma nota são ordenados por `id` ASC, que reflete a ordem de criação).

**`updatedAt`** — Timestamp da última modificação. Atualizado automaticamente em cada operação de `UPDATE`. Permite rastrear quando a avaliação foi alterada pela última vez.

---

## Regras de Dados

### Obrigatoriedade

| Campo | Obrigatório | Justificativa |
|-------|-------------|---------------|
| `id` | Gerado automaticamente | Chave primária — não informado pelo usuário |
| `title` | Sim | Identificação principal do filme (RN01) |
| `genres` | Sim (mín. 1, máx. 5) | Necessário para estatísticas por gênero (RN02) |
| `director` | Sim | Informação essencial do filme (RN03) |
| `releaseYear` | Sim | Necessário para unicidade e validação temporal (RN04) |
| `rating` | Sim | Razão de existência do sistema — sem nota não há ranking (RN05) |
| `comment` | Não | Opcional — usuário pode não querer comentar (RN06) |
| `createdAt` | Gerado automaticamente | Auditoria — preenchido pelo sistema |
| `updatedAt` | Gerado automaticamente | Auditoria — preenchido pelo sistema |

### Tamanhos e Limites

| Campo | Tipo SQL | Tamanho | Observação |
|-------|----------|---------|------------|
| `title` | `VARCHAR` | 255 | Padrão JPA; suficiente para títulos de filmes |
| `genres` | `VARCHAR` (tabela `movie_genres`) | 50 | Enum name — ex: ACTION, DRAMA |
| `director` | `VARCHAR` | 255 | Nomes de diretores podem ser longos |
| `comment` | `VARCHAR` | 2000 | Comentários livres — limite generoso |
| `rating` | `DOUBLE` | — | Precisão dupla para decimais como 7.5, 9.25 |
| `release_year` | `INTEGER` | — | Ano de 4 dígitos |

### Unicidade

A combinação `(title, releaseYear)` deve ser única na tabela `movies`. Essa restrição implementa a regra de negócio RN07 — não pode existir dois filmes com o mesmo título e ano de lançamento.

A restrição é aplicada em dois níveis:
1. **Aplicação** — o use case `CreateMovieService` verifica a existência antes de persistir, lançando `DuplicateMovieException` (409 Conflict) se encontrar duplicata
2. **Banco de dados** — constraint `UNIQUE (title, release_year)` na tabela garante integridade mesmo em cenários de concorrência

### Validações

| Campo | Validação | Regra |
|-------|-----------|-------|
| `title` | `@NotBlank` | Não pode ser nulo, vazio ou apenas espaços |
| `genres` | `@NotEmpty`, `@Size(max=5)` | Mínimo 1, máximo 5 gêneros; valores do enum Genre |
| `director` | `@NotBlank` | Não pode ser nulo, vazio ou apenas espaços |
| `releaseYear` | `@NotNull`, `@Min(1888)`, `@Max(anoAtual)` | Inteiro entre 1888 e o ano corrente |
| `rating` | `@NotNull`, `@DecimalMin("0.0")`, `@DecimalMax("10.0")` | Decimal entre 0.0 e 10.0 inclusive |

### Limites da Nota

A nota (`rating`) segue os seguintes limites:

- **Mínimo:** `0.0` — filme considerado péssimo
- **Máximo:** `10.0` — filme considerado perfeito
- **Precisão:** `Double` — suporta valores como `7.5`, `8.25`, `9.0`
- **Validação:** aplicada no DTO de request via Bean Validation antes de chegar ao use case

---

## Diagrama ER

```mermaid
erDiagram
    MOVIES {
        BIGINT id PK "Chave primária auto-incrementada"
        VARCHAR title "Título do filme (NOT NULL)"
        VARCHAR director "Nome do diretor (NOT NULL)"
        INTEGER release_year "Ano de lançamento (NOT NULL)"
        DOUBLE rating "Nota 0.0 a 10.0 (NOT NULL)"
        VARCHAR comment "Comentário opcional (NULL)"
        TIMESTAMP created_at "Data de criação (NOT NULL)"
        TIMESTAMP updated_at "Data de atualização (NOT NULL)"
    }

    MOVIE_GENRES {
        BIGINT movie_id FK "FK para movies.id"
        VARCHAR genres "Nome do enum Genre (NOT NULL)"
    }

    MOVIES ||--o{ MOVIE_GENRES : "possui"
```

> **Nota sobre o diagrama:** O modelo de dados é composto por duas tabelas — `MOVIES` (agregado raiz) e `MOVIE_GENRES` (tabela auxiliar via `@ElementCollection`). A tabela `movie_genres` armazena os gêneros como `@Enumerated(EnumType.STRING)`, permitindo múltiplos gêneros por filme (1 a 5).

---

## Estrutura da Tabela Movie

| Coluna | Tipo SQL | Obrigatório | Descrição |
|--------|----------|-------------|-----------|
| `id` | `BIGINT` | Sim (auto) | Chave primária gerada automaticamente via `IDENTITY` |
| `title` | `VARCHAR(255)` | Sim | Título do filme; parte da constraint de unicidade |
| `director` | `VARCHAR(255)` | Sim | Nome do diretor do filme |
| `release_year` | `INTEGER` | Sim | Ano de lançamento; parte da constraint de unicidade |
| `rating` | `DOUBLE` | Sim | Nota do usuário entre 0.0 e 10.0; base do ranking |
| `comment` | `VARCHAR(2000)` | Não | Comentário livre do usuário; pode ser nulo |
| `created_at` | `TIMESTAMP` | Sim (auto) | Preenchido automaticamente na inserção |
| `updated_at` | `TIMESTAMP` | Sim (auto) | Atualizado automaticamente em cada modificação |

### Tabela movie_genres

| Coluna | Tipo SQL | Obrigatório | Descrição |
|--------|----------|-------------|-----------|
| `movie_entity_id` | `BIGINT` | Sim | FK para `movies.id` — identifica o filme |
| `genres` | `VARCHAR(50)` | Sim | Nome do enum Genre (ex: ACTION, DRAMA, SCI_FI) |

### Constraints

| Tipo | Nome | Definição |
|------|------|-----------|
| Primary Key | `pk_movies_id` | `PRIMARY KEY (id)` |
| Unique | `uq_movies_title_year` | `UNIQUE (title, release_year)` |
| Not Null | — | `title`, `director`, `release_year`, `rating`, `created_at`, `updated_at` |
| Check | `chk_movies_rating` | `rating >= 0.0 AND rating <= 10.0` |
| Check | `chk_movies_year` | `release_year >= 1888` |
| Foreign Key | `fk_movie_genres_movie` | `movie_genres.movie_entity_id → movies.id` |

---

## Estratégia de IDs

### Geração Automática

O campo `id` é gerado automaticamente pelo banco de dados. A estratégia utilizada é `GenerationType.IDENTITY`, que delega a geração ao mecanismo nativo do banco — `AUTO_INCREMENT` no H2 e `SERIAL`/`IDENTITY` no PostgreSQL.

Essa estratégia foi escolhida por:
- Compatibilidade nativa com H2 e PostgreSQL sem configuração adicional
- Simplicidade — sem necessidade de sequences ou tabelas auxiliares
- Performance — o banco gerencia o incremento de forma eficiente

### Tipo Long

O identificador é do tipo `Long` (equivalente a `BIGINT` no SQL). Essa escolha garante:
- Suporte a até `9.223.372.036.854.775.807` registros — sem risco de overflow prático
- Compatibilidade com Spring Data JPA (`JpaRepository<MovieEntity, Long>`)
- Consistência com as convenções do ecossistema Spring Boot

### Estratégia JPA

```
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
```

O `id` nunca é informado pelo cliente em operações de criação (`POST /movies`). O DTO de request não expõe esse campo. O `id` gerado é retornado no DTO de response após a persistência bem-sucedida.

---

## Estratégia de Auditoria

### createdAt

O campo `created_at` registra o momento exato em que o registro foi inserido no banco. É preenchido automaticamente na criação e **nunca alterado** em operações subsequentes.

Implementação recomendada via `@PrePersist` na entidade JPA ou via `@CreatedDate` com Spring Data Auditing habilitado (`@EnableJpaAuditing`).

### updatedAt

O campo `updated_at` registra o momento da última modificação do registro. É preenchido automaticamente tanto na criação quanto em cada operação de atualização (`PUT /movies/{id}`).

Implementação recomendada via `@PreUpdate` na entidade JPA ou via `@LastModifiedDate` com Spring Data Auditing.

### Rastreabilidade

Os campos de auditoria servem a múltiplos propósitos:

| Propósito | Uso |
|-----------|-----|
| **Rastreabilidade** | Saber quando cada filme foi cadastrado e quando foi avaliado pela última vez |
| **Desempate no ranking** | Filmes com mesma nota são ordenados por `id` ASC (reflete ordem de criação) |
| **Debugging** | Identificar inconsistências temporais em operações de atualização |
| **Evolução futura** | Base para histórico de alterações e auditoria avançada |
| **Evidência acadêmica** | Demonstra boas práticas de modelagem relacional no projeto avaliativo |

---

## Integração com o Backend

### Repositories

O contrato de persistência é definido pela interface `MovieRepository` no pacote `domain.repository`. Essa interface declara as operações necessárias para o domínio sem conhecer detalhes de implementação.

A implementação concreta é `MovieJpaRepository`, localizada em `infrastructure.persistence.repository`, que estende `JpaRepository<MovieEntity, Long>` e implementa `MovieRepository`. O Spring Data JPA gera automaticamente as implementações dos métodos padrão.

Métodos customizados necessários (ex: verificação de duplicata, busca por título e ano) são declarados na interface e implementados via JPQL ou query derivada do Spring Data.

### Entities

A entidade JPA `MovieEntity` (pacote `infrastructure.persistence.entity`) é a representação do banco de dados. Contém todas as anotações JPA (`@Entity`, `@Table`, `@Column`, `@Id`, `@GeneratedValue`) e é completamente isolada do domínio.

A entidade JPA **nunca** é exposta fora da camada de infraestrutura — nem em controllers, nem em use cases, nem em DTOs de response.

### Mappers

O `MoviePersistenceMapper` (pacote `infrastructure.persistence.mapper`) é responsável pela conversão bidirecional entre o modelo de domínio (`Movie`) e a entidade JPA (`MovieEntity`):

| Conversão | Método | Uso |
|-----------|--------|-----|
| `Movie` → `MovieEntity` | `toEntity(Movie)` | Antes de persistir |
| `MovieEntity` → `Movie` | `toDomain(MovieEntity)` | Após recuperar do banco |

O `MovieMapper` (pacote `api.mapper`) realiza a conversão entre DTOs e domínio:

| Conversão | Método | Uso |
|-----------|--------|-----|
| `CreateMovieRequest` → `Movie` | `toDomain(CreateMovieRequest)` | No controller, antes do use case |
| `Movie` → `MovieResponse` | `toResponse(Movie)` | No controller, após o use case |
| `Movie` → `MovieRankingResponse` | `toRankingResponse(Movie, int)` | No use case de ranking |

### DTOs

| DTO | Pacote | Uso |
|-----|--------|-----|
| `CreateMovieRequest` | `api.dto.request` | Body do `POST /movies` — com validações Bean Validation |
| `UpdateMovieRequest` | `api.dto.request` | Body do `PUT /movies/{id}` — com validações Bean Validation |
| `MovieResponse` | `api.dto.response` | Response de `GET /movies`, `GET /movies/{id}`, `POST /movies`, `PUT /movies/{id}` |
| `MovieRankingResponse` | `api.dto.response` | Response de `GET /movies/ranking` — inclui posição no ranking |
| `MovieStatisticsResponse` | `api.dto.response` | Response de `GET /movies/statistics` — métricas agregadas |

### Use Cases

Os use cases acessam o banco exclusivamente por meio da interface `MovieRepository`. Nunca acessam `MovieJpaRepository` ou `MovieEntity` diretamente.

| Use Case | Operação de Banco | Descrição |
|----------|-------------------|-----------|
| `CreateMovieService` | `existsByTitleAndReleaseYear`, `save` | Verifica duplicata e persiste |
| `GetAllMoviesService` | `findAll` | Recupera todos os filmes |
| `GetMovieByIdService` | `findById` | Recupera filme por ID |
| `UpdateMovieService` | `findById`, `save` | Atualiza dados do filme |
| `DeleteMovieService` | `findById`, `deleteById` | Remove filme por ID |
| `GetMovieRankingService` | `findAll` | Recupera todos e ordena em memória |
| `GetMovieStatisticsService` | `findAll` | Recupera todos e calcula métricas em memória |

---

## Possíveis Evoluções

As evoluções abaixo representam extensões naturais do modelo de dados para versões futuras do CineRank AI. Cada item introduziria novas tabelas e relacionamentos ao esquema atual.

### Usuários (`users`)

Introdução de autenticação e perfis individuais. Cada usuário teria seu próprio acervo de filmes avaliados. Relacionamento: `users` 1—N `movies`.

### Favoritos (`favorites`)

Tabela de associação entre usuários e filmes marcados como favoritos. Relacionamento N—N entre `users` e `movies` via tabela `favorites`.

### Reviews Separadas (`reviews`)

Separação da avaliação (nota + comentário) do cadastro do filme. Um filme poderia ter múltiplas avaliações de diferentes usuários. Relacionamento: `movies` 1—N `reviews`, `users` 1—N `reviews`.

### Autenticação (`refresh_tokens`)

Tabela para gerenciamento de tokens JWT de refresh. Relacionamento: `users` 1—N `refresh_tokens`.

### Categorias / Tags (`categories`, `movie_categories`)

Sistema de categorização múltipla de filmes. Um filme poderia pertencer a múltiplas categorias. Relacionamento N—N via tabela `movie_categories`.

### Paginação

Não requer nova tabela — apenas adição de parâmetros `page` e `size` nos endpoints de listagem e uso de `Pageable` nos repositórios Spring Data JPA.

### Histórico de Alterações (`movie_history`)

Tabela de auditoria que registra cada alteração realizada em um filme, com valor anterior, valor novo, campo alterado e timestamp. Relacionamento: `movies` 1—N `movie_history`.

---

## Relação com o Projeto Avaliativo

### Planejamento

A modelagem do banco foi planejada em conjunto com o PRD (`docs/prd.md`) e o C4 Model (`docs/c4-model.md`). As regras de dados refletem diretamente as regras de negócio definidas no PRD (RN01 a RN14), garantindo consistência entre documentação e implementação.

### Documentação

Este documento serve como artefato oficial de persistência do projeto avaliativo. Demonstra capacidade de:
- Modelar entidades relacionais com decisões justificadas
- Aplicar restrições de integridade em múltiplos níveis (aplicação e banco)
- Documentar estratégias de auditoria e geração de IDs
- Planejar evoluções futuras do esquema

### Arquitetura

A separação entre `Movie` (domínio), `MovieEntity` (JPA) e `MoviePersistenceMapper` (conversão) demonstra aplicação prática da **Clean Architecture** e do **Dependency Inversion Principle** — o domínio não conhece o banco, e o banco não conhece o domínio.

### Uso de IA

Este documento foi gerado com apoio de IA generativa, com base na análise do repositório, PRD, C4 Model, steerings técnicos e regras de negócio definidas. O prompt original está registrado em `docs/prompts/` com metadados completos de autoria e data/hora.

### Evidências Técnicas

Em conjunto com o PRD, o C4 Model e os prompts registrados, este documento forma o conjunto de artefatos que evidencia:
- Uso estruturado de IA em todas as etapas do desenvolvimento
- Capacidade de produzir documentação técnica de qualidade corporativa
- Consistência arquitetural entre modelagem, código e documentação
- Rastreabilidade completa das decisões de design

---

*Documento gerado com apoio de IA — CineRank AI · Projeto Avaliativo · IA para Desenvolvedores*

# 🎬 CineRank AI

Sistema de avaliação e ranking de filmes desenvolvido com Java 21 e Spring Boot no backend e React + TypeScript no frontend, utilizando Inteligência Artificial como apoio em todas as etapas do ciclo de desenvolvimento de software.

[![Java](https://img.shields.io/badge/Java-21-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.5-brightgreen)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18.3-61DAFB)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.6-blue)](https://www.typescriptlang.org/)
[![Maven](https://img.shields.io/badge/Maven-3.9+-blue)](https://maven.apache.org/)

> 🔗 **Repositório:** [github.com/IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI](https://github.com/IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI)
> 📋 **Kanban:** [GitHub Projects — CineRank AI](https://github.com/orgs/IA-para-DEVs-SCTEC-T2/projects/19)

---

## 📚 Sobre o Projeto

### Problema Resolvido

Usuários que assistem filmes em múltiplas plataformas de streaming não possuem uma forma centralizada e simples para registrar avaliações pessoais, organizar seu acervo e consultar quais filmes mais gostaram. Ferramentas existentes são genéricas, voltadas para avaliações públicas ou exigem cadastro em plataformas externas.

### Solução

O **CineRank AI** é uma aplicação fullstack composta por uma API REST (backend) e uma interface web (frontend) que permite aos usuários cadastrar filmes assistidos, atribuir notas (0 a 10), registrar comentários e visualizar rankings e estatísticas gerados automaticamente.

A aplicação gera automaticamente:
- ranking dos filmes mais bem avaliados (ordenado por nota decrescente);
- média geral das avaliações;
- estatísticas por gênero (contagem individual via flatMap);
- destaque dos melhores e piores filmes avaliados.

O principal objetivo do projeto é demonstrar o uso estruturado de Inteligência Artificial no desenvolvimento de software, incluindo planejamento, geração de código, refatoração, testes, documentação, CI/CD e análise crítica de respostas geradas por IA.

---

## 🤖 Ferramentas de IA Utilizadas

| Ferramenta | Tipo | Uso no Projeto |
|---|---|---|
| **Kiro** (IDE com IA integrada — Claude) | IDE + Agente de código | Geração de código, refatoração, testes, documentação, CI/CD, steering files, hooks e specs |
| **ChatGPT** (OpenAI) | LLM conversacional | Estruturação e refinamento de prompts enviados ao Kiro, otimização de tokens |

### Etapas com Uso de IA

| Etapa | Como a IA foi utilizada |
|---|---|
| Planejamento | Definição de requisitos, PRD, arquitetura (Clean + Hexagonal), organização de pacotes |
| Geração de código | Controllers, services, use cases, DTOs, mappers, entidades, frontend completo |
| Refatoração | Correção de Checkstyle, migração de gênero único para múltiplos gêneros com enum |
| Testes | Geração de testes unitários (JUnit 5 + Mockito), controller (MockMvc) e frontend (Vitest) |
| Documentação | README, Swagger annotations, steerings, PRD, diagramas, documentação de ciclos |
| CI/CD | Pipeline GitHub Actions com jobs backend e frontend |
| Revisão Crítica | Identificação de erros da IA (arquivo sobrescrito, checkstyle, testes falhando) e correção |

Todos os prompts utilizados são rastreados em `docs/prompts/` com metadados de autoria, data e conteúdo integral.

---

## 🎯 Padrões de Prompting Aplicados

O projeto documenta 3 ciclos completos de engenharia de prompts aplicados à feature de múltiplos gêneros por filme, demonstrando evolução mensurável:

### Ciclo 01 — Zero-Shot Prompting

Instrução simples e direta, sem exemplos ou critérios técnicos:

```
Preciso ajustar o cadastro de filmes.
Hoje a aplicação permite informar apenas um gênero para cada filme, mas quero permitir mais de um gênero.
Altere a aplicação para permitir cadastrar múltiplos gêneros em um filme.
Atualize o que for necessário no backend e no frontend para isso funcionar.
```

**Resultado:** Solução funcional mas simplista — `List<String>` sem validação, input de texto com vírgula, sem padronização. Necessitou 3+ iterações de correção (checkstyle, testes falhando).

### Ciclo 02 — Few-Shot Prompting

Prompt estruturado com exemplos concretos, checklist técnico e critérios de aceite:

```
Exemplo esperado no backend:
ANTES: {"genre": "ação"}
DEPOIS: {"genres": ["ACTION","THRILLER"]}

Checklist técnico obrigatório:
- Criar enum Genre no domínio com lista fixa de gêneros
- Implementar @ElementCollection
- Adicionar validação: mínimo 1 gênero obrigatório
- Gênero inválido deve retornar erro adequado
- Refatorar frontend: substituir input texto, implementar multi-select
[...]
```

**Resultado:** Solução profissional — Enum `Genre` com 27 valores, `InvalidGenreException`, componente `GenreSelect` com chips visuais, endpoint `GET /movies/genres`. Apenas 1 problema (arquivo sobrescrito).

### Ciclo 03 — Refinamento Dirigido

Prompt cirúrgico endereçando limitações específicas do ciclo anterior:

- `@Size(max = 5)` para limitar gêneros por filme
- Teste específico para `InvalidGenreException`
- ARIA labels completos no componente `GenreSelect`
- Ordenação alfabética dos gêneros (locale pt-BR)
- Atualização de documentação global

**Resultado:** Execução limpa em uma única passada, 0 problemas, 41 testes passando.

### Evolução Mensurável

| Métrica | Ciclo 01 | Ciclo 02 | Ciclo 03 |
|---------|----------|----------|----------|
| Iterações de correção | 3+ | 2 | 0 |
| Problemas de build | 2 | 1 | 0 |
| Qualidade da solução | Funcional | Profissional | Polida |

> 📄 Documentação completa: [`docs/requisito3ciclos/`](docs/requisito3ciclos/)

---

## 🏗️ Arquitetura

### Backend — Clean Architecture + Hexagonal

```
api → application → domain
infrastructure → application → domain
```

Dependências sempre apontam para dentro (em direção ao domínio). O domínio não conhece frameworks, JPA ou HTTP.

#### Estrutura de Pacotes (Backend)

```
src/main/java/com/cinerankai/
├── api/
│   ├── controller/          ← MovieController (REST endpoints)
│   ├── dto/
│   │   ├── request/         ← CreateMovieRequest, UpdateMovieRequest
│   │   └── response/        ← MovieResponse, MovieRankingResponse, MovieStatisticsResponse,
│   │                           GenreResponse, GenreCountResponse, ErrorResponse
│   ├── mapper/              ← MovieMapper (DTO ↔ Domain)
│   └── exception/handler/   ← GlobalExceptionHandler (@ControllerAdvice)
├── application/
│   ├── port/
│   │   ├── in/              ← Use case interfaces (CreateMovieUseCase, etc.)
│   │   └── out/             ← Port interfaces (SaveMoviePort, FindMovieByIdPort, etc.)
│   ├── service/             ← Implementações dos use cases
│   └── exception/           ← DuplicateMovieException, MovieNotFoundException, InvalidGenreException
├── domain/
│   ├── model/               ← Movie, Genre (enum), MovieStatistics
│   └── repository/          ← Interfaces de repositório
└── infrastructure/
    ├── persistence/
    │   ├── entity/          ← MovieEntity (JPA)
    │   ├── repository/      ← MovieJpaRepository (Spring Data)
    │   └── mapper/          ← MoviePersistenceMapper (Entity ↔ Domain)
    ├── configuration/       ← CorsConfig, WebMvcConfigurer
    └── documentation/       ← OpenApiConfig
```

#### Estrutura de Pastas (Frontend)

```
frontend/
├── src/
│   ├── components/
│   │   ├── Alert/
│   │   ├── GenreSelect/     ← Multi-select com chips e ARIA
│   │   ├── LoadingSpinner/
│   │   ├── MovieForm/
│   │   ├── MovieList/
│   │   ├── Navbar/
│   │   ├── RankingList/
│   │   └── StatisticsPanel/
│   ├── pages/
│   │   ├── Home/
│   │   ├── Movies/          ← MoviesPage + MovieFormPage
│   │   ├── Ranking/
│   │   └── Statistics/
│   ├── services/
│   │   ├── api.ts           ← Instância Axios configurada
│   │   └── movieService.ts  ← findAll, create, remove, getRanking, getStatistics, getGenres
│   ├── test/
│   │   └── components/      ← Alert.test, MovieList.test, RankingList.test
│   ├── types/
│   │   └── movie.ts         ← Movie, CreateMovieRequest, MovieRankingItem, MovieStatistics, GenreOption
│   ├── App.tsx
│   └── main.tsx
├── .env
├── .env.example
├── index.html
├── package.json
├── tsconfig.json
└── vite.config.ts
```

---

## 🚀 Funcionalidades

### API (Backend)

| Funcionalidade | Método | Endpoint | Status |
|---|---|---|---|
| Cadastrar filme | `POST` | `/movies` | 201 / 400 / 409 |
| Listar filmes | `GET` | `/movies` | 200 |
| Buscar filme por ID | `GET` | `/movies/{id}` | 200 / 404 |
| Atualizar filme | `PUT` | `/movies/{id}` | 200 / 400 / 404 / 409 |
| Remover filme | `DELETE` | `/movies/{id}` | 204 / 404 |
| Listar gêneros disponíveis | `GET` | `/movies/genres` | 200 |
| Ranking de filmes | `GET` | `/movies/ranking` | 200 |
| Estatísticas | `GET` | `/movies/statistics` | 200 |

### Interface Web (Frontend)

| Tela | Rota | Descrição |
|---|---|---|
| Home | `/` | Resumo do CineRank AI e navegação principal |
| Cadastrar Filme | `/movies/new` | Formulário com multi-select de gêneros (chips) |
| Lista de Filmes | `/movies` | Todos os filmes cadastrados com opção de remover |
| Ranking | `/ranking` | Filmes ordenados por nota decrescente com posição |
| Estatísticas | `/statistics` | Média geral, quantidade por gênero, melhor e pior filme |

---

## 📡 Cenários de Uso com Exemplos de Entrada e Saída

### Cadastrar um filme

**Request:** `POST /movies`

```json
{
  "title": "O Poderoso Chefão",
  "genres": ["DRAMA", "CRIME"],
  "director": "Francis Ford Coppola",
  "releaseYear": 1972,
  "rating": 9.5,
  "comment": "Um clássico absoluto do cinema."
}
```

**Response:** `201 Created`

```json
{
  "id": 1,
  "title": "O Poderoso Chefão",
  "genres": ["DRAMA", "CRIME"],
  "director": "Francis Ford Coppola",
  "releaseYear": 1972,
  "rating": 9.5,
  "comment": "Um clássico absoluto do cinema.",
  "createdAt": "2026-05-30T03:00:00",
  "updatedAt": "2026-05-30T03:00:00"
}
```

### Erro de validação

**Request:** `POST /movies` (sem título)

```json
{
  "genres": ["DRAMA"],
  "director": "Diretor",
  "releaseYear": 2000,
  "rating": 8.0
}
```

**Response:** `400 Bad Request`

```json
{
  "timestamp": "2026-05-30T03:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "O título é obrigatório",
  "path": "/movies"
}
```

### Consultar ranking

**Request:** `GET /movies/ranking`

**Response:** `200 OK`

```json
[
  {
    "position": 1,
    "id": 1,
    "title": "O Poderoso Chefão",
    "genres": ["DRAMA", "CRIME"],
    "director": "Francis Ford Coppola",
    "releaseYear": 1972,
    "rating": 9.5,
    "comment": "Um clássico absoluto do cinema."
  },
  {
    "position": 2,
    "id": 2,
    "title": "Interestelar",
    "genres": ["SCI_FI", "DRAMA"],
    "director": "Christopher Nolan",
    "releaseYear": 2014,
    "rating": 9.0,
    "comment": null
  }
]
```

### Consultar estatísticas

**Request:** `GET /movies/statistics`

**Response:** `200 OK`

```json
{
  "totalMovies": 2,
  "averageRating": 9.25,
  "bestMovie": {
    "id": 1,
    "title": "O Poderoso Chefão",
    "genres": ["DRAMA", "CRIME"],
    "director": "Francis Ford Coppola",
    "releaseYear": 1972,
    "rating": 9.5,
    "comment": "Um clássico absoluto do cinema.",
    "createdAt": "2026-05-30T03:00:00",
    "updatedAt": "2026-05-30T03:00:00"
  },
  "worstMovie": {
    "id": 2,
    "title": "Interestelar",
    "genres": ["SCI_FI", "DRAMA"],
    "director": "Christopher Nolan",
    "releaseYear": 2014,
    "rating": 9.0,
    "comment": null,
    "createdAt": "2026-05-30T03:00:00",
    "updatedAt": "2026-05-30T03:00:00"
  },
  "moviesByGenre": [
    { "genre": "DRAMA", "count": 2 },
    { "genre": "CRIME", "count": 1 },
    { "genre": "SCI_FI", "count": 1 }
  ]
}
```

### Listar gêneros disponíveis

**Request:** `GET /movies/genres`

**Response:** `200 OK`

```json
[
  { "value": "ACTION", "label": "Ação" },
  { "value": "ANIME", "label": "Anime" },
  { "value": "ANIMATION", "label": "Animação" },
  { "value": "DRAMA", "label": "Drama" },
  { "value": "SCI_FI", "label": "Ficção Científica" }
]
```

> Nota: A API retorna 27 gêneros disponíveis. Exemplo reduzido para brevidade.

---

## 🛠️ Tecnologias Utilizadas

### Backend

| Tecnologia | Versão | Finalidade |
|---|---|---|
| Java | 21 | Linguagem principal |
| Spring Boot | 3.4.5 | Framework de aplicação |
| Spring Web | — | Camada REST |
| Spring Validation | — | Bean Validation (`@Valid`) |
| Spring Data JPA | — | Abstração de persistência |
| Hibernate | — | Provedor JPA |
| H2 Database | — | Banco em memória (dev/testes) |
| Lombok | — | Redução de boilerplate |
| Springdoc OpenAPI | 2.8.8 | Swagger UI |
| Checkstyle | 10.21.4 | Análise estática de estilo |

### Frontend

| Tecnologia | Versão | Finalidade |
|---|---|---|
| React | 18.3.1 | Biblioteca de componentes |
| TypeScript | 5.6.3 | Tipagem estática |
| Vite | 5.4.11 | Build tool e dev server |
| Axios | 1.7.9 | Cliente HTTP |
| React Router DOM | 6.28.0 | Roteamento SPA |
| CSS Modules | — | Estilização com escopo local |
| Vitest | 2.1.8 | Framework de testes |
| Testing Library | 16.1.0 | Testes de componentes |
| ESLint | 9.15.0 | Linting |

### DevOps

| Tecnologia | Finalidade |
|---|---|
| Maven | Build e gerenciamento de dependências |
| GitHub Actions | Pipeline CI/CD |
| Checkstyle (Maven Plugin 3.6.0) | Lint no build |

---

## ▶️ Como Executar

### Pré-requisitos

- Java 21
- Maven 3.9+
- Node.js 18+ e npm

### Backend

```bash
# Na raiz do projeto
mvn clean compile       # Compilar (inclui Checkstyle)
mvn test                # Executar testes (41 testes)
mvn spring-boot:run     # Iniciar a aplicação na porta 8080
mvn clean package       # Gerar JAR
```

### Frontend

```bash
cd frontend
npm install             # Instalar dependências
npm run dev             # Iniciar dev server (http://localhost:5173)
npm run build           # Gerar build de produção
npm run test            # Executar testes (Vitest)
npm run lint            # Executar ESLint
```

### Configuração do Frontend

Crie o arquivo `frontend/.env` com base em `frontend/.env.example`:

```env
VITE_API_BASE_URL=http://localhost:8080
```

---

## 🌐 URLs Locais

| Recurso | URL |
|---|---|
| Frontend | `http://localhost:5173` |
| API (Backend) | `http://localhost:8080` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |
| H2 Console | `http://localhost:8080/h2-console` |

---

## 📌 Regras de Negócio

| # | Regra |
|---|---|
| RN01 | Título obrigatório (`@NotBlank`, máx. 255 caracteres) |
| RN02 | Gêneros obrigatórios — mínimo 1, máximo 5 valores do enum `Genre` (27 opções) |
| RN03 | Diretor obrigatório (`@NotBlank`, máx. 255 caracteres) |
| RN04 | Ano de lançamento entre 1888 e 2100 |
| RN05 | Nota decimal entre 0.0 e 10.0 |
| RN06 | Comentário opcional (máx. 2000 caracteres) |
| RN07 | Não pode existir filme duplicado com mesmo título e ano → `409 Conflict` |
| RN08 | Ranking ordenado por nota decrescente; empate desfeito por ID crescente |
| RN09 | Estatísticas consideram apenas filmes efetivamente cadastrados |
| RN10 | Busca/atualização/remoção de ID inexistente → `404 Not Found` |
| RN11 | Remoção impacta ranking e estatísticas imediatamente |
| RN12 | Gêneros inválidos retornam `400 Bad Request` com mensagem descritiva |
| RN13 | Gêneros duplicados são removidos automaticamente (deduplicação) |

---

## 🧪 Estratégia de Testes

### Backend — 41 testes

| Tipo | Ferramenta | Escopo |
|---|---|---|
| Unitário | JUnit 5 + Mockito | CreateMovieService, DeleteMovieService, GetMovieService, GetMovieRankingService, GetMovieStatisticsService |
| Controller | MockMvc + `@WebMvcTest` | MovieController (12 testes), GlobalExceptionHandler |
| Integração | `@SpringBootTest` + H2 | CineRankAiApplicationTests |

### Frontend — 3 arquivos de teste

| Arquivo | Ferramenta | Escopo |
|---|---|---|
| `Alert.test.tsx` | Vitest + Testing Library | Componente de alerta |
| `MovieList.test.tsx` | Vitest + Testing Library | Lista de filmes (empty state, render, delete) |
| `RankingList.test.tsx` | Vitest + Testing Library | Lista de ranking |

Padrão: **Arrange → Act → Assert** em todos os testes.

---

## ⚙️ Pipeline CI/CD

O projeto utiliza **GitHub Actions** para validação automática.

| Gatilho | Branches |
|---|---|
| `pull_request` | `main`, `develop` |

### Jobs

| Job | Steps |
|---|---|
| **Backend** | Checkout → Java 21 → Cache Maven → `mvn clean compile` → `mvn checkstyle:check` → `mvn test` → `mvn clean package -DskipTests` → Upload Surefire |
| **Frontend** | Checkout → Verifica `frontend/package.json` → Node.js 20 → `npm ci` → `npm run lint` → `npm run test` → `npm run build` |

> 📄 Documentação completa: [`docs/pipeline-ci-cd.md`](docs/pipeline-ci-cd.md)

---

## 🔮 Melhorias Futuras

| # | Melhoria | Justificativa |
|---|----------|---------------|
| 1 | Migração para PostgreSQL | Persistência real entre reinicializações |
| 2 | Autenticação JWT | Suporte a múltiplos usuários com perfis individuais |
| 3 | Containerização com Docker | Facilitar deploy e reprodutibilidade |
| 4 | Deploy em cloud (Railway/Render) | Disponibilizar a aplicação publicamente |
| 5 | Filtros e busca por gênero | `GET /movies?genre=ACTION` |
| 6 | Paginação | Suporte a grandes volumes de filmes |
| 7 | Migrar enum Genre para entidade | Flexibilidade para adicionar gêneros sem redeploy |
| 8 | Integração com TMDB | Buscar dados de filmes automaticamente |
| 9 | Testes de integração end-to-end | `@SpringBootTest` com fluxo completo |
| 10 | Modo escuro no frontend | Suporte a tema escuro |

---

## ⚠️ Caso Documentado de Saída Incorreta da IA

### Caso: Arquivo `movieService.ts` sobrescrito pela IA (Ciclo 02 — Few-Shot)

**Contexto:** Durante o Ciclo 02 de refatoração de gêneros, a IA foi solicitada a adicionar a função `getGenres()` ao arquivo `frontend/src/services/movieService.ts`.

**O que a IA fez de errado:** Em vez de adicionar a nova função ao arquivo existente, a IA **sobrescreveu o arquivo inteiro**, mantendo apenas a função `getGenres()` e apagando todo o objeto `movieService` que continha os métodos `findAll`, `create`, `remove`, `getRanking` e `getStatistics`.

**Código gerado (incorreto):**

```typescript
// A IA gerou APENAS isso, apagando todo o resto:
import api from './api';
import type { GenreOption } from '../types/movie';

export const getGenres = async (): Promise<GenreOption[]> => {
  const response = await api.get<GenreOption[]>('/movies/genres');
  return response.data;
};
```

**Erro no navegador:**

```
Uncaught SyntaxError: The requested module '/src/services/movieService.ts'
does not provide an export named 'movieService' (at MoviesPage.tsx:4:10)
```

**Impacto:** Frontend completamente quebrado — todas as páginas (Movies, Ranking, Statistics, MovieForm) dependiam do export `movieService`.

**Causa raiz:** A IA não leu o conteúdo existente do arquivo antes de reescrevê-lo, focando apenas na nova funcionalidade solicitada.

**Correção aplicada:** Reescrita manual restaurando o objeto `movieService` completo e adicionando `getGenres` como export adicional:

```typescript
export const movieService = {
  async findAll(): Promise<Movie[]> { /* ... */ },
  async create(data: CreateMovieRequest): Promise<Movie> { /* ... */ },
  async remove(id: number): Promise<void> { /* ... */ },
  async getRanking(): Promise<MovieRankingItem[]> { /* ... */ },
  async getStatistics(): Promise<MovieStatistics> { /* ... */ },
};

export const getGenres = async (): Promise<GenreOption[]> => {
  const response = await api.get<GenreOption[]>('/movies/genres');
  return response.data;
};
```

**Análise crítica:** Este caso demonstra que a IA pode sobrescrever código funcional ao focar exclusivamente na tarefa solicitada. A revisão humana é essencial para garantir que alterações não introduzam regressões. Prompts mais específicos (ex: "adicione ao arquivo existente sem alterar o código atual") podem mitigar esse comportamento.

> 📄 Documentação completa: [`docs/requisito3ciclos/ciclo-02-few-shot-generos.md`](docs/requisito3ciclos/ciclo-02-few-shot-generos.md)

---

## 📂 Rastreabilidade de Prompts

Os prompts utilizados durante o desenvolvimento são registrados automaticamente em:

```
docs/prompts/<timestamp>_<usuario>.md
```

Cada arquivo contém resumo, responsável, data/hora e conteúdo integral do prompt original. O registro é feito via hook do Kiro (`log-prompts-to-file`) que intercepta cada prompt enviado ao agente.

---

## 📖 Documentação Técnica

| Documento | Descrição |
|---|---|
| [`docs/prd.md`](docs/prd.md) | Product Requirements Document completo |
| [`docs/c4-model.md`](docs/c4-model.md) | Diagrama C4 da arquitetura |
| [`docs/database-diagram.md`](docs/database-diagram.md) | Diagrama de banco de dados |
| [`docs/pipeline-ci-cd.md`](docs/pipeline-ci-cd.md) | Documentação do pipeline CI/CD |
| [`docs/requisito3ciclos/`](docs/requisito3ciclos/) | 3 ciclos de engenharia de prompts + análise final |
| [`docs/refatoracoes/`](docs/refatoracoes/) | Refatorações documentadas (Checkstyle, gêneros) |
| [`docs/prompts/`](docs/prompts/) | Registro integral de todos os prompts utilizados |

---

## 🔄 GitFlow

| Tipo | Padrão | Exemplo |
|---|---|---|
| Nova funcionalidade | `feature/task<N>` | `feature/task42` |
| Correção de bug | `bugfix/task<N>` | `bugfix/task15` |

**Commits** seguem Conventional Commits: `feat:`, `fix:`, `refactor:`, `docs:`, `test:`, `chore:`

> ⚠️ Nunca commitar diretamente na branch `main`.

---

## 📋 Gerenciamento do Projeto

🔗 [Acessar Kanban — CineRank AI](https://github.com/orgs/IA-para-DEVs-SCTEC-T2/projects/19)

Colunas: Backlog → A Fazer → Em Andamento → Bloqueado → Em Revisão → Concluído

---

## 🎥 Vídeo de Demonstração

[![Vídeo de Demonstração](https://img.shields.io/badge/YouTube-Demonstração-red?logo=youtube)](https://youtu.be/qxjNCJ5HZAc)

🔗 **Assistir:** [https://youtu.be/qxjNCJ5HZAc](https://youtu.be/qxjNCJ5HZAc)

---

## 👨‍💻 Autor

**Welton Sabino**

Projeto desenvolvido para fins acadêmicos na disciplina **IA para Desenvolvedores** — SCTEC 2026.

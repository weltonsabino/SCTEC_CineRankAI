---
inclusion: always
---

# C4 Model — CineRank AI

> **Versão:** 1.0.0
> **Data:** 2026-05-26
> **Status:** Documento oficial de arquitetura
> **Repositório:** [IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI](https://github.com/IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI)

---

## Objetivo

O **C4 Model** (Context, Containers, Components, Code) é uma abordagem hierárquica para documentação de arquitetura de software criada por Simon Brown. Organiza a visão arquitetural em quatro níveis de abstração progressiva, permitindo que diferentes stakeholders — desde gestores até desenvolvedores — compreendam o sistema no nível de detalhe adequado ao seu papel.

Este documento serve como **referência arquitetural oficial** do CineRank AI. Seu propósito é:

- Comunicar a estrutura do sistema de forma clara e inequívoca
- Orientar decisões de implementação e evolução da arquitetura
- Evidenciar a separação de responsabilidades entre frontend, backend e infraestrutura
- Servir como artefato de documentação técnica para o projeto avaliativo

A arquitetura do CineRank AI é composta por três elementos principais: uma **interface web** em React + TypeScript, uma **API REST** em Java 21 + Spring Boot seguindo Clean Architecture, e um **banco de dados H2** em memória para persistência durante o desenvolvimento.

---

## Context Diagram (Nível 1)

O diagrama de contexto representa a visão mais ampla do sistema — quem usa, quais sistemas externos existem e como o CineRank AI se posiciona no ecossistema.

### Elementos

| Elemento | Tipo | Descrição |
|----------|------|-----------|
| **Usuário** | Pessoa | Cinéfilo que acessa a interface web para cadastrar filmes, consultar ranking e visualizar estatísticas |
| **CineRank AI Frontend** | Sistema externo | SPA em React + TypeScript servida pelo Vite Dev Server na porta 5173 |
| **CineRank AI Backend** | Sistema central | API REST em Java 21 + Spring Boot exposta na porta 8080 |
| **H2 Database** | Sistema de dados | Banco relacional em memória gerenciado pelo próprio processo da JVM |
| **GitHub Actions** | Sistema de CI/CD | Pipeline automatizado que executa build e testes a cada push |

```mermaid
graph TD
    User(["👤 Usuário\nCinéfilo / Desenvolvedor"])
    Frontend["🖥️ CineRank AI Frontend\nReact + TypeScript\nlocalhost:5173"]
    Backend["⚙️ CineRank AI Backend\nJava 21 + Spring Boot\nlocalhost:8080"]
    H2[("🗄️ H2 Database\nBanco em memória\nJDBC H2")]
    GHA["🔄 GitHub Actions\nCI/CD Pipeline\nGitHub"]

    User -->|"Acessa via navegador"| Frontend
    Frontend -->|"REST / JSON\nHTTP"| Backend
    Backend -->|"JPA / Hibernate\nJDBC"| H2
    GHA -->|"mvn clean verify\na cada push"| Backend

    style User fill:#08427B,color:#fff
    style Frontend fill:#1168BD,color:#fff
    style Backend fill:#1168BD,color:#fff
    style H2 fill:#438DD5,color:#fff
    style GHA fill:#666,color:#fff
```

---

## Container Diagram (Nível 2)

O diagrama de containers detalha os processos executáveis, armazenamentos de dados e interfaces que compõem o sistema. Cada container é uma unidade implantável e executável de forma independente.

### Containers

| Container | Tecnologia | Porta | Responsabilidade |
|-----------|------------|-------|-----------------|
| **React Frontend** | React 18, TypeScript 5, Vite 5, Axios | 5173 | Interface visual, roteamento SPA, consumo da API REST, validação de formulários |
| **Spring Boot API** | Java 21, Spring Boot 3.x, Spring Web, Spring Data JPA | 8080 | Lógica de negócio, endpoints REST, validação, ranking, estatísticas |
| **H2 Database** | H2 in-memory, Hibernate ORM | — | Persistência relacional em memória durante execução da JVM |
| **Swagger UI** | Springdoc OpenAPI 2.x | 8080 | Documentação interativa e exploração dos endpoints REST |
| **GitHub Actions** | GitHub Actions, Maven 3.9, Java 21 | — | Build automatizado, execução de testes, validação de qualidade |

```mermaid
graph TD
    User(["👤 Usuário"])

    subgraph "CineRank AI — Sistema"
        Frontend["🖥️ React Frontend\nReact 18 + TypeScript 5\nVite 5 · Axios\nlocalhost:5173"]
        Backend["⚙️ Spring Boot API\nJava 21 · Spring Boot 3.x\nSpring Web · Spring Data JPA\nlocalhost:8080"]
        Swagger["📄 Swagger UI\nSpringdoc OpenAPI\nlocalhost:8080/swagger-ui.html"]
        H2[("🗄️ H2 Database\nIn-Memory\nHibernate ORM")]
    end

    GHA["🔄 GitHub Actions\nCI/CD Pipeline"]

    User -->|"HTTP · Navegador"| Frontend
    User -->|"HTTP · Navegador"| Swagger
    Frontend -->|"REST / JSON\nHTTP · Axios"| Backend
    Swagger -->|"REST / JSON\nHTTP"| Backend
    Backend -->|"JPA / JDBC\nHibernate"| H2
    GHA -->|"mvn clean verify"| Backend

    style Frontend fill:#1168BD,color:#fff
    style Backend fill:#1168BD,color:#fff
    style Swagger fill:#438DD5,color:#fff
    style H2 fill:#438DD5,color:#fff
    style GHA fill:#666,color:#fff
    style User fill:#08427B,color:#fff
```

---

## Component Diagram (Nível 3)

O diagrama de componentes detalha os elementos internos de cada container. Representa as principais classes, interfaces e módulos que compõem cada camada da aplicação.

### Componentes Internos — Backend (Spring Boot API)

A API segue **Clean Architecture** com quatro camadas bem definidas. As dependências sempre apontam de fora para dentro — nunca o domínio conhece a infraestrutura.

| Componente | Pacote | Responsabilidade |
|------------|--------|-----------------|
| **MovieController** | `api.controller` | Recebe requisições HTTP, aciona `@Valid`, delega ao use case, retorna `ResponseEntity` |
| **DTOs (Request/Response)** | `api.dto` | Contratos de entrada e saída da API; validações Bean Validation nos requests |
| **MovieMapper** | `api.mapper` | Converte DTO → Domínio e Domínio → DTO |
| **GlobalExceptionHandler** | `api.exception.handler` | Captura exceções e retorna respostas JSON padronizadas via `@ControllerAdvice` |
| **Use Cases (interfaces)** | `application.usecase` | Contratos das operações de negócio: `CreateMovieUseCase`, `GetMovieRankingUseCase`, etc. |
| **Services (implementações)** | `application.service` | Implementam os use cases; contêm a lógica de negócio e orquestração |
| **Movie (domínio)** | `domain.model` | Entidade de domínio pura — sem anotações JPA ou Spring |
| **MovieRepository (interface)** | `domain.repository` | Contrato de persistência definido no domínio |
| **MovieEntity** | `infrastructure.persistence.entity` | Entidade JPA mapeada para o banco H2 |
| **MovieJpaRepository** | `infrastructure.persistence.repository` | Implementação JPA do `MovieRepository` via Spring Data |
| **MoviePersistenceMapper** | `infrastructure.persistence.mapper` | Converte Domínio ↔ Entidade JPA |
| **CorsConfiguration** | `infrastructure.configuration` | Configura CORS para `http://localhost:5173` |
| **OpenApiConfiguration** | `infrastructure.documentation` | Configura metadados do Swagger UI |

```mermaid
graph TD
    subgraph "api — Adapter de Entrada"
        Controller["MovieController\n@RestController"]
        DTOs["DTOs\nCreateMovieRequest\nMovieResponse\nMovieRankingResponse\nMovieStatisticsResponse"]
        Mapper["MovieMapper"]
        ExHandler["GlobalExceptionHandler\n@ControllerAdvice"]
    end

    subgraph "application — Use Cases"
        UCInterface["Use Case Interfaces\nCreateMovieUseCase\nGetAllMoviesUseCase\nGetMovieRankingUseCase\nGetMovieStatisticsUseCase\nDeleteMovieUseCase"]
        UCService["Use Case Services\nCreateMovieService\nGetAllMoviesService\nGetMovieRankingService\nGetMovieStatisticsService\nDeleteMovieService"]
    end

    subgraph "domain — Núcleo"
        DomainModel["Movie\nModelo de Domínio"]
        RepoInterface["MovieRepository\nInterface de Contrato"]
        DomainEx["Exceções de Domínio\nMovieNotFoundException\nDuplicateMovieException\nBusinessValidationException"]
    end

    subgraph "infrastructure — Adapter de Saída"
        Entity["MovieEntity\n@Entity JPA"]
        JpaRepo["MovieJpaRepository\nSpring Data JPA"]
        PersistMapper["MoviePersistenceMapper"]
        Config["CorsConfiguration\nOpenApiConfiguration"]
    end

    Controller --> DTOs
    Controller --> Mapper
    Controller --> UCInterface
    UCInterface --> UCService
    UCService --> DomainModel
    UCService --> RepoInterface
    UCService --> DomainEx
    RepoInterface --> JpaRepo
    JpaRepo --> Entity
    JpaRepo --> PersistMapper
    ExHandler --> DomainEx

    style Controller fill:#1168BD,color:#fff
    style UCService fill:#2E7D32,color:#fff
    style DomainModel fill:#6A1B9A,color:#fff
    style JpaRepo fill:#E65100,color:#fff
```

### Componentes Internos — Frontend (React SPA)

| Componente | Localização | Responsabilidade |
|------------|-------------|-----------------|
| **App.tsx** | `src/` | Raiz da aplicação; configura roteamento com React Router |
| **Pages** | `src/pages/` | Telas completas: Home, Movies, Ranking, Statistics, MovieForm |
| **Components** | `src/components/` | Elementos reutilizáveis: MovieForm, MovieList, Ranking, Statistics |
| **api.ts** | `src/services/` | Instância Axios configurada com `baseURL` da variável de ambiente |
| **Types** | `src/types/` | Interfaces TypeScript: `Movie`, `MovieRanking`, `MovieStatistics` |

```mermaid
graph TD
    subgraph "React SPA — Frontend"
        App["App.tsx\nRoteamento React Router"]

        subgraph "pages/"
            Home["Home/\nRota: /"]
            Movies["Movies/\nRota: /movies"]
            NewMovie["MovieForm/\nRota: /movies/new"]
            Ranking["Ranking/\nRota: /ranking"]
            Statistics["Statistics/\nRota: /statistics"]
        end

        subgraph "components/"
            MovieList["MovieList/\nLista de filmes"]
            MovieFormComp["MovieForm/\nFormulário de cadastro"]
            RankingComp["Ranking/\nLista ranqueada"]
            StatsComp["Statistics/\nPainel de métricas"]
        end

        subgraph "services/"
            ApiService["api.ts\nAxios Instance\nbaseURL: VITE_API_BASE_URL"]
        end

        subgraph "types/"
            Types["movie.ts\nMovie\nMovieRanking\nMovieStatistics"]
        end
    end

    Backend["⚙️ Spring Boot API\nlocalhost:8080"]

    App --> Home
    App --> Movies
    App --> NewMovie
    App --> Ranking
    App --> Statistics

    Movies --> MovieList
    NewMovie --> MovieFormComp
    Ranking --> RankingComp
    Statistics --> StatsComp

    MovieList --> ApiService
    MovieFormComp --> ApiService
    RankingComp --> ApiService
    StatsComp --> ApiService

    ApiService -->|"REST / JSON"| Backend

    style App fill:#1168BD,color:#fff
    style ApiService fill:#E65100,color:#fff
    style Backend fill:#2E7D32,color:#fff
```

---

## Fluxo de Requisição

O diagrama abaixo representa o ciclo completo de uma requisição desde a interação do usuário no frontend até a resposta final exibida na interface.

```mermaid
sequenceDiagram
    actor User as 👤 Usuário
    participant FE as 🖥️ React Frontend
    participant AX as Axios (api.ts)
    participant CT as MovieController
    participant UC as Use Case (Service)
    participant RP as MovieRepository
    participant DB as 🗄️ H2 Database

    User->>FE: Interage com a interface
    FE->>FE: Valida formulário (frontend)
    FE->>AX: Chama função do serviço
    AX->>CT: HTTP Request (REST/JSON)
    CT->>CT: @Valid — Bean Validation
    CT->>UC: execute(request)
    UC->>UC: Aplica regras de negócio
    UC->>RP: findById / save / delete
    RP->>DB: SQL via Hibernate/JPA
    DB-->>RP: ResultSet
    RP-->>UC: Entidade de domínio
    UC-->>CT: Response DTO
    CT-->>AX: ResponseEntity (JSON + HTTP Status)
    AX-->>FE: Dados ou erro tratado
    FE-->>User: Renderiza resultado / mensagem
```

### Etapas Detalhadas

1. **Frontend envia requisição** — o usuário interage com a interface (formulário, botão, navegação). O React valida os campos obrigatórios antes de acionar o serviço. A instância Axios envia a requisição HTTP com `Content-Type: application/json`.

2. **Controller recebe** — o `MovieController` recebe a requisição, aciona `@Valid` para Bean Validation nos DTOs de request. Se a validação falhar, o `GlobalExceptionHandler` intercepta e retorna `400 Bad Request` com mensagem descritiva.

3. **Use Case processa** — o service implementa o use case correspondente, aplica as regras de negócio (verificação de duplicatas, validações de domínio) e orquestra as operações necessárias. Exceções de negócio são lançadas aqui.

4. **Repository acessa o banco** — o `MovieJpaRepository` (implementação Spring Data JPA) executa as operações de persistência via Hibernate. O `MoviePersistenceMapper` converte entre entidades de domínio e entidades JPA.

5. **Response retorna ao frontend** — o controller monta o `ResponseEntity` com o DTO de response e o status HTTP correto. O Axios recebe a resposta, e o React atualiza o estado da interface, exibindo os dados ou mensagens de feedback ao usuário.

---

## Integração Frontend/Backend

### Protocolo de Comunicação

Toda comunicação entre frontend e backend utiliza **HTTP/REST** com **JSON** como formato exclusivo de dados. O contrato é definido pelos DTOs do backend e pelas interfaces TypeScript do frontend.

| Aspecto | Detalhe |
|---------|---------|
| **Protocolo** | HTTP/1.1 |
| **Formato** | `application/json` em todas as requisições e respostas |
| **Cliente HTTP** | Axios 1.x — instância configurada em `src/services/api.ts` |
| **Base URL** | Lida de `import.meta.env.VITE_API_BASE_URL` (nunca hardcoded) |
| **Variável de ambiente** | `VITE_API_BASE_URL=http://localhost:8080` em `frontend/.env` |
| **CORS** | Backend permite `http://localhost:5173` via `WebMvcConfigurer` |

### Endpoints Consumidos

| Tela | Método | Endpoint | Status Esperado |
|------|--------|----------|----------------|
| Lista de Filmes | `GET` | `/movies` | `200 OK` |
| Cadastro | `POST` | `/movies` | `201 Created` |
| Remoção | `DELETE` | `/movies/{id}` | `204 No Content` |
| Ranking | `GET` | `/movies/ranking` | `200 OK` |
| Estatísticas | `GET` | `/movies/statistics` | `200 OK` |

### Tratamento de Erros

O frontend captura erros HTTP via interceptors do Axios e exibe mensagens amigáveis ao usuário. O backend retorna sempre um JSON padronizado com `timestamp`, `status`, `error`, `message` e `path`.

---

## Arquitetura Backend

### Clean Architecture

O backend segue rigorosamente os princípios da **Clean Architecture** de Robert C. Martin. As dependências sempre apontam de fora para dentro — a camada de domínio não conhece nenhum framework, banco de dados ou protocolo HTTP.

```
┌─────────────────────────────────────────────────────┐
│  infrastructure  (JPA, Spring Config, H2, Swagger)  │
│  ┌───────────────────────────────────────────────┐  │
│  │  api  (Controllers, DTOs, Mappers, Handlers)  │  │
│  │  ┌─────────────────────────────────────────┐  │  │
│  │  │  application  (Use Cases, Services)     │  │  │
│  │  │  ┌───────────────────────────────────┐  │  │  │
│  │  │  │  domain  (Model, Repository,      │  │  │  │
│  │  │  │          Exceptions, Validation)  │  │  │  │
│  │  │  └───────────────────────────────────┘  │  │  │
│  │  └─────────────────────────────────────────┘  │  │
│  └───────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────┘
```

### Hexagonal Architecture (Ports & Adapters)

Complementar à Clean Architecture, o padrão **Hexagonal** define ports (interfaces) e adapters (implementações), garantindo que o núcleo da aplicação seja completamente independente de detalhes externos.

| Elemento | Tipo | Exemplo |
|----------|------|---------|
| **Port de entrada** | Interface de use case | `CreateMovieUseCase` |
| **Adapter de entrada** | Controller REST | `MovieController` |
| **Port de saída** | Interface de repositório | `MovieRepository` |
| **Adapter de saída** | Implementação JPA | `MovieJpaRepository` |

### Separação de Responsabilidades

| Camada | Conhece | Não conhece |
|--------|---------|-------------|
| `domain` | Regras de negócio puras | Spring, JPA, HTTP |
| `application` | Domínio, interfaces de repositório | JPA, HTTP, banco de dados |
| `api` | Use cases, DTOs, HTTP | JPA, banco de dados |
| `infrastructure` | Tudo (implementa os contratos) | — |

---

## Arquitetura Frontend

### Componentização React

O frontend é uma **Single Page Application (SPA)** construída com React 18 e TypeScript 5. Segue o modelo de componentes funcionais com hooks, sem class components.

### Separação de Responsabilidades

| Camada | Responsabilidade |
|--------|-----------------|
| **Pages** | Orquestram a tela completa; compõem componentes; gerenciam estado local via hooks |
| **Components** | Elementos visuais reutilizáveis; recebem dados via props; sem lógica de negócio |
| **Services (api.ts)** | Única responsabilidade: comunicação HTTP com o backend via Axios |
| **Types** | Contratos TypeScript que espelham os DTOs do backend |

### Hooks e Estado

- Estado local gerenciado com `useState` e `useEffect`
- Hooks customizados encapsulam lógica de busca de dados quando necessário
- Sem gerenciador de estado global (Redux, Zustand) — escopo não exige

### Organização

```
frontend/src/
├── components/    ← Elementos visuais reutilizáveis
├── pages/         ← Telas completas (uma por rota)
├── services/      ← Integração com a API (Axios)
├── types/         ← Interfaces TypeScript
├── App.tsx        ← Roteamento principal
└── main.tsx       ← Entry point da aplicação
```

---

## Benefícios Arquiteturais

### Manutenção

A separação em camadas bem definidas permite que alterações em uma camada não impactem as demais. Trocar o banco de dados de H2 para PostgreSQL, por exemplo, requer apenas a alteração da camada de infraestrutura — sem tocar em use cases ou domínio.

### Escalabilidade

A arquitetura hexagonal facilita a adição de novos adapters (ex: mensageria, cache, APIs externas) sem modificar o núcleo da aplicação. Novos endpoints podem ser adicionados criando novos controllers e use cases sem alterar os existentes.

### Testabilidade

- **Use cases** são testáveis com JUnit 5 + Mockito sem necessidade de Spring Context
- **Controllers** são testáveis com MockMvc + `@WebMvcTest` sem banco de dados
- **Repositórios** são testáveis com `@DataJpaTest` + H2 em memória
- O domínio é testável com JUnit puro — zero dependências externas

### Desacoplamento

| Princípio | Aplicação |
|-----------|-----------|
| **Dependency Inversion** | Use cases dependem de interfaces, não de implementações concretas |
| **Single Responsibility** | Cada classe tem um único motivo para mudar |
| **Open/Closed** | Novos comportamentos adicionados por extensão, não modificação |
| **Interface Segregation** | Interfaces pequenas e coesas por responsabilidade |

### Legibilidade

Nomes descritivos que expressam intenção (`CreateMovieUseCase`, `GetMovieRankingService`, `MovieNotFoundException`), estrutura de pacotes previsível e convenções consistentes tornam o código autoexplicativo para qualquer desenvolvedor familiarizado com os padrões adotados.

---

## Relação com o Projeto Avaliativo

O CineRank AI foi desenvolvido com **Inteligência Artificial como parceira em todas as etapas** do ciclo de desenvolvimento. A arquitetura documentada neste C4 Model é resultado direto desse processo.

### Uso de IA na Arquitetura

| Etapa | Contribuição da IA |
|-------|-------------------|
| **Planejamento** | Definição da estrutura de pacotes, separação de camadas e contratos de API |
| **Decisões arquiteturais** | Escolha e aplicação de Clean Architecture + Hexagonal com exemplos contextualizados |
| **Geração de código** | Controllers, use cases, DTOs, mappers e exception handlers gerados com IA |
| **Documentação** | PRD, README, steerings e este C4 Model produzidos com apoio de IA |
| **Testes** | Estratégia de testes e geração de casos de teste com IA |
| **CI/CD** | Pipeline GitHub Actions criado com apoio de IA |
| **Revisão crítica** | Análise e correção de respostas inadequadas geradas pela IA |

### Rastreabilidade

Todos os prompts utilizados durante o desenvolvimento são registrados automaticamente em `docs/prompts/` com metadados de autoria, data/hora e conteúdo integral. Isso garante **rastreabilidade completa** das decisões arquiteturais e de implementação apoiadas por IA — evidência central do projeto avaliativo.

### Evidências Técnicas

Este documento, em conjunto com o PRD (`docs/prd.md`), os steerings (`.kiro/steering/`) e os prompts registrados (`docs/prompts/`), forma o conjunto de artefatos que demonstra o uso estruturado e crítico de IA generativa no desenvolvimento de software profissional.

---

*Documento gerado com apoio de IA — CineRank AI · Projeto Avaliativo · IA para Desenvolvedores*

# Contribuindo com o CineRank AI

Guia de contribuição para o projeto CineRank AI. Este documento descreve o fluxo de trabalho, padrões e ferramentas utilizados no desenvolvimento.

---

## Stack do Projeto

### Backend

| Tecnologia | Versão | Finalidade |
|---|---|---|
| Java | 21 | Linguagem principal |
| Spring Boot | 3.4.5 | Framework de aplicação |
| Spring Data JPA | — | Persistência |
| Spring Validation | — | Bean Validation |
| H2 Database | — | Banco em memória (dev/testes) |
| Lombok | — | Redução de boilerplate |
| Springdoc OpenAPI | 2.8.8 | Swagger UI |
| Checkstyle | 10.21.4 | Análise estática de estilo |
| Maven | 3.9+ | Build e dependências |

### Frontend

| Tecnologia | Versão | Finalidade |
|---|---|---|
| React | 18.3.1 | Biblioteca de componentes |
| TypeScript | 5.6.3 | Tipagem estática |
| Vite | 5.4.11 | Build tool e dev server |
| Axios | 1.7.9 | Cliente HTTP |
| React Router DOM | 6.28.0 | Roteamento SPA |
| ESLint | 9.15.0 | Linting |
| Vitest | 2.1.8 | Framework de testes |
| Testing Library | 16.1.0 | Testes de componentes |

---

## Pré-requisitos

- Java 21 (JDK)
- Maven 3.9+
- Node.js 18+ e npm
- Git
- GitHub CLI (`gh`) — para automações de PR e issues

---

## Configuração do Ambiente

### Backend

```bash
# Na raiz do projeto
mvn clean compile    # Compilar (inclui Checkstyle na fase validate)
mvn test             # Executar testes
mvn spring-boot:run  # Iniciar na porta 8080
```

### Frontend

```bash
cd frontend
cp .env.example .env   # Configurar variável de ambiente
npm install            # Instalar dependências
npm run dev            # Iniciar dev server (http://localhost:5173)
```

O arquivo `frontend/.env` deve conter:

```env
VITE_API_BASE_URL=http://localhost:8080
```

---

## Arquitetura

O projeto segue **Clean Architecture + Hexagonal Architecture**. As dependências sempre apontam para dentro (em direção ao domínio).

```
api → application → domain
infrastructure → application → domain
```

### Estrutura de pacotes (backend)

```
com.cinerankai/
├── api/                    ← Controllers, DTOs, Mappers, ExceptionHandler
├── application/            ← Ports (in/out), Services, Exceptions
├── domain/                 ← Models puros (sem anotações de framework)
└── infrastructure/         ← JPA Entities, Repositories, Config
```

### Regras obrigatórias

- O domínio (`domain/model/`) **não pode** ter anotações JPA, Spring ou qualquer framework
- Controllers são finos — sem lógica de negócio
- Use cases dependem de interfaces (ports), nunca de implementações concretas
- Entidades JPA ficam exclusivamente em `infrastructure/persistence/entity/`
- Mappers dedicados para conversão entre camadas (nunca inline)

---

## Fluxo de Desenvolvimento

### 1. Escolher uma issue no Kanban

O projeto utiliza [GitHub Projects](https://github.com/orgs/IA-para-DEVs-SCTEC-T2/projects/19) com as colunas:

**Backlog → A Fazer → Em Andamento → Bloqueado → Em Revisão → Concluído**

Mova a issue para "Em Andamento" antes de iniciar o trabalho.

### 2. Criar branch

Branches sempre partem de `develop` e seguem o padrão:

| Tipo | Padrão | Exemplo |
|---|---|---|
| Nova funcionalidade | `feature/<slug>_task<N>` | `feature/movie-management_task12` |
| Correção de bug | `bugfix/<slug>_task<N>` | `bugfix/corrigir-validacao_task15` |

O slug é gerado a partir do título da issue (lowercase, hífens, máx. 30 caracteres).

```bash
git checkout develop
git pull origin develop
git checkout -b feature/<slug>_task<N>
```

### 3. Implementar

- Seguir os padrões de código descritos neste documento
- Manter commits atômicos e descritivos

### 4. Commitar

Commits seguem **Conventional Commits** em português:

| Prefixo | Uso |
|---|---|
| `feat:` | Nova funcionalidade |
| `fix:` | Correção de bug |
| `refactor:` | Refatoração sem mudança de comportamento |
| `docs:` | Documentação, steerings, hooks, skills |
| `test:` | Adição ou correção de testes |
| `chore:` | Tarefas auxiliares (config, dependências) |

Exemplos:

```
feat: implementar CRUD completo de filmes via API REST
fix: corrigir testes frontend usando genre singular para genres plural
docs: atualizar README.md para atender criterios avaliativos
refactor: corrigir violacoes checkstyle no backend
```

### 5. Push e Pull Request

- Push para a branch remota
- Abrir PR para `develop` (nunca para `main`)
- Vincular a issue correspondente no corpo do PR (`Closes #N`)
- Aguardar pipeline CI passar antes de solicitar review

**Nunca commitar diretamente na branch `main`.**

---

## Validações Obrigatórias

Antes de abrir um PR, garanta que todas as validações passam localmente:

### Backend

```bash
mvn clean compile          # Compilação + Checkstyle (fase validate)
mvn checkstyle:check       # Lint isolado
mvn test                   # 41 testes devem passar
```

### Frontend

```bash
cd frontend
npm run lint               # ESLint (zero warnings permitidos)
npm run test               # Vitest
npm run build              # Build de produção (tsc + vite)
```

---

## Lint e Estilo de Código

### Backend — Checkstyle

O Checkstyle executa automaticamente na fase `validate` do Maven (antes da compilação). Configuração em `checkstyle.xml` na raiz do projeto.

Regras principais:

- Linha máxima: 120 caracteres
- Sem imports com wildcard (`import java.util.*`)
- Sem imports não utilizados
- Classes: PascalCase
- Métodos e variáveis: camelCase
- Constantes: UPPER_SNAKE_CASE
- Chaves obrigatórias em if/else/for/while
- Máximo 8 parâmetros por método
- Sem espaços em branco no final das linhas

### Frontend — ESLint

Configurado com `typescript-eslint` e plugins para React. Executa com:

```bash
npm run lint    # eslint . --max-warnings 0
```

Zero warnings são permitidos — qualquer warning falha o lint.

---

## Testes

### Backend

| Tipo | Ferramenta | Localização |
|---|---|---|
| Unitário (services) | JUnit 5 + Mockito + AssertJ | `src/test/java/.../application/service/` |
| Controller | MockMvc + `@WebMvcTest` | `src/test/java/.../api/controller/` |
| Integração | `@SpringBootTest` + H2 | `src/test/java/.../` |

Padrão obrigatório: **Arrange → Act → Assert**

Nomes de testes em português descritivo:

```java
@Test
@DisplayName("deve cadastrar filme com sucesso quando não há duplicata")
void deveCadastrarFilmeComSucesso() { ... }
```

### Frontend

| Ferramenta | Localização |
|---|---|
| Vitest + Testing Library | `frontend/src/test/components/` |

Comando: `npm run test` (executa `vitest run` — modo não-watch).

---

## Pipeline CI/CD

O projeto utiliza **GitHub Actions** (`.github/workflows/ci.yml`).

**Gatilho:** `pull_request` para `main` e `develop`.

### Jobs executados

| Job | Steps principais |
|---|---|
| Backend | Compile → Checkstyle → Test → Package → Upload Surefire |
| Frontend | npm ci → Lint → Test → Build |

O pipeline deve passar antes de qualquer merge.

---

## Uso de IA (Kiro)

O projeto utiliza **Kiro** (IDE com IA integrada — Claude) como ferramenta de apoio em todas as etapas.

### Rastreabilidade de prompts

Todos os prompts relevantes são registrados automaticamente em:

```
docs/prompts/<timestamp>_<usuario>.md
```

O registro é feito via hook do Kiro (`log-prompts-to-file`) que intercepta prompts com mais de 250 caracteres relacionados a implementação.

### Specs

Cada domínio funcional possui specs em `.kiro/specs/<dominio>/`:

- `requirements.md` — Requisitos e critérios de aceite
- `design.md` — Decisões de design e arquitetura
- `tasks.md` — Plano de implementação com dependências

Domínios existentes: `project-setup`, `movie-management`, `movie-ranking`, `movie-statistics`, `error-handling`, `frontend-web`.

### Steerings

Diretrizes permanentes em `.kiro/steering/`:

- `tech.md` — Padrões REST, controllers, DTOs, persistência, testes
- `solid-and-clean-architecture.md` — Princípios SOLID e Clean Architecture
- `product.md` — Visão do produto, regras de negócio, glossário
- `frontend.md` — Stack e padrões do frontend
- `chat-communication.md` — Estilo de comunicação com o agente

---

## Convenções de Nomenclatura

### Classes

| Tipo | Padrão | Exemplo |
|---|---|---|
| Controller | `{Recurso}Controller` | `MovieController` |
| Use Case (interface) | `{Acao}{Recurso}UseCase` | `CreateMovieUseCase` |
| Service (implementação) | `{Acao}{Recurso}Service` | `CreateMovieService` |
| Port de saída | `{Acao}{Recurso}Port` | `SaveMoviePort` |
| Entidade JPA | `{Recurso}Entity` | `MovieEntity` |
| Modelo de domínio | `{Recurso}` | `Movie` |
| DTO request | `{Acao}{Recurso}Request` | `CreateMovieRequest` |
| DTO response | `{Recurso}Response` | `MovieResponse` |
| Mapper | `{Recurso}Mapper` | `MovieMapper` |
| Exception | `{Descricao}Exception` | `MovieNotFoundException` |

### Métodos de teste

Nomes descritivos em português com `@DisplayName`:

```java
@DisplayName("deve lançar exceção quando filme não encontrado")
void deveLancarExcecaoQuandoFilmeNaoEncontrado() { ... }
```

---

## Issues e Kanban

### Tipos de issue

| Tipo | Prefixo | Uso |
|---|---|---|
| Epic | `[EPIC]` | Objetivo macro |
| Story | `[STORY]` | Entrega funcional |
| Tech | `[TECH]` | Tarefa técnica (infra, config, refactoring) |
| Docs | `[DOCS]` | Documentação |

### Gerenciamento

- Issues criadas via GitHub CLI (`gh issue create --repo IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI`)
- PRs vinculados a issues com `Closes #N`
- Cards movidos no Kanban conforme progresso

---

## URLs de Desenvolvimento

| Recurso | URL |
|---|---|
| Frontend (dev) | `http://localhost:5173` |
| Backend (API) | `http://localhost:8080` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |
| H2 Console | `http://localhost:8080/h2-console` |

---

## Checklist antes de abrir PR

- [ ] Código compila sem erros (`mvn clean compile`)
- [ ] Checkstyle passa (`mvn checkstyle:check`)
- [ ] Testes backend passam (`mvn test`)
- [ ] ESLint passa (`npm run lint` no frontend)
- [ ] Testes frontend passam (`npm run test` no frontend)
- [ ] Build frontend gera sem erros (`npm run build`)
- [ ] Branch segue o padrão `feature/<slug>_task<N>` ou `bugfix/<slug>_task<N>`
- [ ] Commit segue Conventional Commits em português
- [ ] PR aponta para `develop` (nunca para `main`)
- [ ] Issue vinculada no corpo do PR (`Closes #N`)

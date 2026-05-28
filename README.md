# 🎬 CineRank AI

Sistema de avaliação e ranking de filmes desenvolvido com Java 21 e Spring Boot no backend e React + TypeScript no frontend, utilizando Inteligência Artificial como apoio em todas as etapas do ciclo de desenvolvimento de software.

[![Java](https://img.shields.io/badge/Java-21-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18.x-61DAFB)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.x-blue)](https://www.typescriptlang.org/)
[![Maven](https://img.shields.io/badge/Maven-3.9+-blue)](https://maven.apache.org/)

> 🔗 **Repositório:** [github.com/IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI](https://github.com/IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI)
> 📋 **Kanban:** [GitHub Projects — CineRank AI](https://github.com/orgs/IA-para-DEVs-SCTEC-T2/projects/19)

---

## 📚 Sobre o Projeto

O **CineRank AI** é uma aplicação fullstack composta por uma API REST (backend) e uma interface web (frontend) que permite aos usuários cadastrar filmes assistidos, atribuir notas, registrar comentários e visualizar rankings e estatísticas gerados automaticamente.

A aplicação gera automaticamente:
- ranking dos filmes mais bem avaliados;
- média geral das avaliações;
- estatísticas por gênero;
- destaque dos melhores e piores filmes avaliados.

O principal objetivo do projeto é demonstrar o uso estruturado de Inteligência Artificial no desenvolvimento de software, incluindo:
- planejamento arquitetural;
- geração e refinamento de código;
- refatoração;
- testes automatizados;
- documentação técnica;
- pipeline CI/CD;
- análise crítica de respostas geradas por IA.

---

## 🛠️ Tecnologias Utilizadas

### Backend
- Java 21
- Spring Boot 3.x
- Spring Web
- Spring Validation
- Spring Data JPA
- Hibernate
- H2 Database (desenvolvimento e testes)

### Frontend
- React 18.x
- TypeScript 5.x
- Vite
- Axios
- CSS Modules

### Documentação
- Swagger / OpenAPI
- Springdoc OpenAPI

### Testes
- JUnit 5
- Mockito
- MockMvc

### DevOps
- Maven
- GitHub Actions

---

## 🧠 Uso de Inteligência Artificial

A IA é utilizada nas seguintes etapas do projeto:

| Etapa | Uso da IA |
|---|---|
| Planejamento | Definição da arquitetura, requisitos e organização do projeto |
| Desenvolvimento | Geração de código backend e frontend |
| Refatoração | Aplicação de Clean Code e SOLID |
| Testes | Geração de testes automatizados |
| Documentação | README, Swagger, steerings e documentação técnica |
| CI/CD | Criação do pipeline GitHub Actions |
| Revisão Crítica | Correção e refinamento de respostas inadequadas da IA |

Todos os prompts utilizados são rastreados em `docs/prompts/` com metadados de autoria, data e conteúdo integral.

---

## 🏗️ Arquitetura

### Backend — Clean Architecture + Hexagonal

```
api → application → domain
infrastructure → application → domain
```

#### Estrutura de Pacotes (Backend)

```
src/main/java/com/cinerankai/
├── api/
│   ├── controller/
│   ├── dto/
│   │   ├── request/
│   │   └── response/
│   ├── mapper/
│   └── exception/handler/
├── application/
│   ├── usecase/
│   ├── service/
│   └── exception/
├── domain/
│   ├── model/
│   ├── repository/
│   └── validation/
└── infrastructure/
    ├── persistence/
    │   ├── entity/
    │   ├── repository/
    │   └── mapper/
    ├── configuration/
    └── documentation/
```

#### Estrutura de Pastas (Frontend)

```
frontend/
├── src/
│   ├── components/
│   │   ├── MovieForm/
│   │   ├── MovieList/
│   │   ├── Ranking/
│   │   └── Statistics/
│   ├── pages/
│   │   ├── Home/
│   │   ├── Movies/
│   │   ├── Ranking/
│   │   └── Statistics/
│   ├── services/
│   │   └── api.ts
│   ├── types/
│   │   └── movie.ts
│   ├── App.tsx
│   └── main.tsx
├── .env
├── .env.example
├── index.html
├── package.json
├── tsconfig.json
└── vite.config.ts
```

### Estrutura Geral do Repositório

```
projeto-avaliativo-m12-ai-CineRankAI/
├── src/                    ← Backend Java/Spring Boot
├── frontend/               ← Frontend React/TypeScript
├── docs/
│   └── prompts/
├── .github/
│   └── workflows/
├── .kiro/
│   ├── hooks/
│   ├── skills/
│   └── steering/
├── README.md
└── pom.xml
```

---

## 🚀 Funcionalidades

### API (Backend)

| Funcionalidade | Método | Endpoint |
|---|---|---|
| Cadastrar filme | `POST` | `/movies` |
| Listar filmes | `GET` | `/movies` |
| Buscar filme por ID | `GET` | `/movies/{id}` |
| Atualizar filme | `PUT` | `/movies/{id}` |
| Remover filme | `DELETE` | `/movies/{id}` |
| Ranking de filmes | `GET` | `/movies/ranking` |
| Estatísticas | `GET` | `/movies/statistics` |

### Interface Web (Frontend)

| Tela / Seção | Descrição |
|---|---|
| Home | Resumo do CineRank AI e navegação principal |
| Cadastrar Filme | Formulário para registrar novo filme com nota e comentário |
| Lista de Filmes | Exibição de todos os filmes cadastrados |
| Ranking | Filmes ordenados por nota decrescente |
| Estatísticas | Média geral, quantidade por gênero, melhor e pior filme |

---

## ▶️ Como Executar

### Pré-requisitos
- Java 21
- Maven 3.9+
- Node.js 18+ e npm

### Backend

```bash
# Na raiz do projeto
mvn clean compile       # Compilar
mvn test                # Executar testes
mvn spring-boot:run     # Iniciar a aplicação
mvn clean package       # Gerar JAR
```

### Frontend

```bash
# Na pasta frontend/
cd frontend
npm install             # Instalar dependências
npm run dev             # Iniciar em modo desenvolvimento
npm run build           # Gerar build de produção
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

## 🖥️ Cenários de Uso via Interface

1. **Cadastrar um filme** — acessar a tela de cadastro, preencher título, gênero, diretor, ano, nota e comentário, e submeter o formulário
2. **Visualizar lista de filmes** — navegar para a lista e ver todos os filmes cadastrados com suas notas
3. **Consultar ranking** — acessar a tela de ranking e ver os filmes ordenados da maior para a menor nota
4. **Ver estatísticas** — acessar o painel de estatísticas para visualizar média geral, contagem por gênero, melhor e pior filme
5. **Remover um filme** — na lista de filmes, remover um registro e verificar que o ranking e as estatísticas são atualizados

---

## 📌 Regras de Negócio

- Título, gênero e diretor são obrigatórios
- Ano de lançamento deve ser válido
- Nota deve estar entre 0 e 10
- Comentário é opcional
- Não pode existir filme duplicado com mesmo título e ano
- Ranking ordenado por nota decrescente
- Remoção de filme impacta ranking e estatísticas imediatamente

---

## 🧪 Estratégia de Testes

| Tipo | Ferramenta | Escopo |
|---|---|---|
| Unitário | JUnit 5 + Mockito | Use cases, services, domain |
| Controller | MockMvc + `@WebMvcTest` | Controllers REST |
| Integração | Spring Boot Test + H2 | Fluxo completo |

Todos os testes são gerados e refinados com apoio de IA.

---

## 📂 Rastreabilidade de Prompts

Os prompts utilizados durante o desenvolvimento são registrados automaticamente em:

```
docs/prompts/<timestamp>_<usuario>.md
```

Cada arquivo contém resumo, responsável, data/hora e conteúdo integral do prompt original.

---

## 🔄 GitFlow

| Tipo | Padrão | Exemplo |
|---|---|---|
| Nova funcionalidade | `feature/task<N>` | `feature/task42` |
| Correção de bug | `bugfix/task<N>` | `bugfix/task15` |

**Commits** seguem o padrão Conventional Commits:
- `feat:` — nova funcionalidade
- `fix:` — correção de bug
- `refactor:` — refatoração
- `docs:` — documentação
- `test:` — testes

> ⚠️ Nunca commitar diretamente na branch `main`.

---

## 📋 Gerenciamento do Projeto

🔗 [Acessar Kanban — CineRank AI](https://github.com/orgs/IA-para-DEVs-SCTEC-T2/projects/19)

Colunas: Backlog → A Fazer → Em Andamento → Bloqueado → Em Revisão → Concluído

---

## ⚙️ Pipeline CI/CD

O projeto utiliza **GitHub Actions** para validação automática a cada push ou pull request.

| Gatilho | Branches |
|---|---|
| `push` | `main`, `develop`, `feature/**`, `bugfix/**` |
| `pull_request` | `main`, `develop` |

### Jobs configurados

| Job | Descrição |
|---|---|
| **Backend** | Compila, executa testes e gera JAR (Java 21 + Maven) |
| **Frontend** | Lint, testes e build (Node.js + Vite) — ativado quando `frontend/package.json` existir |

### Comandos executados no CI

```bash
# Backend
mvn clean compile          # compilação
mvn test                   # testes unitários e de controller
mvn clean package -DskipTests  # geração do JAR
```

> 📄 Documentação completa do pipeline: [`docs/pipeline-ci-cd.md`](docs/pipeline-ci-cd.md)
> 🤖 Pipeline criado com suporte de IA (Kiro) — prompts registrados em [`docs/prompts/`](docs/prompts/)

---

## 📖 Documentação da API

```
http://localhost:8080/swagger-ui.html
```

---

## 🎥 Vídeo de Demonstração

O vídeo do projeto será disponibilizado futuramente no YouTube (não listado).

```
LINK_DO_VIDEO
```

---

## 👨‍💻 Equipe

Projeto desenvolvido para fins acadêmicos na disciplina **IA para Desenvolvedores**.

---

## 📌 Status do Projeto

🚧 Em desenvolvimento.

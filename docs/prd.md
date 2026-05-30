# PRD — CineRank AI

> **Versão:** 1.0.0
> **Data:** 2026-05-26
> **Status:** Em desenvolvimento
> **Repositório:** [IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI](https://github.com/IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI)
> **Kanban:** [GitHub Projects — CineRank AI](https://github.com/orgs/IA-para-DEVs-SCTEC-T2/projects/19)

---

## Visão Geral do Produto

### Problema Resolvido

Usuários que assistem filmes em múltiplas plataformas de streaming não dispõem de uma forma centralizada e simples para registrar avaliações pessoais, organizar seu acervo e consultar quais filmes mais gostaram. Ferramentas existentes são genéricas, voltadas para avaliações públicas ou exigem cadastro em plataformas externas.

### Objetivo do CineRank AI

O **CineRank AI** é uma aplicação fullstack para cadastro, avaliação e ranking de filmes assistidos. Permite que o usuário registre filmes com nota e comentário, e consulte automaticamente rankings e estatísticas gerados a partir das suas avaliações.

### Propósito da API

A API REST (backend) é o núcleo da aplicação. Ela expõe endpoints para o ciclo completo de vida de um filme: cadastro, consulta, atualização, remoção, ranking e estatísticas. Toda a lógica de negócio reside no backend, seguindo Clean Architecture com separação entre domínio, use cases, adapters e infraestrutura.

### Propósito do Frontend

A interface web (frontend) é uma SPA em React + TypeScript que consome a API REST via Axios. Seu papel é exclusivamente de apresentação e integração — sem lógica de negócio. Oferece ao usuário uma experiência visual para todas as funcionalidades da API: cadastrar filmes, visualizar listas, consultar ranking e acompanhar estatísticas.

---

## Objetivos do Produto

| # | Objetivo | Descrição |
|---|----------|-----------|
| O1 | Cadastro de filmes | Permitir registrar filmes com título, gênero, diretor, ano, nota e comentário |
| O2 | Avaliações | Associar nota (0–10) e comentário opcional a cada filme cadastrado |
| O3 | Ranking automático | Gerar lista de filmes ordenada por nota decrescente sem configuração manual |
| O4 | Estatísticas | Calcular e expor média geral, contagem por gênero, melhor e pior filme |
| O5 | Visualização frontend | Oferecer interface web para todas as funcionalidades da API |
| O6 | Integração backend/frontend | Garantir comunicação fluida entre React e Spring Boot via REST/JSON |

---

## Escopo do Projeto

### Dentro do Escopo

- API REST com CRUD completo de filmes
- Endpoint de ranking ordenado por nota
- Endpoint de estatísticas agregadas
- Interface web React com 5 telas (Home, Filmes, Cadastro, Ranking, Estatísticas)
- Documentação Swagger/OpenAPI interativa
- Banco de dados H2 em memória para desenvolvimento e testes
- Testes automatizados (unitários, controller e integração)
- Pipeline CI/CD com GitHub Actions
- Tratamento centralizado de exceções com respostas JSON padronizadas
- Configuração de CORS para integração local frontend/backend

### Fora do Escopo (versão atual)

- Autenticação e autorização (JWT, OAuth2, Spring Security)
- Deploy em ambiente cloud (AWS, GCP, Azure, Heroku)
- Integração com APIs externas de filmes (TMDB, OMDB, IMDB)
- Banco de dados relacional externo (PostgreSQL, MySQL)
- Paginação e filtros avançados na listagem
- Sistema de favoritos ou listas personalizadas
- Notificações ou e-mails
- Aplicativo mobile
- Multi-usuário ou perfis de acesso

---

## Personas

### Persona 1 — Cinéfilo Entusiasta

**Nome:** Carlos, 32 anos, analista de sistemas
**Contexto:** Assiste de 3 a 5 filmes por semana em diferentes plataformas (Netflix, Prime, Disney+). Quer um lugar centralizado para registrar suas impressões e consultar quais filmes mais gostou.
**Necessidades:**
- Cadastrar filmes rapidamente com nota e comentário
- Consultar ranking pessoal dos melhores filmes
- Ver estatísticas do seu acervo (média, gêneros favoritos)

**Frustrações:** Ferramentas existentes são complexas, públicas ou exigem cadastro em plataformas externas.

---

### Persona 2 — Desenvolvedor de Software

**Nome:** Ana, 28 anos, desenvolvedora backend pleno
**Contexto:** Trabalha com Java e está avaliando o CineRank AI como referência de arquitetura para um projeto interno. Precisa entender rapidamente como o sistema está estruturado, quais padrões foram adotados e como o frontend se integra ao backend.
**Necessidades:**
- Consultar a documentação Swagger para entender os contratos da API
- Verificar a estrutura de pacotes e separação de responsabilidades
- Reproduzir o ambiente localmente para avaliar a solução

**Frustrações:** Projetos sem documentação clara, sem separação de responsabilidades ou com arquitetura monolítica difícil de estender.

---

## Requisitos Funcionais

| ID | Requisito | Descrição | Prioridade |
|----|-----------|-----------|------------|
| RF01 | Cadastrar filme | `POST /movies` — registrar filme com título, gênero, diretor, ano, nota e comentário | Alta |
| RF02 | Listar filmes | `GET /movies` — retornar todos os filmes cadastrados | Alta |
| RF03 | Buscar filme por ID | `GET /movies/{id}` — retornar detalhes de um filme específico | Alta |
| RF04 | Atualizar filme | `PUT /movies/{id}` — atualizar todos os dados de um filme | Alta |
| RF05 | Remover filme | `DELETE /movies/{id}` — excluir filme e impactar ranking/estatísticas | Alta |
| RF06 | Gerar ranking | `GET /movies/ranking` — listar filmes ordenados por nota decrescente com posição | Alta |
| RF07 | Gerar estatísticas | `GET /movies/statistics` — retornar total, média, melhor/pior filme e contagem por gênero | Alta |
| RF08 | Validar campos obrigatórios | Título, gênero, diretor e ano são obrigatórios; retornar `400` se ausentes | Alta |
| RF09 | Validar nota | Nota deve ser decimal entre 0 e 10; retornar `400` se fora do intervalo | Alta |
| RF10 | Validar ano de lançamento | Ano deve ser entre 1888 e o ano atual; retornar `400` se inválido | Alta |
| RF11 | Detectar duplicata | Bloquear cadastro de filme com mesmo título e ano; retornar `409 Conflict` | Alta |
| RF12 | Retornar 404 para recurso inexistente | Busca, atualização ou remoção de ID inexistente retorna `404 Not Found` | Alta |
| RF13 | Formato JSON padronizado de erro | Todos os erros retornam JSON com `timestamp`, `status`, `error`, `message`, `path` | Alta |
| RF14 | Documentação Swagger | Todos os endpoints documentados e testáveis via `http://localhost:8080/swagger-ui.html` | Alta |
| RF15 | Console H2 | Banco H2 acessível via `http://localhost:8080/h2-console` em desenvolvimento | Média |
| RF16 | Tela Home (frontend) | Rota `/` com nome, descrição e navegação para as demais telas | Alta |
| RF17 | Tela de lista de filmes (frontend) | Rota `/movies` com listagem, opção de remover e link para cadastro | Alta |
| RF18 | Tela de cadastro (frontend) | Rota `/movies/new` com formulário validado e integração com `POST /movies` | Alta |
| RF19 | Tela de ranking (frontend) | Rota `/ranking` com filmes ordenados por nota e posição | Alta |
| RF20 | Tela de estatísticas (frontend) | Rota `/statistics` com total, média, melhor/pior filme e contagem por gênero | Alta |
| RF21 | Validação frontend | Formulário valida campos obrigatórios antes de chamar a API | Alta |
| RF22 | Mensagens de feedback (frontend) | Exibir mensagens de sucesso e erro em todas as operações com a API | Alta |
| RF23 | Integração REST via Axios | Frontend consome API via instância Axios configurada com `baseURL` de variável de ambiente | Alta |

---

## Requisitos Não Funcionais

| ID | Requisito | Descrição |
|----|-----------|-----------|
| RNF01 | Arquitetura limpa | Backend segue Clean Architecture com camadas `api`, `application`, `domain` e `infrastructure` sem violação de dependências |
| RNF02 | Separação de responsabilidades | Controllers finos, use cases com única responsabilidade, repositórios sem lógica de negócio |
| RNF03 | Padrão REST | URLs em plural e kebab-case, verbos HTTP semânticos, status HTTP corretos |
| RNF04 | Formato JSON | Todas as requisições e respostas usam `Content-Type: application/json` |
| RNF05 | Testabilidade | Use cases testáveis com Mockito sem dependência de Spring; controllers testáveis com MockMvc |
| RNF06 | Documentação | Todos os endpoints documentados com `@Operation`, `@ApiResponse` e `@Tag` no Swagger |
| RNF07 | Simplicidade | Sem overengineering — implementar apenas o necessário para o escopo definido |
| RNF08 | Manutenibilidade | Código limpo, nomes descritivos, sem duplicação, sem abreviações obscuras |
| RNF09 | Integração frontend/backend | CORS configurado para `http://localhost:5173`; frontend nunca hardcoda URL da API |
| RNF10 | Tipagem estática | Frontend usa TypeScript com `strict: true`; sem `any` sem justificativa |
| RNF11 | Escopo de estilos | Frontend usa CSS Modules — sem CSS global exceto reset/base |
| RNF12 | Princípios SOLID | Código segue SRP, OCP, LSP, ISP e DIP em todas as camadas |
| RNF13 | Conventional Commits | Commits seguem padrão `feat:`, `fix:`, `refactor:`, `docs:`, `test:`, `chore:` |
| RNF14 | Builds reproduzíveis | `mvn clean verify` e `npm run build` devem completar sem erros em ambiente limpo |
| RNF15 | Pipeline CI/CD | GitHub Actions executa `mvn clean verify` em pushes para `main`, `develop` e `feature/**` |

---

## Fluxos Principais

### Fluxo 1 — Cadastro de Filme

```
Usuário (frontend)
  → preenche formulário em /movies/new
  → frontend valida campos obrigatórios e nota (0–10)
  → frontend chama POST /movies com JSON
  → MovieController recebe request e aciona @Valid
  → CreateMovieUseCase verifica duplicata via MovieRepository
  → se duplicata: lança DuplicateMovieException → GlobalExceptionHandler → 409 Conflict
  → se válido: persiste via MovieJpaRepository → retorna MovieResponse
  → frontend exibe mensagem de sucesso e redireciona para /movies
```

### Fluxo 2 — Listagem de Filmes

```
Usuário (frontend)
  → acessa /movies
  → frontend chama GET /movies
  → MovieController aciona GetAllMoviesUseCase
  → use case busca todos via MovieRepository
  → retorna List<MovieResponse> com 200 OK
  → frontend renderiza lista com título, gênero, diretor, ano e nota
  → se lista vazia: exibe "Nenhum filme cadastrado ainda."
```

### Fluxo 3 — Consulta de Ranking

```
Usuário (frontend)
  → acessa /ranking
  → frontend chama GET /movies/ranking
  → MovieController aciona GetMovieRankingUseCase
  → use case busca todos os filmes e ordena por rating DESC, id ASC (desempate)
  → atribui posição sequencial a cada filme
  → retorna List<MovieRankingResponse> com 200 OK
  → frontend exibe posição, título, nota, gênero e diretor
```

### Fluxo 4 — Consulta de Estatísticas

```
Usuário (frontend)
  → acessa /statistics
  → frontend chama GET /movies/statistics
  → MovieController aciona GetMovieStatisticsUseCase
  → use case calcula em memória: total, média (2 casas), melhor/pior filme, contagem por gênero
  → retorna MovieStatisticsResponse com 200 OK
  → frontend exibe métricas e contagem por gênero
  → se sem filmes: exibe "Nenhuma estatística disponível ainda."
```

### Fluxo 5 — Remoção de Filme

```
Usuário (frontend)
  → clica em remover na lista /movies
  → frontend chama DELETE /movies/{id}
  → MovieController aciona DeleteMovieUseCase
  → use case verifica existência via MovieRepository
  → se não encontrado: lança MovieNotFoundException → 404 Not Found
  → se encontrado: remove do banco H2
  → retorna 204 No Content
  → frontend atualiza lista automaticamente e exibe mensagem de sucesso
  → ranking e estatísticas refletem a remoção na próxima consulta
```

---

## Regras de Negócio

| ID | Regra | Detalhe |
|----|-------|---------|
| RN01 | Título obrigatório | `title` não pode ser nulo ou vazio (`@NotBlank`) |
| RN02 | Gênero obrigatório | `genres` deve conter ao menos 1 e no máximo 5 valores do enum `Genre` |
| RN03 | Diretor obrigatório | `director` não pode ser nulo ou vazio (`@NotBlank`) |
| RN04 | Ano válido | `releaseYear` deve ser inteiro entre 1888 e o ano atual (`@Min(1888)`, `@Max(anoAtual)`) |
| RN05 | Nota entre 0 e 10 | `rating` deve ser decimal entre 0.0 e 10.0 inclusive (`@DecimalMin("0.0")`, `@DecimalMax("10.0")`) |
| RN06 | Comentário opcional | `comment` pode ser nulo ou vazio — não há validação obrigatória |
| RN07 | Sem duplicatas | Não pode existir dois filmes com mesmo `title` e `releaseYear`; retorna `409 Conflict` |
| RN08 | Ranking por nota decrescente | Filmes ordenados por `rating` DESC; empate desfeito por `id` ASC (primeiro cadastrado) |
| RN09 | Estatísticas sobre dados reais | Cálculos consideram apenas filmes efetivamente cadastrados no momento da consulta |
| RN10 | 404 para recurso inexistente | Busca, atualização ou remoção de ID inexistente retorna `404 Not Found` com mensagem descritiva |
| RN11 | Remoção impacta ranking e estatísticas | Após `DELETE /movies/{id}`, o filme não aparece em nenhuma consulta subsequente |
| RN12 | Respostas em JSON | Todas as respostas da API (sucesso e erro) são `application/json` |
| RN13 | Erros de validação retornam 400 | Campos inválidos ou ausentes retornam `400 Bad Request` com mensagem descritiva dos campos |
| RN14 | Erros de negócio retornam 422 | Violações de regra de negócio (exceto duplicata) retornam `422 Unprocessable Entity` |

---

## Estrutura da Solução

### Frontend — React + TypeScript + Vite

Aplicação SPA localizada em `frontend/`. Responsável pela interface visual e integração com a API. Não contém lógica de negócio.

| Tecnologia | Versão | Papel |
|------------|--------|-------|
| React | 18.x | Biblioteca de componentes funcionais com hooks |
| TypeScript | 5.x | Tipagem estática com `strict: true` |
| Vite | 5.x | Build tool e dev server com hot reload |
| Axios | 1.x | Cliente HTTP para consumo da API REST |
| React Router | 6.x | Roteamento entre páginas da SPA |
| CSS Modules | — | Estilização com escopo local por componente |

### Backend — Java 21 + Spring Boot 3.x

API REST localizada em `src/`. Implementa toda a lógica de negócio seguindo Clean Architecture.

| Tecnologia | Versão | Papel |
|------------|--------|-------|
| Java | 21 | Linguagem principal |
| Spring Boot | 3.x | Framework de aplicação |
| Spring Web | — | Camada REST (controllers, DTOs) |
| Spring Validation | — | Bean Validation (`@Valid`, `@NotBlank`, etc.) |
| Spring Data JPA | — | Abstração de persistência |
| Hibernate | — | Provedor JPA |
| Lombok | — | Redução de boilerplate (`@Builder`, `@RequiredArgsConstructor`) |
| Springdoc OpenAPI | — | Geração automática do Swagger UI |

### H2 Database

Banco de dados relacional em memória. Configurado via `application.yml` com `jdbc:h2:mem:cinerankai`. Console acessível em `http://localhost:8080/h2-console`. Dados são perdidos ao reiniciar a aplicação (comportamento esperado nesta versão).

### Swagger / OpenAPI

Documentação interativa gerada automaticamente pelo Springdoc OpenAPI. Acessível em `http://localhost:8080/swagger-ui.html`. Todos os endpoints documentados com `@Operation`, `@ApiResponse`, `@Tag` e `@Parameter`.

### GitHub Actions

Pipeline CI/CD em `.github/workflows/ci.yml`. Acionado em pushes para `main`, `develop` e `feature/**`. Executa `mvn clean verify` com Java 21 e cache Maven. Falhas bloqueiam merge via branch protection.

---

## Integração Frontend/Backend

### Configuração do Axios

A instância do Axios é configurada em `src/services/api.ts` com `baseURL` lida de `import.meta.env.VITE_API_BASE_URL`. O arquivo `frontend/.env` define `VITE_API_BASE_URL=http://localhost:8080` para desenvolvimento local.

### Contrato REST

Toda comunicação usa `Content-Type: application/json`. O frontend nunca usa `fetch` diretamente — sempre a instância configurada do Axios. Erros da API são capturados e exibidos como mensagens amigáveis ao usuário.

### CORS

O backend configura CORS via `WebMvcConfigurer` no pacote `infrastructure.configuration`, permitindo requisições de `http://localhost:5173` com os métodos `GET`, `POST`, `PUT`, `PATCH`, `DELETE` e `OPTIONS`.

### Endpoints Consumidos pelo Frontend

| Tela | Método | Endpoint | Ação |
|------|--------|----------|------|
| Lista de Filmes | `GET` | `/movies` | Carregar lista |
| Cadastro | `POST` | `/movies` | Registrar filme |
| Lista de Filmes | `DELETE` | `/movies/{id}` | Remover filme |
| Ranking | `GET` | `/movies/ranking` | Carregar ranking |
| Estatísticas | `GET` | `/movies/statistics` | Carregar métricas |

---

## Estratégia de Testes

### Backend

| Tipo | Ferramenta | Localização | Escopo |
|------|------------|-------------|--------|
| Unitário | JUnit 5 + Mockito | `src/test/java/.../application` | Use cases, services, domain |
| Controller | MockMvc + `@WebMvcTest` | `src/test/java/.../api/controller` | Controllers REST isolados |
| Integração | `@SpringBootTest` + H2 | `src/test/java/.../integration` | Fluxo completo com banco em memória |

**Padrão obrigatório:** Arrange → Act → Assert em todos os testes.
**Nomenclatura:** `deveLancarExcecaoQuandoNotaForInvalida()` — nomes descritivos em português.
**Mocks:** Simulam apenas o comportamento necessário para o teste; sem acoplamento a banco real.

### Frontend

Testes de componentes e integração com a API são planejados para versões futuras. Na versão atual, a validação do frontend é feita manualmente via Swagger UI e testes de integração do backend.

---

## Critérios de Aceite

### Backend

- [ ] `mvn clean verify` executa sem erros em ambiente limpo
- [ ] Todos os endpoints respondem conforme especificado (status HTTP, formato JSON)
- [ ] Validações retornam `400` com mensagem descritiva dos campos inválidos
- [ ] Duplicata retorna `409 Conflict`
- [ ] ID inexistente retorna `404 Not Found`
- [ ] Ranking ordenado por nota decrescente com posição correta
- [ ] Estatísticas calculadas corretamente (média com 2 casas decimais, melhor/pior filme)
- [ ] Remoção impacta ranking e estatísticas imediatamente

### Frontend

- [ ] `npm run build` completa sem erros de TypeScript
- [ ] Todas as 5 telas renderizam corretamente (Home, Filmes, Cadastro, Ranking, Estatísticas)
- [ ] Formulário de cadastro valida campos antes de chamar a API
- [ ] Mensagens de sucesso e erro exibidas em todas as operações
- [ ] Remoção de filme atualiza a lista automaticamente
- [ ] Telas de ranking e estatísticas exibem dados corretos da API

### Testes

- [ ] Toda regra de negócio tem ao menos um teste unitário
- [ ] Controllers testados com MockMvc (`@WebMvcTest`)
- [ ] Testes de integração cobrem fluxo completo de cadastro, listagem e remoção
- [ ] Nenhum teste acoplado a banco de dados real

### Documentação

- [ ] Swagger UI acessível em `http://localhost:8080/swagger-ui.html`
- [ ] Todos os endpoints documentados com `@Operation` e `@ApiResponse`
- [ ] README com instruções de instalação e execução

### CI/CD

- [ ] Pipeline GitHub Actions acionado em push para `main`, `develop` e `feature/**`
- [ ] `mvn clean verify` executado com sucesso no pipeline
- [ ] Falha no build bloqueia merge via branch protection

---

## Restrições

| Restrição | Detalhe |
|-----------|---------|
| Sem autenticação | Não há JWT, OAuth2 ou Spring Security nesta versão — todos os endpoints são públicos |
| Sem deploy cloud obrigatório | A aplicação roda localmente; deploy em cloud não é requisito desta versão |
| Sem integração externa de filmes | Não há integração com TMDB, OMDB ou IMDB — dados inseridos manualmente pelo usuário |
| Banco em memória | H2 em memória — dados perdidos ao reiniciar a aplicação |
| Sem paginação | Listagem retorna todos os filmes sem paginação ou filtros |

---

## Melhorias Futuras

| # | Melhoria | Justificativa |
|---|----------|---------------|
| MF01 | Migração para PostgreSQL | Persistência real com dados entre reinicializações |
| MF02 | Autenticação JWT | Suporte a múltiplos usuários com perfis individuais |
| MF03 | Containerização com Docker | Facilitar deploy e reprodutibilidade do ambiente |
| MF04 | Deploy em cloud | Disponibilizar a aplicação publicamente (Railway, Render, AWS) |
| MF05 | Filtros e busca | Filtrar filmes por gênero, diretor, ano ou nota |
| MF06 | Paginação | Suporte a grandes volumes de filmes com paginação na listagem |
| MF07 | Sistema de favoritos | Marcar filmes como favoritos e criar listas personalizadas |
| MF08 | Integração com TMDB | Buscar dados de filmes automaticamente pela API do The Movie Database |
| MF09 | Testes frontend | Implementar testes de componentes com Vitest e React Testing Library |
| MF10 | Modo escuro | Suporte a tema escuro na interface web |

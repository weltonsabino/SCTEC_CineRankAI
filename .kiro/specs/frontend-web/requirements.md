# Requirements Document

## Introduction

O domínio `frontend-web` cobre a interface web do CineRank AI, desenvolvida com React 18, TypeScript 5 e Vite 5. A interface permite que usuários interajam visualmente com todas as funcionalidades da API: cadastrar filmes, listar avaliações, consultar o ranking e visualizar estatísticas.

O frontend é uma aplicação SPA (Single Page Application) que consome a API REST do backend via Axios. Ele não contém lógica de negócio — apenas apresentação e integração com a API.

---

## Glossário

| Termo | Definição |
|-------|-----------|
| SPA | Single Page Application — aplicação web que carrega uma única página HTML e atualiza o conteúdo dinamicamente |
| Componente | Unidade reutilizável de interface em React, implementada como função TypeScript |
| Página | Componente de nível superior associado a uma rota da aplicação |
| Hook customizado | Função React prefixada com `use` que encapsula lógica de estado e efeitos |
| CSS Module | Arquivo `.module.css` com escopo local ao componente, evitando conflitos de estilo |
| Axios | Biblioteca HTTP para consumo da API REST com suporte a interceptors e tipagem |
| `VITE_API_BASE_URL` | Variável de ambiente que define a URL base da API (ex: `http://localhost:8080`) |
| `api.ts` | Instância configurada do Axios com `baseURL` e headers padrão |
| React Router | Biblioteca de roteamento para navegação entre páginas na SPA |

---

## Restrições de Implementação

- O frontend NÃO contém lógica de negócio — apenas apresentação e integração com a API
- Nunca usar `fetch` diretamente — sempre usar a instância configurada do Axios em `services/api.ts`
- Nunca hardcodar a URL da API — sempre usar `import.meta.env.VITE_API_BASE_URL`
- Sem class components — apenas componentes funcionais com hooks
- Sem `any` no TypeScript sem justificativa explícita
- Estilização exclusivamente via CSS Modules — sem CSS global exceto reset/base
- Depende do domínio `project-setup` (CORS configurado no backend) e de todos os domínios de backend estarem funcionais

---

## Requirements

### Requirement 1: Configuração do Projeto Frontend

**User Story:** Como desenvolvedor, quero o projeto frontend configurado com React, TypeScript e Vite, para que eu possa iniciar o desenvolvimento sem configuração manual.

#### Acceptance Criteria

1. THE projeto frontend SHALL estar na pasta `frontend/` na raiz do repositório
2. THE `package.json` SHALL declarar as dependências: `react@18.x`, `react-dom@18.x`, `react-router-dom@6.x`, `axios@1.x`
3. THE `package.json` SHALL declarar as devDependencies: `typescript@5.x`, `vite@5.x`, `@vitejs/plugin-react`, `@types/react`, `@types/react-dom`
4. THE `tsconfig.json` SHALL ter `strict: true` habilitado
5. THE arquivo `frontend/.env.example` SHALL existir com `VITE_API_BASE_URL=http://localhost:8080`
6. WHEN `npm run dev` for executado, THE dev server SHALL iniciar em `http://localhost:5173`
7. WHEN `npm run build` for executado, THE build SHALL completar sem erros de TypeScript

---

### Requirement 2: Integração com a API via Axios

**User Story:** Como desenvolvedor, quero uma instância configurada do Axios, para que todas as chamadas à API usem a mesma configuração base.

#### Acceptance Criteria

1. THE arquivo `src/services/api.ts` SHALL exportar uma instância Axios com `baseURL` lida de `import.meta.env.VITE_API_BASE_URL`
2. THE instância SHALL ter `headers: { 'Content-Type': 'application/json' }` configurado por padrão
3. THE arquivo `src/types/movie.ts` SHALL declarar as interfaces TypeScript: `Movie`, `CreateMovieRequest`, `UpdateMovieRequest`, `MovieRankingItem`, `MovieStatistics`, `GenreCount`
4. WHEN a API retornar um erro, THE frontend SHALL exibir uma mensagem de erro amigável ao usuário — nunca expor stack trace

---

### Requirement 3: Tela Home

**User Story:** Como usuário, quero uma tela inicial com resumo do CineRank AI e navegação, para que eu possa entender o sistema e acessar as funcionalidades.

#### Acceptance Criteria

1. THE rota `/` SHALL renderizar a página `Home`
2. THE página `Home` SHALL exibir o nome da aplicação e uma breve descrição
3. THE página `Home` SHALL conter links de navegação para: Filmes (`/movies`), Ranking (`/ranking`) e Estatísticas (`/statistics`)

---

### Requirement 4: Tela de Lista de Filmes

**User Story:** Como usuário, quero visualizar todos os filmes cadastrados, para que eu possa consultar meu acervo de avaliações.

#### Acceptance Criteria

1. THE rota `/movies` SHALL renderizar a página `Movies` com a lista de filmes
2. WHEN a página carregar, THE frontend SHALL chamar `GET /movies` e exibir os filmes retornados
3. THE lista SHALL exibir para cada filme: título, gênero, diretor, ano e nota
4. WHEN não houver filmes, THE página SHALL exibir a mensagem `"Nenhum filme cadastrado ainda."`
5. THE página SHALL conter um botão ou link para a tela de cadastro (`/movies/new`)
6. WHEN o usuário clicar em remover um filme, THE frontend SHALL chamar `DELETE /movies/{id}` e atualizar a lista automaticamente
7. WHEN a remoção for bem-sucedida, THE frontend SHALL exibir mensagem de sucesso
8. WHEN a remoção falhar, THE frontend SHALL exibir mensagem de erro

---

### Requirement 5: Tela de Cadastro de Filme

**User Story:** Como usuário, quero cadastrar um novo filme com nota e comentário, para que eu possa registrar minha avaliação.

#### Acceptance Criteria

1. THE rota `/movies/new` SHALL renderizar a página com o formulário de cadastro
2. THE formulário SHALL conter os campos: título (obrigatório), gênero (obrigatório), diretor (obrigatório), ano de lançamento (obrigatório), nota 0–10 (obrigatório), comentário (opcional)
3. THE formulário SHALL validar os campos obrigatórios antes de enviar — campos vazios devem exibir mensagem de erro inline
4. THE campo nota SHALL aceitar apenas valores entre 0 e 10
5. WHEN o formulário for submetido com dados válidos, THE frontend SHALL chamar `POST /movies`
6. WHEN o cadastro for bem-sucedido, THE frontend SHALL redirecionar para `/movies` e exibir mensagem de sucesso
7. WHEN o cadastro falhar (ex: filme duplicado), THE frontend SHALL exibir a mensagem de erro retornada pela API

---

### Requirement 6: Tela de Ranking

**User Story:** Como usuário, quero visualizar o ranking dos filmes mais bem avaliados, para que eu possa ver quais filmes tiveram as melhores notas.

#### Acceptance Criteria

1. THE rota `/ranking` SHALL renderizar a página `Ranking`
2. WHEN a página carregar, THE frontend SHALL chamar `GET /movies/ranking` e exibir os filmes ordenados
3. THE lista SHALL exibir para cada filme: posição, título, nota, gênero e diretor
4. WHEN não houver filmes, THE página SHALL exibir a mensagem `"Nenhum filme no ranking ainda."`

---

### Requirement 7: Tela de Estatísticas

**User Story:** Como usuário, quero visualizar estatísticas dos meus filmes avaliados, para que eu tenha uma visão geral do meu acervo.

#### Acceptance Criteria

1. THE rota `/statistics` SHALL renderizar a página `Statistics`
2. WHEN a página carregar, THE frontend SHALL chamar `GET /movies/statistics` e exibir as métricas
3. THE página SHALL exibir: total de filmes, média geral das notas, melhor filme (título e nota), pior filme (título e nota)
4. THE página SHALL exibir a contagem de filmes por gênero
5. WHEN não houver filmes, THE página SHALL exibir `"Nenhuma estatística disponível ainda."`

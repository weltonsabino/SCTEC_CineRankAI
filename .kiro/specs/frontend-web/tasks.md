# Implementation Plan: frontend-web

## Overview

Criar o projeto frontend React/TypeScript/Vite com configuração base, tipos TypeScript, serviço Axios, roteamento e todas as páginas: Home, Lista de Filmes, Cadastro, Ranking e Estatísticas.

---

## Task Dependency Graph

```json
{
  "waves": [
    { "wave": 1, "tasks": ["1"] },
    { "wave": 2, "tasks": ["2", "3"] },
    { "wave": 3, "tasks": ["4", "5"] },
    { "wave": 4, "tasks": ["6", "7"] },
    { "wave": 5, "tasks": ["8"] }
  ]
}
```

---

## Tasks

### 1. Inicializar projeto Vite e configurar ambiente

- [ ] Criar projeto com `npm create vite@latest frontend -- --template react-ts` na raiz do repositório
- [ ] Instalar dependências: `react-router-dom@6.x`, `axios@1.x`
- [ ] Verificar `tsconfig.json` com `strict: true` habilitado
- [ ] Criar `frontend/.env` com `VITE_API_BASE_URL=http://localhost:8080`
- [ ] Criar `frontend/.env.example` com `VITE_API_BASE_URL=http://localhost:8080`
- [ ] Remover arquivos de template padrão do Vite (App.css, assets/react.svg, conteúdo de App.tsx)

**Requirements:** 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7

---

### 2. Criar tipos TypeScript e serviço Axios

- [ ] Criar `src/types/movie.ts` com interfaces: `Movie`, `CreateMovieRequest`, `UpdateMovieRequest`, `MovieRankingItem`, `GenreCount`, `MovieStatistics`
- [ ] Criar `src/services/api.ts` com instância Axios configurada com `baseURL` de `import.meta.env.VITE_API_BASE_URL` e header `Content-Type: application/json`
- [ ] Criar `src/services/movieService.ts` com funções: `findAll`, `findById`, `create`, `update`, `remove`, `getRanking`, `getStatistics`
- [ ] Tipar todas as funções com os tipos de `movie.ts` — sem `any`

**Requirements:** 2.1, 2.2, 2.3, 2.4

---

### 3. Configurar roteamento e layout base

- [ ] Instalar `react-router-dom` se não instalado
- [ ] Criar `src/App.tsx` com `BrowserRouter` e `Routes` definindo as 5 rotas: `/`, `/movies`, `/movies/new`, `/ranking`, `/statistics`
- [ ] Criar `src/main.tsx` renderizando `<App />` no elemento `#root`
- [ ] Criar componente de navegação reutilizável (ex: `src/components/Navbar/Navbar.tsx`) com links para as 4 seções principais
- [ ] Criar CSS Module base para reset e variáveis globais em `src/index.css`

**Requirements:** 3.1, 3.2, 3.3

---

### 4. Criar página Home e página de Lista de Filmes

- [ ] Criar `src/pages/Home/HomePage.tsx` com nome da aplicação, descrição e links de navegação
- [ ] Criar `src/pages/Home/HomePage.module.css`
- [ ] Criar `src/components/MovieList/MovieList.tsx` com props: `movies: Movie[]`, `onDelete: (id: number) => void`
- [ ] Criar `src/components/MovieList/MovieList.module.css`
- [ ] Criar `src/pages/Movies/MoviesPage.tsx` que chama `movieService.findAll()` no `useEffect`, exibe `MovieList`, botão para `/movies/new` e mensagem quando lista vazia
- [ ] Implementar handler de remoção: chamar `movieService.remove(id)` e recarregar lista
- [ ] Exibir mensagem de sucesso/erro após remoção

**Requirements:** 3.1, 3.2, 3.3, 4.1, 4.2, 4.3, 4.4, 4.5, 4.6, 4.7, 4.8

---

### 5. Criar página de Cadastro de Filme

- [ ] Criar `src/components/MovieForm/MovieForm.tsx` com campos controlados: título, gênero, diretor, ano, nota (0–10), comentário
- [ ] Implementar validação frontend: campos obrigatórios exibem erro inline se vazios ao submeter
- [ ] Implementar validação de nota: aceitar apenas valores entre 0 e 10
- [ ] Criar `src/components/MovieForm/MovieForm.module.css`
- [ ] Criar `src/pages/Movies/MovieFormPage.tsx` que usa `MovieForm` e chama `movieService.create(data)` ao submeter
- [ ] WHEN cadastro bem-sucedido → navegar para `/movies` via `useNavigate()` e exibir mensagem de sucesso
- [ ] WHEN cadastro falhar → exibir mensagem de erro retornada pela API

**Requirements:** 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7

---

### 6. Criar página de Ranking

- [ ] Criar `src/components/RankingList/RankingList.tsx` com props: `items: MovieRankingItem[]`
- [ ] Exibir para cada item: posição, título, nota, gênero, diretor
- [ ] Criar `src/components/RankingList/RankingList.module.css`
- [ ] Criar `src/pages/Ranking/RankingPage.tsx` que chama `movieService.getRanking()` no `useEffect` e exibe `RankingList`
- [ ] WHEN lista vazia → exibir `"Nenhum filme no ranking ainda."`

**Requirements:** 6.1, 6.2, 6.3, 6.4

---

### 7. Criar página de Estatísticas

- [ ] Criar `src/components/StatisticsPanel/StatisticsPanel.tsx` com props: `statistics: MovieStatistics`
- [ ] Exibir: total de filmes, média geral, melhor filme (título + nota), pior filme (título + nota), contagem por gênero
- [ ] Criar `src/components/StatisticsPanel/StatisticsPanel.module.css`
- [ ] Criar `src/pages/Statistics/StatisticsPage.tsx` que chama `movieService.getStatistics()` no `useEffect` e exibe `StatisticsPanel`
- [ ] WHEN `totalMovies === 0` → exibir `"Nenhuma estatística disponível ainda."`

**Requirements:** 7.1, 7.2, 7.3, 7.4, 7.5

---

### 8. Tratamento global de erros de API

- [ ] Adicionar interceptor de resposta no `src/services/api.ts` para capturar erros Axios e extrair a mensagem do campo `message` do `ErrorResponse`
- [ ] Garantir que nenhuma página exiba stack trace ou objeto de erro bruto ao usuário
- [ ] Testar manualmente os cenários: API offline, 404, 409, 400, 500

**Requirements:** 2.4, 4.8, 5.7

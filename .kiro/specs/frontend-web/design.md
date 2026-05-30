# Design Document

## Overview

O `frontend-web` é uma SPA React/TypeScript/Vite que consome a API REST do CineRank AI. A estrutura segue separação de responsabilidades: `pages/` contém componentes de rota, `components/` contém componentes reutilizáveis, `services/` centraliza as chamadas à API e `types/` define as interfaces TypeScript.

---

## Architecture

```
Browser
  │
  ▼
┌─────────────────────────────────────────────────────┐
│  React Router (react-router-dom)                     │
│  App.tsx — define as rotas                           │
├─────────────────────────────────────────────────────┤
│  pages/                                              │
│  Home / Movies / Ranking / Statistics                │
│  (componentes de rota — orquestram dados e UI)       │
├─────────────────────────────────────────────────────┤
│  components/                                         │
│  MovieForm / MovieList / RankingList / StatisticsPanel│
│  (componentes reutilizáveis de UI)                   │
├─────────────────────────────────────────────────────┤
│  services/api.ts                                     │
│  Instância Axios + funções de chamada à API          │
├─────────────────────────────────────────────────────┤
│  types/movie.ts                                      │
│  Interfaces TypeScript (Movie, CreateMovieRequest...) │
└─────────────────────────────────────────────────────┘
          │ HTTP (Axios)
          ▼
   Backend API (localhost:8080)
```

---

## Fluxo de Execução

**Exemplo: Cadastrar filme**

1. Usuário acessa `/movies/new`
2. `MovieFormPage` renderiza o componente `MovieForm`
3. Usuário preenche o formulário e clica em "Cadastrar"
4. `MovieForm` valida os campos localmente
5. Se válido → chama `movieService.create(data)` → `POST /movies`
6. Se sucesso → navega para `/movies` via `useNavigate()` e exibe toast de sucesso
7. Se erro → exibe mensagem de erro retornada pela API

---

## Components and Interfaces

### 1. `src/services/api.ts`

```typescript
import axios from 'axios';

/**
 * Instância configurada do Axios para consumo da API CineRank AI.
 * A URL base é lida da variável de ambiente VITE_API_BASE_URL.
 */
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export default api;
```

---

### 2. `src/types/movie.ts`

```typescript
/**
 * Interfaces TypeScript para os modelos de dados do CineRank AI.
 */

export interface Movie {
  id: number;
  title: string;
  genre: string;
  director: string;
  releaseYear: number;
  rating: number;
  comment?: string;
  createdAt: string;
}

export interface CreateMovieRequest {
  title: string;
  genre: string;
  director: string;
  releaseYear: number;
  rating: number;
  comment?: string;
}

export interface UpdateMovieRequest extends CreateMovieRequest {}

export interface MovieRankingItem {
  position: number;
  id: number;
  title: string;
  genre: string;
  director: string;
  releaseYear: number;
  rating: number;
  comment?: string;
}

export interface GenreCount {
  genre: string;
  count: number;
}

export interface MovieStatistics {
  totalMovies: number;
  averageRating: number;
  bestMovie: Movie | null;
  worstMovie: Movie | null;
  moviesByGenre: GenreCount[];
}
```

---

### 3. `src/services/movieService.ts`

```typescript
import api from './api';
import type { Movie, CreateMovieRequest, UpdateMovieRequest, MovieRankingItem, MovieStatistics } from '../types/movie';

/**
 * Serviço de integração com os endpoints de filmes da API CineRank AI.
 */
export const movieService = {
  findAll: (): Promise<Movie[]> =>
    api.get<Movie[]>('/movies').then(res => res.data),

  findById: (id: number): Promise<Movie> =>
    api.get<Movie>(`/movies/${id}`).then(res => res.data),

  create: (data: CreateMovieRequest): Promise<Movie> =>
    api.post<Movie>('/movies', data).then(res => res.data),

  update: (id: number, data: UpdateMovieRequest): Promise<Movie> =>
    api.put<Movie>(`/movies/${id}`, data).then(res => res.data),

  remove: (id: number): Promise<void> =>
    api.delete(`/movies/${id}`).then(() => undefined),

  getRanking: (): Promise<MovieRankingItem[]> =>
    api.get<MovieRankingItem[]>('/movies/ranking').then(res => res.data),

  getStatistics: (): Promise<MovieStatistics> =>
    api.get<MovieStatistics>('/movies/statistics').then(res => res.data),
};
```

---

### 4. `src/App.tsx`

```typescript
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import HomePage from './pages/Home/HomePage';
import MoviesPage from './pages/Movies/MoviesPage';
import MovieFormPage from './pages/Movies/MovieFormPage';
import RankingPage from './pages/Ranking/RankingPage';
import StatisticsPage from './pages/Statistics/StatisticsPage';

/**
 * Componente raiz da aplicação. Define as rotas da SPA.
 */
function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/movies" element={<MoviesPage />} />
        <Route path="/movies/new" element={<MovieFormPage />} />
        <Route path="/ranking" element={<RankingPage />} />
        <Route path="/statistics" element={<StatisticsPage />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
```

---

## Data Models

Todos os modelos são interfaces TypeScript definidas em `src/types/movie.ts` — ver seção Components acima.

---

## File Structure

```
frontend/
├── src/
│   ├── components/
│   │   ├── MovieForm/
│   │   │   ├── MovieForm.tsx
│   │   │   └── MovieForm.module.css
│   │   ├── MovieList/
│   │   │   ├── MovieList.tsx
│   │   │   └── MovieList.module.css
│   │   ├── RankingList/
│   │   │   ├── RankingList.tsx
│   │   │   └── RankingList.module.css
│   │   └── StatisticsPanel/
│   │       ├── StatisticsPanel.tsx
│   │       └── StatisticsPanel.module.css
│   ├── pages/
│   │   ├── Home/
│   │   │   ├── HomePage.tsx
│   │   │   └── HomePage.module.css
│   │   ├── Movies/
│   │   │   ├── MoviesPage.tsx
│   │   │   ├── MovieFormPage.tsx
│   │   │   └── Movies.module.css
│   │   ├── Ranking/
│   │   │   ├── RankingPage.tsx
│   │   │   └── Ranking.module.css
│   │   └── Statistics/
│   │       ├── StatisticsPage.tsx
│   │       └── Statistics.module.css
│   ├── services/
│   │   ├── api.ts
│   │   └── movieService.ts
│   ├── types/
│   │   └── movie.ts
│   ├── App.tsx
│   ├── App.module.css
│   └── main.tsx
├── .env
├── .env.example
├── index.html
├── package.json
├── tsconfig.json
└── vite.config.ts
```

---

## Error Handling

| Situação | Comportamento |
|----------|---------------|
| API indisponível | Exibir mensagem `"Não foi possível conectar ao servidor."` |
| `404 Not Found` da API | Exibir mensagem da API ou `"Recurso não encontrado."` |
| `409 Conflict` (duplicata) | Exibir mensagem da API: `"Filme já cadastrado com este título e ano"` |
| `400 Bad Request` | Exibir erros de validação retornados pela API |
| `500 Internal Server Error` | Exibir `"Erro interno do servidor. Tente novamente mais tarde."` |
| Campo obrigatório vazio (frontend) | Exibir mensagem inline abaixo do campo antes de enviar |

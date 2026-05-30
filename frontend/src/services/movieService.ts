import api from './api';
import type {
  Movie,
  CreateMovieRequest,
  UpdateMovieRequest,
  MovieRankingItem,
  MovieStatistics,
} from '../types/movie';

/**
 * Serviço de integração com os endpoints de filmes da API CineRank AI.
 */
export const movieService = {
  findAll: (): Promise<Movie[]> =>
    api.get<Movie[]>('/movies').then((res) => res.data),

  findById: (id: number): Promise<Movie> =>
    api.get<Movie>(`/movies/${id}`).then((res) => res.data),

  create: (data: CreateMovieRequest): Promise<Movie> =>
    api.post<Movie>('/movies', data).then((res) => res.data),

  update: (id: number, data: UpdateMovieRequest): Promise<Movie> =>
    api.put<Movie>(`/movies/${id}`, data).then((res) => res.data),

  remove: (id: number): Promise<void> =>
    api.delete(`/movies/${id}`).then(() => undefined),

  getRanking: (): Promise<MovieRankingItem[]> =>
    api.get<MovieRankingItem[]>('/movies/ranking').then((res) => res.data),

  getStatistics: (): Promise<MovieStatistics> =>
    api.get<MovieStatistics>('/movies/statistics').then((res) => res.data),
};

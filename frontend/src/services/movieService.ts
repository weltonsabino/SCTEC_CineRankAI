import api from './api';
import type {
  Movie,
  CreateMovieRequest,
  MovieRankingItem,
  MovieStatistics,
  GenreOption,
} from '../types/movie';

/**
 * Serviço de integração com a API de filmes do CineRank AI.
 */
export const movieService = {
  async findAll(): Promise<Movie[]> {
    const response = await api.get<Movie[]>('/movies');
    return response.data;
  },

  async create(data: CreateMovieRequest): Promise<Movie> {
    const response = await api.post<Movie>('/movies', data);
    return response.data;
  },

  async remove(id: number): Promise<void> {
    await api.delete(`/movies/${id}`);
  },

  async getRanking(): Promise<MovieRankingItem[]> {
    const response = await api.get<MovieRankingItem[]>('/movies/ranking');
    return response.data;
  },

  async getStatistics(): Promise<MovieStatistics> {
    const response = await api.get<MovieStatistics>('/movies/statistics');
    return response.data;
  },
};

/**
 * Busca a lista de gêneros disponíveis na API.
 */
export const getGenres = async (): Promise<GenreOption[]> => {
  const response = await api.get<GenreOption[]>('/movies/genres');
  return response.data;
};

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

export type UpdateMovieRequest = CreateMovieRequest;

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

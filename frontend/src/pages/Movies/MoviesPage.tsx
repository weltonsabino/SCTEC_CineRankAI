import { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import type { Movie } from '../../types/movie';
import { movieService } from '../../services/movieService';
import MovieList from '../../components/MovieList/MovieList';
import LoadingSpinner from '../../components/LoadingSpinner/LoadingSpinner';
import Alert from '../../components/Alert/Alert';
import styles from './Movies.module.css';

interface LocationState {
  success?: string;
}

/**
 * Página de listagem de filmes cadastrados.
 */
export default function MoviesPage() {
  const location = useLocation();
  const locationState = location.state as LocationState | null;

  const [movies, setMovies] = useState<Movie[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [successMsg, setSuccessMsg] = useState<string | null>(
    locationState?.success ?? null
  );

  async function loadMovies() {
    try {
      setLoading(true);
      setError(null);
      const data = await movieService.findAll();
      setMovies(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao carregar filmes.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void loadMovies();
  }, []);

  async function handleDelete(id: number) {
    try {
      setError(null);
      setSuccessMsg(null);
      await movieService.remove(id);
      setSuccessMsg('Filme removido com sucesso.');
      setMovies((prev) => prev.filter((m) => m.id !== id));
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao remover filme.');
    }
  }

  return (
    <main className={styles.page}>
      <div className={styles.header}>
        <h1 className={styles.title}>Meus Filmes</h1>
        <Link to="/movies/new" className={styles.addBtn}>
          + Cadastrar Filme
        </Link>
      </div>

      {successMsg && <Alert type="success" message={successMsg} />}
      {error && <Alert type="error" message={error} />}

      {loading ? (
        <LoadingSpinner />
      ) : (
        <MovieList movies={movies} onDelete={handleDelete} />
      )}
    </main>
  );
}

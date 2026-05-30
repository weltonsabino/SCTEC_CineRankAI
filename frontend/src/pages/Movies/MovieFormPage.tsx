import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import type { CreateMovieRequest } from '../../types/movie';
import { movieService } from '../../services/movieService';
import MovieForm from '../../components/MovieForm/MovieForm';
import Alert from '../../components/Alert/Alert';
import styles from './Movies.module.css';

/**
 * Página de cadastro de novo filme.
 */
export default function MovieFormPage() {
  const navigate = useNavigate();
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(data: CreateMovieRequest) {
    try {
      setIsLoading(true);
      setError(null);
      await movieService.create(data);
      navigate('/movies', { state: { success: 'Filme cadastrado com sucesso.' } });
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao cadastrar filme.');
    } finally {
      setIsLoading(false);
    }
  }

  return (
    <main className={styles.page}>
      <div className={styles.header}>
        <h1 className={styles.title}>Cadastrar Filme</h1>
      </div>

      {error && <Alert type="error" message={error} />}

      <MovieForm onSubmit={handleSubmit} isLoading={isLoading} />
    </main>
  );
}

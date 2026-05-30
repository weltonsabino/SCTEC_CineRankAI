import { useEffect, useState } from 'react';
import type { MovieStatistics } from '../../types/movie';
import { movieService } from '../../services/movieService';
import StatisticsPanel from '../../components/StatisticsPanel/StatisticsPanel';
import LoadingSpinner from '../../components/LoadingSpinner/LoadingSpinner';
import Alert from '../../components/Alert/Alert';
import styles from './Statistics.module.css';

/**
 * Página de estatísticas gerais dos filmes avaliados.
 */
export default function StatisticsPage() {
  const [statistics, setStatistics] = useState<MovieStatistics | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    async function load() {
      try {
        const data = await movieService.getStatistics();
        setStatistics(data);
      } catch (err) {
        setError(err instanceof Error ? err.message : 'Erro ao carregar estatísticas.');
      } finally {
        setLoading(false);
      }
    }
    void load();
  }, []);

  return (
    <main className={styles.page}>
      <h1 className={styles.title}>📊 Estatísticas</h1>
      <p className={styles.subtitle}>Visão geral do seu acervo de filmes avaliados.</p>

      {error && <Alert type="error" message={error} />}

      {loading ? (
        <LoadingSpinner />
      ) : statistics ? (
        <StatisticsPanel statistics={statistics} />
      ) : null}
    </main>
  );
}

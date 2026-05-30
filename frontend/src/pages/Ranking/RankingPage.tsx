import { useEffect, useState } from 'react';
import type { MovieRankingItem } from '../../types/movie';
import { movieService } from '../../services/movieService';
import RankingList from '../../components/RankingList/RankingList';
import LoadingSpinner from '../../components/LoadingSpinner/LoadingSpinner';
import Alert from '../../components/Alert/Alert';
import styles from './Ranking.module.css';

/**
 * Página de ranking dos filmes mais bem avaliados.
 */
export default function RankingPage() {
  const [items, setItems] = useState<MovieRankingItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    async function load() {
      try {
        const data = await movieService.getRanking();
        setItems(data);
      } catch (err) {
        setError(err instanceof Error ? err.message : 'Erro ao carregar ranking.');
      } finally {
        setLoading(false);
      }
    }
    void load();
  }, []);

  return (
    <main className={styles.page}>
      <h1 className={styles.title}>🏆 Ranking</h1>
      <p className={styles.subtitle}>Filmes ordenados por nota decrescente.</p>

      {error && <Alert type="error" message={error} />}

      {loading ? <LoadingSpinner /> : <RankingList items={items} />}
    </main>
  );
}

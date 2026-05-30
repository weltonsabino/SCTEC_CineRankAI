import type { MovieStatistics } from '../../types/movie';
import styles from './StatisticsPanel.module.css';

interface StatisticsPanelProps {
  statistics: MovieStatistics;
}

/**
 * Painel de estatísticas gerais dos filmes avaliados.
 */
export default function StatisticsPanel({ statistics }: StatisticsPanelProps) {
  if (statistics.totalMovies === 0) {
    return <p className={styles.empty}>Nenhuma estatística disponível ainda.</p>;
  }

  return (
    <div className={styles.panel}>
      <div className={styles.cards}>
        <div className={styles.card}>
          <span className={styles.cardLabel}>Total de Filmes</span>
          <span className={styles.cardValue}>{statistics.totalMovies}</span>
        </div>
        <div className={styles.card}>
          <span className={styles.cardLabel}>Média Geral</span>
          <span className={styles.cardValue}>{statistics.averageRating.toFixed(2)}</span>
        </div>
        {statistics.bestMovie && (
          <div className={`${styles.card} ${styles.best}`}>
            <span className={styles.cardLabel}>🏆 Melhor Filme</span>
            <span className={styles.cardTitle}>{statistics.bestMovie.title}</span>
            <span className={styles.cardRating}>{statistics.bestMovie.rating.toFixed(1)}</span>
          </div>
        )}
        {statistics.worstMovie && (
          <div className={`${styles.card} ${styles.worst}`}>
            <span className={styles.cardLabel}>📉 Pior Filme</span>
            <span className={styles.cardTitle}>{statistics.worstMovie.title}</span>
            <span className={styles.cardRating}>{statistics.worstMovie.rating.toFixed(1)}</span>
          </div>
        )}
      </div>

      {statistics.moviesByGenre.length > 0 && (
        <div className={styles.genres}>
          <h3 className={styles.genresTitle}>Filmes por Gênero</h3>
          <ul className={styles.genreList}>
            {statistics.moviesByGenre.map((g) => (
              <li key={g.genre} className={styles.genreItem}>
                <span className={styles.genreName}>{g.genre}</span>
                <span className={styles.genreCount}>{g.count}</span>
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}

import type { MovieRankingItem } from '../../types/movie';
import styles from './RankingList.module.css';

interface RankingListProps {
  items: MovieRankingItem[];
}

/**
 * Lista de filmes ordenados por ranking.
 */
export default function RankingList({ items }: RankingListProps) {
  if (items.length === 0) {
    return <p className={styles.empty}>Nenhum filme no ranking ainda.</p>;
  }

  return (
    <ol className={styles.list}>
      {items.map((item) => (
        <li key={item.id} className={styles.item}>
          <span className={styles.position}>#{item.position}</span>
          <div className={styles.info}>
            <h3 className={styles.title}>{item.title}</h3>
            <div className={styles.meta}>
              <span>{item.genres.join(', ')}</span>
              <span>·</span>
              <span>{item.director}</span>
              <span>·</span>
              <span>{item.releaseYear}</span>
            </div>
          </div>
          <span className={styles.rating}>{item.rating.toFixed(1)}</span>
        </li>
      ))}
    </ol>
  );
}

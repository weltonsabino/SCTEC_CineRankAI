import type { Movie } from '../../types/movie';
import styles from './MovieList.module.css';

interface MovieListProps {
  movies: Movie[];
  onDelete: (id: number) => void;
}

/**
 * Lista de filmes cadastrados com opção de remoção.
 */
export default function MovieList({ movies, onDelete }: MovieListProps) {
  if (movies.length === 0) {
    return (
      <p className={styles.empty}>Nenhum filme cadastrado ainda.</p>
    );
  }

  return (
    <ul className={styles.list}>
      {movies.map((movie) => (
        <li key={movie.id} className={styles.card}>
          <div className={styles.info}>
            <h3 className={styles.title}>{movie.title}</h3>
            <div className={styles.meta}>
              <span>{movie.genres.join(', ')}</span>
              <span>·</span>
              <span>{movie.director}</span>
              <span>·</span>
              <span>{movie.releaseYear}</span>
            </div>
            {movie.comment && (
              <p className={styles.comment}>{movie.comment}</p>
            )}
          </div>
          <div className={styles.actions}>
            <span className={styles.rating}>{movie.rating.toFixed(1)}</span>
            <button
              className={styles.deleteBtn}
              onClick={() => onDelete(movie.id)}
              aria-label={`Remover ${movie.title}`}
            >
              Remover
            </button>
          </div>
        </li>
      ))}
    </ul>
  );
}

import { Link } from 'react-router-dom';
import styles from './HomePage.module.css';

/**
 * Tela inicial com resumo do CineRank AI e navegação principal.
 */
export default function HomePage() {
  return (
    <main className={styles.page}>
      <div className={styles.hero}>
        <h1 className={styles.title}>🎬 CineRank AI</h1>
        <p className={styles.subtitle}>
          Registre os filmes que você assistiu, atribua notas e acompanhe
          seu ranking pessoal com estatísticas automáticas.
        </p>
      </div>

      <div className={styles.cards}>
        <Link to="/movies/new" className={styles.card}>
          <span className={styles.cardIcon}>➕</span>
          <h2 className={styles.cardTitle}>Cadastrar Filme</h2>
          <p className={styles.cardDesc}>Registre um novo filme com nota e comentário.</p>
        </Link>

        <Link to="/movies" className={styles.card}>
          <span className={styles.cardIcon}>🎞️</span>
          <h2 className={styles.cardTitle}>Meus Filmes</h2>
          <p className={styles.cardDesc}>Veja todos os filmes que você avaliou.</p>
        </Link>

        <Link to="/ranking" className={styles.card}>
          <span className={styles.cardIcon}>🏆</span>
          <h2 className={styles.cardTitle}>Ranking</h2>
          <p className={styles.cardDesc}>Os filmes mais bem avaliados em ordem.</p>
        </Link>

        <Link to="/statistics" className={styles.card}>
          <span className={styles.cardIcon}>📊</span>
          <h2 className={styles.cardTitle}>Estatísticas</h2>
          <p className={styles.cardDesc}>Média geral, gêneros e destaques.</p>
        </Link>
      </div>
    </main>
  );
}

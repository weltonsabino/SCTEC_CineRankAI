import { NavLink } from 'react-router-dom';
import styles from './Navbar.module.css';

/**
 * Barra de navegação principal da aplicação.
 */
export default function Navbar() {
  return (
    <nav className={styles.navbar}>
      <div className={styles.inner}>
        <NavLink to="/" className={styles.brand}>
          🎬 CineRank AI
        </NavLink>
        <ul className={styles.nav}>
          <li>
            <NavLink
              to="/movies"
              className={({ isActive }) =>
                `${styles.navLink}${isActive ? ` ${styles.active}` : ''}`
              }
            >
              Filmes
            </NavLink>
          </li>
          <li>
            <NavLink
              to="/movies/new"
              className={({ isActive }) =>
                `${styles.navLink}${isActive ? ` ${styles.active}` : ''}`
              }
            >
              Cadastrar
            </NavLink>
          </li>
          <li>
            <NavLink
              to="/ranking"
              className={({ isActive }) =>
                `${styles.navLink}${isActive ? ` ${styles.active}` : ''}`
              }
            >
              Ranking
            </NavLink>
          </li>
          <li>
            <NavLink
              to="/statistics"
              className={({ isActive }) =>
                `${styles.navLink}${isActive ? ` ${styles.active}` : ''}`
              }
            >
              Estatísticas
            </NavLink>
          </li>
        </ul>
      </div>
    </nav>
  );
}

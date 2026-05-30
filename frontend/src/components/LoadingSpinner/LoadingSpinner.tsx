import styles from './LoadingSpinner.module.css';

/**
 * Indicador de carregamento.
 */
export default function LoadingSpinner() {
  return (
    <div className={styles.wrapper} aria-label="Carregando...">
      <div className={styles.spinner} />
    </div>
  );
}

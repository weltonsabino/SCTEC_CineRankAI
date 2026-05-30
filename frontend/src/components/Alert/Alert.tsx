import styles from './Alert.module.css';

interface AlertProps {
  type: 'success' | 'error';
  message: string;
}

/**
 * Componente de alerta para mensagens de sucesso e erro.
 */
export default function Alert({ type, message }: AlertProps) {
  return (
    <div className={`${styles.alert} ${styles[type]}`} role="alert">
      {message}
    </div>
  );
}

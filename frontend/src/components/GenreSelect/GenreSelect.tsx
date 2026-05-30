import { useEffect, useState } from 'react';
import type { GenreOption } from '../../types/movie';
import { getGenres } from '../../services/movieService';
import styles from './GenreSelect.module.css';

interface GenreSelectProps {
  selected: string[];
  onChange: (genres: string[]) => void;
  disabled?: boolean;
  error?: string;
}

/**
 * Componente multi-select de gêneros com chips.
 * Busca gêneros disponíveis da API e permite seleção múltipla.
 * Gêneros são exibidos em ordem alfabética por label.
 */
export default function GenreSelect({
  selected,
  onChange,
  disabled = false,
  error,
}: GenreSelectProps) {
  const [options, setOptions] = useState<GenreOption[]>([]);
  const [open, setOpen] = useState(false);

  useEffect(() => {
    getGenres()
      .then((data) => {
        const sorted = [...data].sort((a, b) => a.label.localeCompare(b.label, 'pt-BR'));
        setOptions(sorted);
      })
      .catch(() => setOptions([]));
  }, []);

  function toggle(value: string) {
    if (selected.includes(value)) {
      onChange(selected.filter((g) => g !== value));
    } else {
      onChange([...selected, value]);
    }
  }

  function remove(value: string) {
    onChange(selected.filter((g) => g !== value));
  }

  const selectedLabels = selected.map((val) => {
    const opt = options.find((o) => o.value === val);
    return { value: val, label: opt?.label ?? val };
  });

  return (
    <div className={styles.container} role="group" aria-labelledby="genre-select-label">
      <span id="genre-select-label" className={styles.srOnly}>
        Seleção de gêneros do filme
      </span>

      {selected.length > 0 && (
        <div className={styles.chips} aria-label="Gêneros selecionados">
          {selectedLabels.map((item) => (
            <span key={item.value} className={styles.chip}>
              {item.label}
              <button
                type="button"
                className={styles.chipRemove}
                onClick={() => remove(item.value)}
                disabled={disabled}
                aria-label={`Remover gênero ${item.label}`}
              >
                ×
              </button>
            </span>
          ))}
        </div>
      )}

      <div className={styles.dropdown}>
        <button
          type="button"
          className={styles.trigger}
          onClick={() => setOpen(!open)}
          disabled={disabled}
          aria-expanded={open}
          aria-haspopup="listbox"
          aria-label="Abrir lista de gêneros disponíveis"
        >
          {open ? 'Fechar gêneros ▲' : 'Selecionar gêneros ▼'}
        </button>

        {open && (
          <div
            role="listbox"
            aria-multiselectable="true"
            aria-label="Lista de gêneros disponíveis"
            style={{
              position: 'absolute',
              zIndex: 10,
              top: '100%',
              left: 0,
              right: 0,
              maxHeight: '200px',
              overflowY: 'auto',
              background: 'var(--color-surface-2)',
              border: '1px solid var(--color-border)',
              borderRadius: 'var(--radius)',
              marginTop: '0.25rem',
            }}
          >
            {options.map((opt) => (
              <label
                key={opt.value}
                role="option"
                aria-selected={selected.includes(opt.value)}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: '0.5rem',
                  padding: '0.4rem 0.75rem',
                  cursor: 'pointer',
                  fontSize: '0.9rem',
                }}
              >
                <input
                  type="checkbox"
                  checked={selected.includes(opt.value)}
                  onChange={() => toggle(opt.value)}
                  disabled={disabled}
                  aria-label={`Gênero ${opt.label}`}
                />
                {opt.label}
              </label>
            ))}
          </div>
        )}
      </div>

      {error && (
        <span role="alert" style={{ fontSize: '0.8rem', color: 'var(--color-error)' }}>
          {error}
        </span>
      )}
    </div>
  );
}

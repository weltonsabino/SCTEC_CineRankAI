import { useState } from 'react';
import type { CreateMovieRequest } from '../../types/movie';
import styles from './MovieForm.module.css';

interface FormErrors {
  title?: string;
  genre?: string;
  director?: string;
  releaseYear?: string;
  rating?: string;
}

interface MovieFormProps {
  onSubmit: (data: CreateMovieRequest) => Promise<void>;
  isLoading: boolean;
}

const CURRENT_YEAR = new Date().getFullYear();

/**
 * Formulário de cadastro de filme com validação frontend.
 */
export default function MovieForm({ onSubmit, isLoading }: MovieFormProps) {
  const [title, setTitle] = useState('');
  const [genre, setGenre] = useState('');
  const [director, setDirector] = useState('');
  const [releaseYear, setReleaseYear] = useState('');
  const [rating, setRating] = useState('');
  const [comment, setComment] = useState('');
  const [errors, setErrors] = useState<FormErrors>({});

  function validate(): boolean {
    const newErrors: FormErrors = {};

    if (!title.trim()) newErrors.title = 'Título é obrigatório.';
    if (!genre.trim()) newErrors.genre = 'Gênero é obrigatório.';
    if (!director.trim()) newErrors.director = 'Diretor é obrigatório.';

    const year = Number(releaseYear);
    if (!releaseYear.trim()) {
      newErrors.releaseYear = 'Ano de lançamento é obrigatório.';
    } else if (!Number.isInteger(year) || year < 1888 || year > CURRENT_YEAR) {
      newErrors.releaseYear = `Ano deve ser entre 1888 e ${CURRENT_YEAR}.`;
    }

    const ratingNum = Number(rating);
    if (rating === '') {
      newErrors.rating = 'Nota é obrigatória.';
    } else if (isNaN(ratingNum) || ratingNum < 0 || ratingNum > 10) {
      newErrors.rating = 'Nota deve ser entre 0 e 10.';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!validate()) return;

    await onSubmit({
      title: title.trim(),
      genre: genre.trim(),
      director: director.trim(),
      releaseYear: Number(releaseYear),
      rating: Number(rating),
      comment: comment.trim() || undefined,
    });
  }

  return (
    <form className={styles.form} onSubmit={handleSubmit} noValidate>
      <div className={styles.field}>
        <label htmlFor="title" className={styles.label}>Título *</label>
        <input
          id="title"
          type="text"
          className={`${styles.input}${errors.title ? ` ${styles.inputError}` : ''}`}
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          placeholder="Ex: Interestelar"
          disabled={isLoading}
        />
        {errors.title && <span className={styles.errorMsg}>{errors.title}</span>}
      </div>

      <div className={styles.field}>
        <label htmlFor="genre" className={styles.label}>Gênero *</label>
        <input
          id="genre"
          type="text"
          className={`${styles.input}${errors.genre ? ` ${styles.inputError}` : ''}`}
          value={genre}
          onChange={(e) => setGenre(e.target.value)}
          placeholder="Ex: Ficção Científica"
          disabled={isLoading}
        />
        {errors.genre && <span className={styles.errorMsg}>{errors.genre}</span>}
      </div>

      <div className={styles.field}>
        <label htmlFor="director" className={styles.label}>Diretor *</label>
        <input
          id="director"
          type="text"
          className={`${styles.input}${errors.director ? ` ${styles.inputError}` : ''}`}
          value={director}
          onChange={(e) => setDirector(e.target.value)}
          placeholder="Ex: Christopher Nolan"
          disabled={isLoading}
        />
        {errors.director && <span className={styles.errorMsg}>{errors.director}</span>}
      </div>

      <div className={styles.row}>
        <div className={styles.field}>
          <label htmlFor="releaseYear" className={styles.label}>Ano de Lançamento *</label>
          <input
            id="releaseYear"
            type="number"
            className={`${styles.input}${errors.releaseYear ? ` ${styles.inputError}` : ''}`}
            value={releaseYear}
            onChange={(e) => setReleaseYear(e.target.value)}
            placeholder="Ex: 2014"
            min={1888}
            max={CURRENT_YEAR}
            disabled={isLoading}
          />
          {errors.releaseYear && <span className={styles.errorMsg}>{errors.releaseYear}</span>}
        </div>

        <div className={styles.field}>
          <label htmlFor="rating" className={styles.label}>Nota (0–10) *</label>
          <input
            id="rating"
            type="number"
            className={`${styles.input}${errors.rating ? ` ${styles.inputError}` : ''}`}
            value={rating}
            onChange={(e) => setRating(e.target.value)}
            placeholder="Ex: 9.5"
            min={0}
            max={10}
            step={0.1}
            disabled={isLoading}
          />
          {errors.rating && <span className={styles.errorMsg}>{errors.rating}</span>}
        </div>
      </div>

      <div className={styles.field}>
        <label htmlFor="comment" className={styles.label}>Comentário (opcional)</label>
        <textarea
          id="comment"
          className={styles.textarea}
          value={comment}
          onChange={(e) => setComment(e.target.value)}
          placeholder="Sua opinião sobre o filme..."
          rows={3}
          disabled={isLoading}
        />
      </div>

      <button type="submit" className={styles.submitBtn} disabled={isLoading}>
        {isLoading ? 'Cadastrando...' : 'Cadastrar Filme'}
      </button>
    </form>
  );
}

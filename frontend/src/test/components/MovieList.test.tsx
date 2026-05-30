import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, it, expect, vi } from 'vitest';
import MovieList from '../../components/MovieList/MovieList';
import type { Movie } from '../../types/movie';

const mockMovies: Movie[] = [
  {
    id: 1,
    title: 'Interestelar',
    genre: 'Ficção Científica',
    director: 'Christopher Nolan',
    releaseYear: 2014,
    rating: 9.5,
    createdAt: '2026-01-01T00:00:00',
  },
];

describe('MovieList', () => {
  it('renders empty state when no movies', () => {
    render(<MovieList movies={[]} onDelete={vi.fn()} />);
    expect(screen.getByText('Nenhum filme cadastrado ainda.')).toBeInTheDocument();
  });

  it('renders movie title and rating', () => {
    render(<MovieList movies={mockMovies} onDelete={vi.fn()} />);
    expect(screen.getByText('Interestelar')).toBeInTheDocument();
    expect(screen.getByText('9.5')).toBeInTheDocument();
  });

  it('calls onDelete when remove button is clicked', async () => {
    const onDelete = vi.fn();
    render(<MovieList movies={mockMovies} onDelete={onDelete} />);
    await userEvent.click(screen.getByRole('button', { name: /remover interestelar/i }));
    expect(onDelete).toHaveBeenCalledWith(1);
  });
});

import { render, screen } from '@testing-library/react';
import { describe, it, expect } from 'vitest';
import RankingList from '../../components/RankingList/RankingList';
import type { MovieRankingItem } from '../../types/movie';

const mockItems: MovieRankingItem[] = [
  {
    position: 1,
    id: 1,
    title: 'Interestelar',
    genre: 'Ficção Científica',
    director: 'Christopher Nolan',
    releaseYear: 2014,
    rating: 9.5,
  },
];

describe('RankingList', () => {
  it('renders empty state when no items', () => {
    render(<RankingList items={[]} />);
    expect(screen.getByText('Nenhum filme no ranking ainda.')).toBeInTheDocument();
  });

  it('renders ranking item with position and rating', () => {
    render(<RankingList items={mockItems} />);
    expect(screen.getByText('Interestelar')).toBeInTheDocument();
    expect(screen.getByText('#1')).toBeInTheDocument();
    expect(screen.getByText('9.5')).toBeInTheDocument();
  });
});

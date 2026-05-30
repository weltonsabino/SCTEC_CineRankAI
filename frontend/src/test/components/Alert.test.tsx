import { render, screen } from '@testing-library/react';
import { describe, it, expect } from 'vitest';
import Alert from '../../components/Alert/Alert';

describe('Alert', () => {
  it('renders success message', () => {
    render(<Alert type="success" message="Operação realizada com sucesso." />);
    expect(screen.getByRole('alert')).toHaveTextContent('Operação realizada com sucesso.');
  });

  it('renders error message', () => {
    render(<Alert type="error" message="Erro ao processar." />);
    expect(screen.getByRole('alert')).toHaveTextContent('Erro ao processar.');
  });
});

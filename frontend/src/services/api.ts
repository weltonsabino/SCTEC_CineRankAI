import axios from 'axios';

/**
 * Instância configurada do Axios para consumo da API CineRank AI.
 * A URL base é lida da variável de ambiente VITE_API_BASE_URL.
 */
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

/**
 * Interceptor de resposta: extrai mensagem de erro amigável da API.
 * Nunca expõe stack trace ao usuário.
 */
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (axios.isAxiosError(error)) {
      const message =
        error.response?.data?.message ||
        error.response?.data?.error ||
        getDefaultMessage(error.response?.status);
      return Promise.reject(new Error(message));
    }
    return Promise.reject(new Error('Não foi possível conectar ao servidor.'));
  }
);

function getDefaultMessage(status?: number): string {
  switch (status) {
    case 400:
      return 'Dados inválidos. Verifique os campos e tente novamente.';
    case 404:
      return 'Recurso não encontrado.';
    case 409:
      return 'Filme já cadastrado com este título e ano.';
    case 422:
      return 'Operação não permitida. Verifique as regras de negócio.';
    case 500:
      return 'Erro interno do servidor. Tente novamente mais tarde.';
    default:
      return 'Não foi possível conectar ao servidor.';
  }
}

export default api;

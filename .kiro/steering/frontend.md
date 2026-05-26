---
inclusion: always
---

# Frontend — CineRank AI

Este documento define as diretrizes técnicas obrigatórias para o desenvolvimento do frontend do CineRank AI. Deve ser consultado sempre que o Kiro gerar ou modificar qualquer componente, página, serviço ou configuração do frontend.

---

## Stack Oficial

| Tecnologia | Versão | Finalidade |
|---|---|---|
| React | 18.x | Biblioteca para construção de interfaces com componentes funcionais e hooks |
| TypeScript | 5.x | Tipagem estática para segurança e manutenibilidade |
| Vite | 5.x | Build tool e dev server com hot reload rápido |
| Axios | 1.x | Cliente HTTP para consumo da API REST |
| CSS Modules | — | Estilização com escopo local por componente |

---

## Localização no Repositório

O frontend fica na pasta `frontend/` na raiz do repositório:

```
projeto-avaliativo-m12-ai-CineRankAI/
├── src/          ← Backend Java
├── frontend/     ← Frontend React/TypeScript
└── ...
```

---

## Estrutura de Pastas

```
frontend/
├── src/
│   ├── components/       ← Componentes reutilizáveis
│   │   ├── MovieForm/
│   │   ├── MovieList/
│   │   ├── Ranking/
│   │   └── Statistics/
│   ├── pages/            ← Páginas da aplicação
│   │   ├── Home/
│   │   ├── Movies/
│   │   ├── Ranking/
│   │   └── Statistics/
│   ├── services/         ← Integração com a API
│   │   └── api.ts
│   ├── types/            ← Tipos TypeScript
│   │   └── movie.ts
│   ├── App.tsx
│   └── main.tsx
├── .env
├── .env.example
├── index.html
├── package.json
├── tsconfig.json
└── vite.config.ts
```

---

## Configuração de Ambiente

A base URL da API é configurada via variável de ambiente:

```env
# frontend/.env
VITE_API_BASE_URL=http://localhost:8080
```

O arquivo `frontend/.env.example` deve sempre existir com as variáveis necessárias documentadas.

---

## Integração com a API

- Toda comunicação com o backend usa **Axios**
- A instância do Axios é configurada em `src/services/api.ts` com `baseURL` lida de `import.meta.env.VITE_API_BASE_URL`
- Nunca usar `fetch` diretamente — sempre usar a instância configurada do Axios
- Tratar erros de API com mensagens amigáveis ao usuário

```typescript
// src/services/api.ts
import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  headers: { 'Content-Type': 'application/json' },
});

export default api;
```

---

## Telas e Funcionalidades

| Tela | Rota | Funcionalidade |
|---|---|---|
| Home | `/` | Resumo do CineRank AI e navegação principal |
| Filmes | `/movies` | Lista de filmes cadastrados com opção de remover |
| Cadastrar | `/movies/new` | Formulário para registrar novo filme |
| Ranking | `/ranking` | Filmes ordenados por nota decrescente |
| Estatísticas | `/statistics` | Média geral, contagem por gênero, melhor e pior filme |

---

## Regras de Desenvolvimento

- Usar **componentes funcionais** com hooks — sem class components
- Tipagem TypeScript obrigatória — sem `any` sem justificativa
- Estilização via **CSS Modules** — sem CSS global exceto reset/base
- Separar lógica de negócio dos componentes visuais — usar hooks customizados quando necessário
- Exibir **mensagens de erro e sucesso** em todas as operações com a API
- Formulários devem ter **validação no frontend** antes de chamar a API
- Componentes devem ser **pequenos e com responsabilidade única**
- Nunca hardcodar a URL da API — sempre usar a variável de ambiente

---

## Comandos

```bash
cd frontend
npm install       # Instalar dependências
npm run dev       # Iniciar dev server (http://localhost:5173)
npm run build     # Gerar build de produção
npm run preview   # Visualizar build de produção localmente
```

---

## URLs Locais

| Recurso | URL |
|---|---|
| Frontend (dev) | `http://localhost:5173` |
| Backend (API) | `http://localhost:8080` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |

---

## CORS

O backend deve ter CORS configurado para aceitar requisições de `http://localhost:5173` em ambiente de desenvolvimento. Configurar via `@CrossOrigin` ou `WebMvcConfigurer` na camada `infrastructure/configuration`.

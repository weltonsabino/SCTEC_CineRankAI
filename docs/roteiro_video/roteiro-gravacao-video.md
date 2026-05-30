# Roteiro de Gravação — CineRank AI

## Visão Geral

| Campo | Valor |
|-------|-------|
| **Duração total estimada** | 9 minutos e 30 segundos |
| **Estratégia** | Fluxo contínuo: introdução → demo funcional → evidências técnicas → ciclos IA → encerramento |
| **Ordem** | Do mais visual (sistema funcionando) para o mais técnico (código, docs, CI/CD) |
| **Tom** | Profissional, direto, sem enrolação |

### Distribuição de Tempo

| Seção | Tempo |
|-------|-------|
| Introdução | 0:45 |
| Demonstração do Sistema (Frontend + Backend) | 2:00 |
| GitHub (repositório + Kanban + branches) | 1:00 |
| Documentação Técnica (Swagger + diagramas) | 1:00 |
| Testes e CI/CD | 1:15 |
| Prompts e Engenharia de Prompts | 0:45 |
| 3 Ciclos de IA + Análise Crítica | 2:00 |
| Refatoração Documentada | 0:30 |
| Encerramento | 0:15 |
| **TOTAL** | **~9:30** |

---

## Preparação Antes da Gravação

### Abas do Navegador (deixar abertas na ordem)

1. **Frontend** → `http://localhost:5173` (com 2-3 filmes já cadastrados)
2. **Swagger UI** → `http://localhost:8080/swagger-ui.html`
3. **GitHub Repositório** → `https://github.com/IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI`
4. **GitHub Kanban** → `https://github.com/orgs/IA-para-DEVs-SCTEC-T2/projects/19`
5. **GitHub Actions** → `https://github.com/IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI/actions`

### Terminais Prontos

- **Terminal 1** (raiz do projeto): pronto para `mvn test`
- **Terminal 2** (pasta `frontend/`): pronto para `npm run test` e `npm run lint`

### Aplicação Rodando

- Backend: `mvn spring-boot:run` (porta 8080) — **iniciar ANTES da gravação**
- Frontend: `npm run dev` (porta 5173) — **iniciar ANTES da gravação**

### IDE (Kiro/VS Code)

- Abrir o projeto na raiz
- Deixar visível a árvore de arquivos com `docs/`, `src/`, `frontend/`

### Dados Pré-cadastrados (via Swagger ou Frontend antes de gravar)

Cadastrar 3 filmes para a demo:

```json
{
  "title": "O Poderoso Chefão",
  "genres": ["DRAMA", "CRIME"],
  "director": "Francis Ford Coppola",
  "releaseYear": 1972,
  "rating": 9.5,
  "comment": "Um clássico absoluto do cinema."
}
```

```json
{
  "title": "Interestelar",
  "genres": ["SCI_FI", "DRAMA", "ADVENTURE"],
  "director": "Christopher Nolan",
  "releaseYear": 2014,
  "rating": 9.0,
  "comment": "Viagem épica pelo espaço-tempo."
}
```

```json
{
  "title": "Parasita",
  "genres": ["THRILLER", "DRAMA", "COMEDY"],
  "director": "Bong Joon-ho",
  "releaseYear": 2019,
  "rating": 8.5,
  "comment": "Crítica social brilhante."
}
```

---

## 1. Introdução (0:00 – 0:45)

### Tela: README.md aberto na IDE

**FALAR:**

> "Olá! Eu sou o Welton e este é o CineRank AI — meu projeto avaliativo da disciplina IA para Desenvolvedores."
>
> "O CineRank AI é uma aplicação fullstack para cadastro, avaliação e ranking de filmes. O backend é uma API REST em Java 21 com Spring Boot, seguindo Clean Architecture. O frontend é uma SPA em React com TypeScript."
>
> "O principal objetivo do projeto é demonstrar o uso estruturado de Inteligência Artificial em todas as etapas do desenvolvimento — desde o planejamento até o CI/CD — com rastreabilidade completa de prompts e análise crítica das respostas da IA."
>
> "A ferramenta de IA utilizada foi o Kiro, uma IDE com agente de código integrado baseado no Claude."

**MOSTRAR:** Scroll rápido pelo README mostrando badges, seção "Sobre o Projeto" e "Ferramentas de IA Utilizadas".

---

## 2. Demonstração do Sistema (0:45 – 2:45)

### 2.1 Frontend — Cadastro de Filme (0:45 – 1:30)

**Tela:** Navegador em `http://localhost:5173`

**FALAR:**

> "Vou demonstrar o sistema funcionando. Aqui temos o frontend em React."

**AÇÕES:**

1. Mostrar a **Home** (`/`) — navegação principal
2. Clicar em **"Cadastrar Filme"** → navegar para `/movies/new`
3. **FALAR:** "O formulário tem validação no frontend. Vou tentar submeter vazio para mostrar."
4. Clicar em "Cadastrar" sem preencher → mostrar mensagens de validação
5. Preencher o formulário:
   - Título: "Matrix"
   - Gêneros: clicar no multi-select → selecionar **ACTION** e **SCI_FI** (mostrar os chips)
   - Diretor: "Lana e Lilly Wachowski"
   - Ano: 1999
   - Nota: 9.0
   - Comentário: "Revolucionou o cinema de ficção científica"
6. **FALAR:** "Reparem no componente de gêneros — é um multi-select com chips visuais. Suporta de 1 a 5 gêneros de uma lista fixa de 27 opções validadas por enum no backend."
7. Clicar em "Cadastrar" → mostrar mensagem de sucesso

### 2.2 Frontend — Listagem, Ranking e Estatísticas (1:30 – 2:45)

**AÇÕES:**

1. Navegar para **Filmes** (`/movies`)
   - **FALAR:** "Aqui temos a lista de todos os filmes cadastrados. Cada filme mostra título, gêneros, diretor, ano e nota."
   - Mostrar os 4 filmes (3 pré-cadastrados + Matrix)

2. Navegar para **Ranking** (`/ranking`)
   - **FALAR:** "O ranking é gerado automaticamente, ordenado por nota decrescente. O Poderoso Chefão está em primeiro com 9.5."

3. Navegar para **Estatísticas** (`/statistics`)
   - **FALAR:** "As estatísticas mostram: total de filmes, média geral das notas, melhor e pior filme, e contagem por gênero. Como um filme pode ter múltiplos gêneros, a contagem usa flatMap — Drama aparece em 3 filmes porque 3 filmes possuem esse gênero."

---

## 3. Demonstração do GitHub (2:45 – 3:45)

### 3.1 Repositório e Branches (2:45 – 3:15)

**Tela:** Navegador na aba do GitHub (repositório)

**AÇÕES:**

1. Mostrar a **estrutura do repositório** (pastas `src/`, `frontend/`, `docs/`, `.github/`, `.kiro/`)
2. Clicar em **Branches** → mostrar a lista
   - **FALAR:** "O projeto segue GitFlow com 18 feature branches. Cada branch corresponde a uma task do Kanban. Exemplos: `feature/movie-management_task12`, `feature/frontend-web_task16`, `feature/refatorar-multiplos-generos_task27`."
3. Mostrar **histórico de commits** (aba Commits)
   - **FALAR:** "Todos os commits seguem Conventional Commits: feat, fix, refactor, docs, test, chore."

### 3.2 Kanban (3:15 – 3:45)

**Tela:** Navegador na aba do GitHub Projects (Kanban)

**AÇÕES:**

1. Mostrar o **board** com as colunas
   - **FALAR:** "O gerenciamento do projeto foi feito via GitHub Projects. As colunas são: Backlog, A Fazer, Em Andamento, Bloqueado, Em Revisão e Concluído."
2. Scroll rápido mostrando os cards nas colunas
   - **FALAR:** "Cada card é uma issue do GitHub vinculada a uma branch e um Pull Request. Isso garante rastreabilidade completa entre planejamento e código."

---

## 4. Documentação Técnica (3:45 – 4:45)

### 4.1 Swagger UI (3:45 – 4:15)

**Tela:** Navegador na aba do Swagger UI

**AÇÕES:**

1. Mostrar a lista de endpoints agrupados por tag "Movies"
   - **FALAR:** "Todos os endpoints estão documentados com Swagger/OpenAPI. Temos CRUD completo, ranking, estatísticas e listagem de gêneros."
2. Expandir `POST /movies` → mostrar o schema do request body
   - **FALAR:** "O request body mostra os campos obrigatórios, tipos e validações. Gêneros é um array de strings que aceita valores do enum Genre."
3. Expandir `GET /movies/ranking` → mostrar o response schema
   - **FALAR:** "O ranking retorna posição, título, gêneros, diretor, ano e nota."

### 4.2 Diagramas e Docs (4:15 – 4:45)

**Tela:** IDE com arquivos abertos

**AÇÕES:**

1. Abrir `docs/c4-model.md` → scroll rápido mostrando os diagramas Mermaid
   - **FALAR:** "A arquitetura está documentada com C4 Model — Context, Container e Component diagrams. Mostra a separação entre frontend React, API Spring Boot e banco H2."
2. Abrir `docs/database-diagram.md` → mostrar o diagrama ER
   - **FALAR:** "O diagrama de banco mostra as tabelas movies e movie_genres, com a relação 1:N via ElementCollection."
3. Abrir `docs/prd.md` → mostrar cabeçalho
   - **FALAR:** "O PRD documenta requisitos funcionais, não-funcionais, regras de negócio, personas e fluxos — tudo gerado e refinado com IA."

---

## 5. Testes e CI/CD (4:45 – 6:00)

### 5.1 Execução dos Testes Backend (4:45 – 5:15)

**Tela:** Terminal 1 (raiz do projeto)

**COMANDO:**
```bash
mvn test -q
```

**FALAR:**

> "Vou executar os testes do backend. São 41 testes — unitários com JUnit 5 e Mockito, e testes de controller com MockMvc."

**Esperar resultado e mostrar:**
> "41 testes, 0 falhas. Cobertura inclui: criação, listagem, ranking, estatísticas, remoção, validações e tratamento de exceções."

### 5.2 Execução dos Testes Frontend (5:15 – 5:30)

**Tela:** Terminal 2 (pasta `frontend/`)

**COMANDO:**
```bash
npm run test -- --run
```

**FALAR:**

> "No frontend, temos testes com Vitest e Testing Library para os componentes Alert, MovieList e RankingList."

### 5.3 Lint e Checkstyle (5:30 – 5:45)

**Tela:** Terminal 2 (pasta `frontend/`)

**COMANDO:**
```bash
npm run lint
```

**FALAR:**

> "O ESLint valida o código TypeScript do frontend."

**Tela:** Terminal 1 (raiz)

**COMANDO:**
```bash
mvn checkstyle:check -q
```

**FALAR:**

> "E o Checkstyle valida o estilo do código Java — 0 violações. O Checkstyle está configurado com regras baseadas no Google Java Style Guide, com limite de 120 caracteres por linha."

### 5.4 Pipeline CI/CD (5:45 – 6:00)

**Tela:** Navegador na aba GitHub Actions

**AÇÕES:**

1. Mostrar a lista de execuções do pipeline
   - **FALAR:** "O pipeline CI/CD roda no GitHub Actions a cada Pull Request. Tem dois jobs: backend com Java 21 e Maven, e frontend com Node.js e Vite."
2. Clicar em uma execução recente com ✅ → mostrar os jobs
   - **FALAR:** "O job do backend faz: checkout, configura Java 21, compila, roda Checkstyle, executa testes e gera o JAR. O job do frontend faz: npm ci, lint, testes e build de produção."

---

## 6. Prompts e Engenharia de Prompts (6:00 – 6:45)

### Tela: IDE com pasta `docs/prompts/`

**AÇÕES:**

1. Mostrar a lista de arquivos na pasta `docs/prompts/`
   - **FALAR:** "Todos os prompts utilizados durante o desenvolvimento são registrados automaticamente nesta pasta. São mais de 30 prompts rastreados com timestamp, autor e conteúdo integral."
2. Abrir um prompt exemplo: `2026-05-28_14-06-00_welton.md`
   - **FALAR:** "Cada arquivo contém: resumo do prompt, responsável, data/hora e o prompt original completo. Isso garante rastreabilidade total do uso de IA no projeto."
3. Scroll rápido mostrando o conteúdo do prompt (é o prompt de implementação do Movie Management)
   - **FALAR:** "Este prompt, por exemplo, foi usado para implementar o CRUD de filmes. Reparem na estrutura: persona técnica definida, contexto do projeto, referência à issue, regras arquiteturais e resultado esperado."

---

## 7. Os 3 Ciclos de IA + Análise Crítica (6:45 – 8:45)

### 7.1 Ciclo 01 — Zero-Shot (6:45 – 7:15)

**Tela:** IDE → abrir `docs/requisito3ciclos/ciclo-01-zero-shot-generos.md`

**FALAR:**

> "O requisito de 3 ciclos de IA foi aplicado na feature de múltiplos gêneros por filme."
>
> "No Ciclo 01, usei Zero-Shot — um prompt simples de 5 linhas: 'Permita cadastrar múltiplos gêneros em um filme'. Sem exemplos, sem critérios técnicos."

**MOSTRAR:** Scroll até a seção "Prompt Utilizado" — mostrar as 5 linhas do prompt.

**FALAR:**

> "O resultado foi funcional mas simplista: List de String sem validação, input de texto com vírgula no frontend, sem padronização. Precisou de 3 iterações de correção — Checkstyle e testes falhando."

**MOSTRAR:** Scroll até "Avaliação Crítica" — mostrar a tabela de problemas.

### 7.2 Ciclo 02 — Few-Shot (7:15 – 7:55)

**Tela:** IDE → abrir `docs/requisito3ciclos/ciclo-02-few-shot-generos.md`

**FALAR:**

> "No Ciclo 02, usei Few-Shot Prompting — prompt estruturado com exemplos JSON de antes e depois, checklist técnico de 12 itens, 4 regras de validação e referência à issue do GitHub."

**MOSTRAR:** Scroll até "Tipo de Prompt" → mostrar a tabela comparativa Zero-Shot vs Few-Shot.

**FALAR:**

> "O resultado foi muito superior: enum Genre com 27 valores, validação completa, deduplicação automática, componente multi-select com chips no frontend e endpoint dedicado para listar gêneros."
>
> "Porém, houve um problema: a IA sobrescreveu o arquivo movieService.ts, apagando todo o código existente. Isso demonstra que revisão humana é essencial."

**MOSTRAR:** Scroll até "Problemas Encontrados" — mostrar o problema do movieService.

### 7.3 Ciclo 03 — Refinamento (7:55 – 8:20)

**Tela:** IDE → abrir `docs/requisito3ciclos/ciclo-03-refinamento-final-generos.md`

**FALAR:**

> "No Ciclo 03, apliquei refinamento dirigido — melhorias cirúrgicas: limite máximo de 5 gêneros, teste para InvalidGenreException, ARIA labels para acessibilidade, ordenação alfabética e atualização de documentação."
>
> "Resultado: execução limpa em uma única passada, zero problemas, 41 testes passando."

**MOSTRAR:** Scroll até a tabela comparativa dos 3 ciclos.

### 7.4 Análise Consolidada (8:20 – 8:45)

**Tela:** IDE → abrir `docs/requisito3ciclos/analise-final-3-ciclos.md`

**FALAR:**

> "A análise consolidada mostra a evolução mensurável: iterações de correção caíram de 3 para 0, problemas de build de 2 para 0, e a qualidade subiu de funcional para polida."
>
> "A conclusão principal: a qualidade do output da IA é diretamente proporcional à qualidade do input. Prompts vagos geram soluções frágeis; prompts estruturados geram soluções profissionais."

**MOSTRAR:** Scroll até o diagrama de evolução ASCII dos 3 ciclos.

---

## 8. Refatoração Documentada (8:45 – 9:15)

**Tela:** IDE → abrir `docs/refatoracoes/refatoracao-checkstyle-ci-cd.md`

**FALAR:**

> "O projeto tem duas refatorações documentadas. Esta é a correção de 17 violações do Checkstyle que bloqueavam o pipeline CI/CD."
>
> "O problema: linhas acima de 120 caracteres e uma regra conflitante no checkstyle.xml. A IA ajudou a identificar que InterfaceMemberImpliedModifier conflitava com RedundantModifier — uma contradição irresolvível no código."
>
> "A solução: remover a regra conflitante e quebrar anotações longas em múltiplas linhas. Resultado: 0 violações, pipeline passando."

**MOSTRAR:** Scroll rápido mostrando "Estado Anterior" e "Resultado Após a Refatoração".

---

## 9. Encerramento (9:15 – 9:30)

**Tela:** README.md na IDE

**FALAR:**

> "Para concluir: o CineRank AI demonstra o uso de IA em todas as etapas do desenvolvimento — planejamento, arquitetura, código, testes, documentação e CI/CD."
>
> "Os principais aprendizados foram: engenharia de prompts faz diferença mensurável na qualidade do código gerado; a IA é uma ferramenta poderosa mas não substitui o julgamento humano; e o refinamento iterativo é o caminho para soluções profissionais."
>
> "Obrigado pela atenção."

---

## Checklist Final Antes de Publicar o Vídeo

- [ ] Duração total ≤ 10 minutos
- [ ] Áudio claro e sem ruídos
- [ ] Resolução mínima 720p (preferencialmente 1080p)
- [ ] Vídeo publicado no YouTube como **não listado**
- [ ] Link do vídeo adicionado no README.md (seção "Vídeo de Demonstração")
- [ ] README.md atualizado e commitado antes de publicar
- [ ] Todas as seções do roteiro foram cobertas
- [ ] Sistema funcionando durante toda a gravação (backend + frontend)
- [ ] Dados pré-cadastrados visíveis nas demos
- [ ] Pipeline CI/CD com execução recente com ✅ no GitHub Actions

### Cobertura dos Critérios Avaliativos

- [ ] Demonstração funcional do sistema (frontend + backend)
- [ ] Arquitetura Clean Architecture + Hexagonal evidenciada
- [ ] Testes automatizados executados (backend 41 + frontend 3)
- [ ] Pipeline CI/CD demonstrado (GitHub Actions)
- [ ] Documentação técnica mostrada (Swagger, C4, DB diagram, PRD)
- [ ] Rastreabilidade de prompts evidenciada (docs/prompts/)
- [ ] 3 ciclos de IA documentados e explicados (Zero-Shot, Few-Shot, Refinamento)
- [ ] Análise crítica da IA demonstrada (problemas identificados, limitações)
- [ ] Refatoração documentada com suporte de IA
- [ ] Engenharia de prompts com evolução mensurável
- [ ] GitFlow com branches, commits convencionais e PRs
- [ ] Kanban do GitHub Projects mostrado
- [ ] Uso de IA evidenciado em todas as etapas
- [ ] Caso de saída incorreta da IA documentado (movieService sobrescrito)

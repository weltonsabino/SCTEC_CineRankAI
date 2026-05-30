# Análise Consolidada — 3 Ciclos de Desenvolvimento Assistido por IA

## Informações do Documento

| Campo | Valor |
|-------|-------|
| **Projeto** | CineRank AI — API REST para cadastro, avaliação e ranking de filmes |
| **Repositório** | IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI |
| **Issue de referência** | [TECH] Refatorar campo genero para suportar multiplos generos por filme #27 |
| **Feature analisada** | Sistema de múltiplos gêneros por filme |
| **Stack** | Java 21, Spring Boot, React 18, TypeScript 5, H2, JPA/Hibernate |
| **Arquitetura** | Clean Architecture + Hexagonal Architecture |
| **Ciclos documentados** | 3 (Zero-Shot → Few-Shot → Refinamento Dirigido) |
| **Período de execução** | Maio/2026 |

---

## 1. Resumo Executivo

Este documento consolida a análise dos 3 ciclos completos de desenvolvimento assistido por IA aplicados à feature de gêneros do projeto CineRank AI. A progressão demonstra de forma mensurável como a **engenharia de prompts** impacta diretamente a qualidade, robustez e completude do código gerado por IA.

### Síntese da Evolução

| Ciclo | Técnica | Qualidade | Problemas | Iterações |
|-------|---------|-----------|-----------|-----------|
| 01 | Zero-Shot | Funcional, simplista | 3 (checkstyle + teste + iterações) | 3+ |
| 02 | Few-Shot | Profissional, robusto | 1 (movieService sobrescrito) | 2 |
| 03 | Refinamento Dirigido | Polido, completo | 0 | 1 (execução limpa) |

### Conclusão Principal

A qualidade do output da IA é **diretamente proporcional** à qualidade do input (prompt). Prompts vagos produzem soluções funcionais mas frágeis; prompts estruturados com exemplos, critérios e checklist produzem soluções profissionais; prompts de refinamento cirúrgico produzem polimento sem regressão.

---

## 2. Contexto do Projeto

### 2.1 Sobre o CineRank AI

O CineRank AI é uma API REST para cadastro, avaliação e ranking de filmes assistidos. Permite que usuários registrem filmes, atribuam notas (0–10), escrevam comentários e consultem rankings e estatísticas gerados automaticamente.

### 2.2 Stack Tecnológica

| Camada | Tecnologia |
|--------|-----------|
| Backend | Java 21, Spring Boot 3.x |
| Frontend | React 18, TypeScript 5, Vite 5 |
| Banco de dados | H2 Database (in-memory) |
| ORM | JPA/Hibernate |
| Documentação | Swagger/OpenAPI |
| Testes | JUnit 5, Mockito, MockMvc |
| CI/CD | GitHub Actions |
| Arquitetura | Clean Architecture + Hexagonal |

### 2.3 Feature Analisada: Sistema de Gêneros

**Estado inicial:** Campo `String genre` — valor único, texto livre, sem validação.

**Estado final (após 3 ciclos):** `List<Genre> genres` com enum de 27 valores, validação completa, deduplicação, limite máximo de 5, componente multi-select com ARIA, ordenação alfabética e documentação atualizada.

---

## 3. Detalhamento dos Ciclos

### 3.1 Ciclo 01 — Zero-Shot Prompting

#### Prompt Utilizado

```
Preciso ajustar o cadastro de filmes.
Hoje a aplicação permite informar apenas um gênero para cada filme, mas quero permitir mais de um gênero.
Exemplo: Um filme pode ser de ação e suspense ao mesmo tempo.
Altere a aplicação para permitir cadastrar múltiplos gêneros em um filme.
Atualize o que for necessário no backend e no frontend para isso funcionar.
```

#### Características do Prompt

- Instrução simples e direta (5 linhas)
- Sem exemplos de entrada/saída
- Sem critérios de aceitação
- Sem direcionamento arquitetural
- Delegação total à IA

#### Resultado Técnico

| Aspecto | Implementação |
|---------|--------------|
| Modelagem | `List<String> genres` — texto livre |
| Persistência | `@ElementCollection` com `List<String>` |
| Validação | Apenas `@NotEmpty` (lista não vazia) |
| Gêneros válidos | Qualquer string aceita |
| Duplicatas | Permitidas |
| Frontend | Input de texto com separação por vírgula |
| Endpoint de gêneros | Inexistente |
| Consistência | Nenhuma — case-sensitive |

#### Problemas Encontrados

| # | Problema | Impacto |
|---|----------|---------|
| 1 | Violação Checkstyle — linha com 159 caracteres | Build bloqueado |
| 2 | Teste `GlobalExceptionHandlerTest` falhando (400 vs 409) | 1 teste quebrado |
| 3 | Múltiplas iterações necessárias para completar migração | Processo lento |

#### Métricas

- **Iterações de correção:** 3+
- **Problemas de build:** 2 (checkstyle + teste)
- **Arquivos alterados:** 14+
- **Testes finais:** 40 passando (após correções)

---

### 3.2 Ciclo 02 — Few-Shot Prompting

#### Prompt Utilizado (resumo estrutural)

O prompt do Ciclo 02 incluiu:
- **Persona técnica** definida (engenheiro sênior em Java 21, Spring Boot, React, TypeScript)
- **Contexto do ciclo anterior** com problemas identificados
- **Exemplos JSON** de ANTES/DEPOIS (`{"genre": "ação"}` → `{"genres": ["ACTION","THRILLER"]}`)
- **Checklist técnico** com 12 itens obrigatórios
- **4 regras de validação** explícitas
- **Direcionamento arquitetural** (Clean Architecture, separação de responsabilidades)
- **Referência à issue #27** com lista de gêneros sugeridos
- **Requisitos de UX** (multi-select, chips, seleção intuitiva)
- **Requisitos de persistência** (H2/JPA/PostgreSQL compatível)
- **Requisitos de testes** (atualizar unitários, controller, serialização)

#### Características do Prompt

- Estruturado com exemplos concretos (Few-Shot)
- 50+ critérios técnicos explícitos
- Direcionamento backend e frontend separados
- Referência a issue do GitHub com lista de gêneros
- Contexto do ciclo anterior para orientar melhoria

#### Resultado Técnico

| Aspecto | Implementação |
|---------|--------------|
| Modelagem | `Enum Genre` com 27 valores + `displayName` |
| Persistência | `@ElementCollection @Enumerated(STRING) List<Genre>` |
| Validação | Rejeita inválidos (400) + deduplicação automática |
| Gêneros válidos | 27 valores fixos do enum |
| Duplicatas | Removidas automaticamente (LinkedHashSet) |
| Frontend | Componente `GenreSelect` com chips e checkboxes |
| Endpoint de gêneros | `GET /movies/genres` com value + label |
| Consistência | Enum garante padronização absoluta |

#### Artefatos Criados

| Artefato | Descrição |
|----------|-----------|
| `Genre.java` | Enum com 27 gêneros padronizados + displayName |
| `InvalidGenreException.java` | Exceção customizada para gêneros inválidos (400) |
| `GenreResponse.java` | DTO com `value` (enum name) + `label` (displayName) |
| `GenreSelect.tsx` | Componente multi-select com chips visuais |
| `GenreSelect.module.css` | Estilos do componente |

#### Problemas Encontrados

| # | Problema | Impacto |
|---|----------|---------|
| 1 | `movieService.ts` sobrescrito — apenas `getGenres` mantido | Frontend completamente quebrado |

**Causa:** O subagent não leu o conteúdo existente do arquivo antes de reescrevê-lo.
**Correção:** Reescrita manual restaurando o objeto `movieService` completo.

#### Métricas

- **Iterações de correção:** 2
- **Problemas de build:** 1 (movieService sobrescrito)
- **Arquivos criados:** 5
- **Arquivos alterados:** 17+
- **Testes finais:** 40 passando
- **Checkstyle:** 0 violações
- **TypeScript:** 0 erros

---

### 3.3 Ciclo 03 — Refinamento Dirigido

#### Prompt Utilizado (abordagem)

Prompt focado em refinamentos cirúrgicos que endereçam limitações específicas identificadas no Ciclo 02:
1. Limite máximo de gêneros (`@Size(max = 5)`)
2. Teste específico para `InvalidGenreException`
3. ARIA labels no componente `GenreSelect`
4. Ordenação alfabética dos gêneros no frontend
5. Atualização de documentação (`database-diagram.md`, `prd.md`)

#### Características do Prompt

- Direcionamento cirúrgico — melhorias pontuais e específicas
- Sem reescrita de código funcional
- Foco em hardening, acessibilidade e consistência documental
- Referência explícita às limitações do ciclo anterior

#### Resultado Técnico

| Aspecto | Implementação |
|---------|--------------|
| Limite de gêneros | `@Size(max = 5)` nos DTOs de request |
| Novo teste | `deveRetornar400QuandoGeneroInvalido` — validação completa |
| Acessibilidade | 12+ atributos ARIA no `GenreSelect` |
| Ordenação | `localeCompare('pt-BR')` por label |
| Documentação | `database-diagram.md` e `prd.md` atualizados |

#### Atributos ARIA Adicionados

| Elemento | Atributo | Valor |
|----------|----------|-------|
| Container | `role="group"` | Agrupa elementos do seletor |
| Container | `aria-labelledby` | Referencia label oculto |
| Chips container | `aria-label` | "Gêneros selecionados" |
| Botão remover | `aria-label` | "Remover gênero {label}" |
| Botão trigger | `aria-expanded` | Estado aberto/fechado |
| Botão trigger | `aria-haspopup="listbox"` | Indica popup de lista |
| Listbox | `aria-label` | "Lista de gêneros disponíveis" |
| Options | `role="option"` | Identifica cada opção |
| Options | `aria-selected` | Estado de seleção |
| Erro | `role="alert"` | Anuncia erro para leitores de tela |

#### Problemas Encontrados

**Nenhum.** Execução limpa em uma única passada.

#### Métricas

- **Iterações de correção:** 0
- **Problemas de build:** 0
- **Testes finais:** 41 passando (+1 novo)
- **Checkstyle:** 0 violações
- **TypeScript:** 0 erros

---

## 4. Análise Comparativa

### 4.1 Evolução da Qualidade Técnica

| Dimensão | Ciclo 01 (Zero-Shot) | Ciclo 02 (Few-Shot) | Ciclo 03 (Refinamento) |
|----------|---------------------|---------------------|------------------------|
| **Modelagem de domínio** | `List<String>` — texto livre | `Enum Genre` (27 valores) | `Enum Genre` + `@Size(max=5)` |
| **Validação backend** | `@NotEmpty` apenas | Rejeita inválidos + dedup | + limite máximo 5 gêneros |
| **Consistência de dados** | Nenhuma (case-sensitive) | Enum garante padronização | Idem + documentação alinhada |
| **Tratamento de duplicatas** | Permitidas | Removidas (LinkedHashSet) | Idem |
| **Frontend UX** | Input texto + vírgula | Multi-select com chips | + ordenação alfabética pt-BR |
| **Acessibilidade** | Nenhuma | `aria-label` básico | ARIA completo (12+ atributos) |
| **Endpoint de gêneros** | Inexistente | `GET /movies/genres` | Idem |
| **Limite de gêneros** | Sem limite | Sem limite | Máximo 5 por filme |
| **Testes** | 40 (migrados) | 40 (com enum) | 41 (+InvalidGenreException) |
| **Documentação** | Não atualizada | Ciclo doc criado | Docs globais atualizados |
| **Checkstyle** | 2 violações → 0 | 0 violações | 0 violações |
| **TypeScript** | 0 erros | 0 erros | 0 erros |

### 4.2 Evolução da Engenharia de Prompts

| Aspecto | Ciclo 01 | Ciclo 02 | Ciclo 03 |
|---------|----------|----------|----------|
| **Tamanho do prompt** | 5 linhas | 50+ critérios | Direcionamento cirúrgico |
| **Exemplos fornecidos** | Nenhum | JSON ANTES/DEPOIS | N/A (refinamento) |
| **Checklist técnico** | Nenhum | 12 itens obrigatórios | 5 melhorias específicas |
| **Validações especificadas** | Nenhuma | 4 regras explícitas | Limites e ARIA |
| **Arquitetura mencionada** | Não | Clean Architecture exigida | N/A (já implementada) |
| **Frontend UX** | "Atualize o frontend" | Multi-select, chips, seleção | Ordenação + acessibilidade |
| **Testes mencionados** | Não | Atualizar unitários e controller | Teste específico solicitado |
| **Referência a issue** | Não | Issue #27 com lista de gêneros | Limitações do Ciclo 02 |

### 4.3 Métricas de Eficiência

| Métrica | Ciclo 01 | Ciclo 02 | Ciclo 03 | Tendência |
|---------|----------|----------|----------|-----------|
| Iterações de correção | 3+ | 2 | 0 | ↓ Decrescente |
| Problemas de build | 2 | 1 | 0 | ↓ Decrescente |
| Qualidade da solução | Funcional | Profissional | Polida | ↑ Crescente |
| Cobertura de edge cases | Nenhuma | Parcial | Completa | ↑ Crescente |
| Documentação gerada | Nenhuma | Ciclo doc | Ciclo + docs globais | ↑ Crescente |
| Execução limpa (sem erros) | ❌ | ❌ | ✅ | ↑ Melhoria |

### 4.4 Impacto na Arquitetura

```
Ciclo 01: String genre → List<String> genres
          (mudança de tipo, sem mudança arquitetural)

Ciclo 02: List<String> → Enum Genre + InvalidGenreException + GenreResponse + GenreSelect
          (nova camada de validação, novo endpoint, novo componente)

Ciclo 03: @Size(max=5) + ARIA + ordenação + docs
          (hardening sem mudança estrutural)
```

---

## 5. Análise Crítica — Limitações da IA

### 5.1 Problemas Recorrentes Observados

| Problema | Ciclo | Causa Raiz |
|----------|-------|-----------|
| Linhas longas (Checkstyle) | 01 | IA não considera regras de formatação do projeto |
| Teste não atualizado | 01 | Escopo amplo → arquivos esquecidos |
| Múltiplas iterações | 01 | Prompt vago → decisões conservadoras |
| Arquivo sobrescrito | 02 | Subagent não leu conteúdo existente antes de reescrever |
| Documentação desatualizada | 02 | IA não atualiza docs automaticamente ao mudar código |

### 5.2 Padrões de Comportamento da IA

| Comportamento | Observação |
|---------------|-----------|
| **Decisões conservadoras sem direcionamento** | Sem exemplos, a IA escolhe `List<String>` (mais simples) em vez de enum (mais robusto) |
| **Escopo parcial em mudanças amplas** | Com 14+ arquivos para alterar, a IA pode esquecer alguns na primeira passada |
| **Foco na funcionalidade nova** | Ao criar código novo, pode sobrescrever código existente no mesmo arquivo |
| **Documentação como afterthought** | A IA não atualiza documentação global automaticamente ao mudar código |
| **Acessibilidade não emerge espontaneamente** | ARIA labels e keyboard navigation só aparecem quando explicitamente solicitados |
| **Limites de negócio não inferidos** | Regras como "máximo 5 gêneros" não são deduzidas sem instrução explícita |

### 5.3 O que a IA faz bem

| Capacidade | Evidência |
|-----------|-----------|
| **Migração completa de tipo** | Alterou 14+ arquivos consistentemente (domínio → persistência → API → frontend → testes) |
| **Criação de componentes visuais** | `GenreSelect` com chips, checkboxes e estilos profissionais |
| **Implementação de validação** | `InvalidGenreException` com mensagem descritiva e handler adequado |
| **Deduplicação lógica** | LinkedHashSet para remover duplicatas mantendo ordem |
| **Adaptação de estatísticas** | `flatMap` para contabilizar gêneros individualmente |
| **Seguir padrões quando demonstrados** | Com exemplos JSON, implementou exatamente o formato solicitado |

### 5.4 O que a IA não faz sem instrução explícita

- Não aplica regras de formatação do projeto (Checkstyle)
- Não verifica conteúdo existente antes de sobrescrever arquivos
- Não atualiza documentação global ao mudar código
- Não adiciona acessibilidade (ARIA) por padrão
- Não infere limites de negócio (máximo de gêneros)
- Não ordena dados para melhor UX
- Não cria testes para cenários de erro específicos

---

## 6. Lições Aprendidas

### 6.1 Sobre Engenharia de Prompts

| Lição | Evidência |
|-------|-----------|
| **Exemplos concretos direcionam a solução** | JSON ANTES/DEPOIS no Ciclo 02 → IA implementou enum em vez de string |
| **Checklist técnico previne esquecimentos** | 12 itens no Ciclo 02 → nenhuma camada esquecida |
| **Validações explícitas geram exceções customizadas** | "gênero inválido deve retornar erro" → `InvalidGenreException` |
| **Direcionamento de UX produz componentes superiores** | "multi-select com chips" → `GenreSelect` profissional |
| **Referência a issue fornece dados concretos** | Lista de 27 gêneros da issue → enum completo |
| **Prompts específicos = menos iterações** | Ciclo 01: 3+ iterações; Ciclo 02: 2; Ciclo 03: 0 |

### 6.2 Sobre Desenvolvimento Iterativo com IA

| Lição | Aplicação |
|-------|-----------|
| **Primeiro ciclo como baseline** | Zero-Shot revela o que a IA faz sem direcionamento — serve como ponto de comparação |
| **Segundo ciclo como salto qualitativo** | Few-Shot com exemplos e critérios produz o maior ganho de qualidade |
| **Terceiro ciclo como polimento** | Refinamento dirigido endereça limitações específicas sem regressão |
| **Documentação deve ser solicitada explicitamente** | A IA não atualiza docs globais automaticamente |
| **Revisão humana permanece essencial** | Identificação de arquivo sobrescrito, limites de negócio, acessibilidade |

### 6.3 Sobre Qualidade de Software

| Lição | Contexto |
|-------|---------|
| **Validação em camadas** | Bean Validation (formato) + Use Case (negócio) + Enum (tipo) |
| **Acessibilidade como requisito** | ARIA labels não são "nice to have" — são requisito profissional |
| **Documentação como código** | Docs desatualizados são piores que docs inexistentes |
| **Testes de cenários de erro** | Cobertura de happy path não é suficiente |
| **Limites de negócio previnem abuso** | `@Size(max=5)` é uma decisão de design, não apenas validação |

---

## 7. Evolução dos Artefatos

### 7.1 Arquivos Criados ao Longo dos 3 Ciclos

| Arquivo | Ciclo | Propósito |
|---------|-------|-----------|
| `domain/model/Genre.java` | 02 | Enum com 27 gêneros padronizados |
| `application/exception/InvalidGenreException.java` | 02 | Exceção para gêneros inválidos |
| `api/dto/response/GenreResponse.java` | 02 | DTO com value + label |
| `frontend/src/components/GenreSelect/GenreSelect.tsx` | 02 | Componente multi-select |
| `frontend/src/components/GenreSelect/GenreSelect.module.css` | 02 | Estilos do componente |

### 7.2 Endpoints da API — Estado Final

| Endpoint | Método | Descrição |
|----------|--------|-----------|
| `/movies` | POST | Cadastrar filme com `genres: ["ACTION", "DRAMA"]` |
| `/movies/{id}` | PUT | Atualizar filme com novos gêneros |
| `/movies` | GET | Listar filmes com `genres` array |
| `/movies/{id}` | GET | Buscar filme com `genres` array |
| `/movies/ranking` | GET | Ranking com `genres` array |
| `/movies/statistics` | GET | Estatísticas com contagem por gênero (flatMap) |
| `/movies/genres` | GET | **NOVO** — Lista de gêneros disponíveis (value + label) |

### 7.3 Validações — Estado Final

| Validação | Camada | Implementação |
|-----------|--------|--------------|
| Lista não vazia | DTO (Bean Validation) | `@NotEmpty` |
| Máximo 5 gêneros | DTO (Bean Validation) | `@Size(max = 5)` |
| Gênero inválido | Mapper/Service | `InvalidGenreException` → 400 |
| Deduplicação | Mapper | `LinkedHashSet` |
| Tipo seguro | Domínio | `Enum Genre` |

### 7.4 Documentação Atualizada

| Documento | Alteração | Ciclo |
|-----------|-----------|-------|
| `docs/database-diagram.md` | Tabela `movie_genres`, diagrama ER, validações | 03 |
| `docs/prd.md` | RN02 atualizada (enum com limites) | 03 |
| `docs/requisito3ciclos/ciclo-01-*.md` | Documento do Ciclo 01 | 01 |
| `docs/requisito3ciclos/ciclo-02-*.md` | Documento do Ciclo 02 | 02 |
| `docs/requisito3ciclos/ciclo-03-*.md` | Documento do Ciclo 03 | 03 |

---

## 8. Resultados de Validação — Estado Final

### 8.1 Backend

```
$ mvn compile
BUILD SUCCESS
  → 0 Checkstyle violations
  → Todas as classes compilam sem erros

$ mvn test
BUILD SUCCESS
  → Tests run: 41, Failures: 0, Errors: 0, Skipped: 0
  → Inclui teste para InvalidGenreException
```

### 8.2 Frontend

```
$ tsc --noEmit
exit code 0
  → 0 erros TypeScript
  → Componente GenreSelect com ARIA compila corretamente
```

### 8.3 Cobertura de Cenários

| Cenário | Testado | Ciclo |
|---------|---------|-------|
| Criar filme com gêneros válidos | ✅ | 01 |
| Criar filme sem gêneros (lista vazia) | ✅ | 02 |
| Criar filme com gênero inválido | ✅ | 03 |
| Estatísticas com múltiplos gêneros (flatMap) | ✅ | 02 |
| Buscar filme por ID com gêneros | ✅ | 01 |
| Atualizar gêneros de filme existente | ✅ | 02 |
| Ranking com gêneros múltiplos | ✅ | 01 |
| Exceção DuplicateMovie com novo formato | ✅ | 01 |

---

## 9. Limitações Remanescentes (Decisões Conscientes)

| Limitação | Justificativa para não resolver |
|-----------|-------------------------------|
| Enum rígido (requer deploy para novos gêneros) | Aceitável para escopo acadêmico; entidade Genre seria overengineering |
| `@ElementCollection` com delete-all + re-insert | Performance aceitável para volume esperado |
| Sem filtro por gênero na API (`GET /movies?genre=ACTION`) | Fora do escopo do requisito de 3 ciclos |
| Sem internacionalização | Projeto em português; i18n seria scope creep |
| Sem testes de integração end-to-end | Unitários e controller cobrem os cenários críticos |
| Frontend sem pré-seleção em edição | Formulário de update não implementado com pré-seleção |

Estas limitações foram **identificadas conscientemente** e documentadas como decisões de design, não como falhas. Em um contexto de produção, seriam endereçadas em sprints subsequentes.

---

## 10. Conexão com o Requisito Avaliativo

### 10.1 Requisito

> "O código foi gerado e refinado com suporte de IA, com ao menos 3 ciclos completos documentados."

### 10.2 Evidências de Conformidade

| Critério | Evidência | Status |
|----------|-----------|--------|
| Código gerado com IA | Todos os 3 ciclos usaram IA para gerar código | ✅ |
| Código refinado com IA | Ciclo 02 refinou Ciclo 01; Ciclo 03 refinou Ciclo 02 | ✅ |
| Ao menos 3 ciclos | 3 ciclos completos documentados | ✅ |
| Ciclos documentados | Documentos individuais + análise consolidada | ✅ |
| Evolução mensurável | Métricas quantitativas em cada ciclo | ✅ |
| Análise crítica | Limitações e problemas documentados honestamente | ✅ |
| Técnicas de prompt engineering | Zero-Shot → Few-Shot → Refinamento | ✅ |
| Rastreabilidade | Prompts registrados em `docs/prompts/` | ✅ |

### 10.3 Demonstração de Competências

| Competência | Como foi demonstrada |
|-------------|---------------------|
| **Engenharia de Prompts** | Progressão Zero-Shot → Few-Shot → Refinamento com resultados mensuráveis |
| **Análise Crítica de IA** | Identificação honesta de problemas, limitações e comportamentos da IA |
| **Desenvolvimento Iterativo** | 3 ciclos com melhoria progressiva e sem regressão |
| **Qualidade de Software** | Checkstyle, testes, ARIA, validação em camadas |
| **Documentação Técnica** | 4 documentos técnicos detalhados (3 ciclos + análise consolidada) |
| **Arquitetura Limpa** | Clean Architecture + Hexagonal mantidas em todos os ciclos |
| **Tomada de Decisão** | Limitações documentadas como decisões conscientes, não falhas |

---

## 11. Diagrama de Evolução

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    EVOLUÇÃO DOS 3 CICLOS                                │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  CICLO 01 (Zero-Shot)          CICLO 02 (Few-Shot)         CICLO 03    │
│  ─────────────────────         ──────────────────          ──────────  │
│                                                                         │
│  Prompt: 5 linhas              Prompt: 50+ critérios       Prompt:     │
│  Técnica: Zero-Shot            Técnica: Few-Shot           Refinamento │
│                                                                         │
│  ┌───────────────┐             ┌───────────────┐          ┌─────────┐ │
│  │ List<String>  │ ──────────► │ Enum Genre    │ ───────► │ + @Size │ │
│  │ Sem validação │             │ + Validação   │          │ + ARIA  │ │
│  │ Input texto   │             │ + GenreSelect │          │ + Sort  │ │
│  │ Sem endpoint  │             │ + GET /genres │          │ + Docs  │ │
│  └───────────────┘             └───────────────┘          └─────────┘ │
│                                                                         │
│  Problemas: 3                  Problemas: 1               Problemas: 0│
│  Iterações: 3+                 Iterações: 2               Iterações: 1│
│  Testes: 40                    Testes: 40                 Testes: 41  │
│                                                                         │
│  ◄──── FUNCIONAL ────►  ◄──── PROFISSIONAL ────►  ◄──── POLIDO ────► │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 12. Conclusões Finais

### 12.1 Sobre a Eficácia da IA no Desenvolvimento

A IA generativa é uma **ferramenta poderosa de produtividade**, mas não substitui o julgamento técnico humano. Os 3 ciclos demonstram que:

1. **A IA executa bem quando bem direcionada.** Com exemplos, critérios e checklist, produz código profissional em uma fração do tempo manual.

2. **A IA não infere requisitos não-funcionais.** Acessibilidade, limites de negócio, ordenação de UX e consistência documental precisam ser explicitamente solicitados.

3. **A revisão humana é insubstituível.** Identificar arquivo sobrescrito, definir limites de negócio e garantir consistência documental são responsabilidades do desenvolvedor.

4. **O refinamento iterativo é o caminho.** Nenhum prompt único produz solução perfeita. A progressão Zero-Shot → Few-Shot → Refinamento é um padrão eficaz e replicável.

### 12.2 Sobre Engenharia de Prompts

| Princípio | Aplicação Prática |
|-----------|------------------|
| **Seja específico** | "Multi-select com chips" > "Atualize o frontend" |
| **Forneça exemplos** | JSON ANTES/DEPOIS direciona a modelagem |
| **Use checklist** | Itens obrigatórios previnem esquecimentos |
| **Referencie contexto** | Issue #27 forneceu lista exata de gêneros |
| **Itere com foco** | Cada ciclo endereça limitações específicas do anterior |
| **Documente limitações** | Transparência sobre o que não foi resolvido e por quê |

### 12.3 Recomendações para Projetos Futuros

1. **Sempre começar com Zero-Shot** para entender o baseline da IA.
2. **Usar Few-Shot com exemplos concretos** para o salto qualitativo principal.
3. **Reservar ciclo de refinamento** para hardening, acessibilidade e documentação.
4. **Documentar problemas honestamente** — falhas da IA são aprendizado, não vergonha.
5. **Manter checklist técnico** como parte do prompt para mudanças amplas.
6. **Solicitar atualização de documentação explicitamente** — a IA não faz isso sozinha.

---

## 13. Referências

### Documentos dos Ciclos

- [`ciclo-01-zero-shot-generos.md`](./ciclo-01-zero-shot-generos.md) — Documentação completa do Ciclo 01
- [`ciclo-02-few-shot-generos.md`](./ciclo-02-few-shot-generos.md) — Documentação completa do Ciclo 02
- [`ciclo-03-refinamento-final-generos.md`](./ciclo-03-refinamento-final-generos.md) — Documentação completa do Ciclo 03

### Issue de Referência

- [TECH] Refatorar campo genero para suportar multiplos generos por filme #27
- https://github.com/IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI/issues/27

### Prompts Registrados

- `docs/prompts/2026-05-30_01-54-26_welton.md` — Prompt do Ciclo 02 (Few-Shot)
- Demais prompts em `docs/prompts/`

### Documentação Técnica Atualizada

- `docs/database-diagram.md` — Diagrama de banco com tabela `movie_genres`
- `docs/prd.md` — PRD com RN02 atualizada

---

*Documento gerado com apoio de IA — CineRank AI · Projeto Avaliativo · IA para Desenvolvedores · SCTEC 2026*

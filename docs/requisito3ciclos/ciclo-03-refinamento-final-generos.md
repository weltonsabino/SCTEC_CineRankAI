# Ciclo 03 — Refinamento Final — Gêneros

## Objetivo do Refinamento Final

### Contexto

Este é o terceiro e último ciclo de evolução do sistema de gêneros do CineRank AI. Após o Ciclo 01 (Zero-Shot) e o Ciclo 02 (Few-Shot), a funcionalidade de múltiplos gêneros já estava implementada com enum validado, deduplicação e componente visual. O Ciclo 03 foca em **polimento, consistência documental e hardening** — melhorias que elevam a solução de "funcional" para "profissional".

### Objetivo

Aplicar refinamentos cirúrgicos que endereçam as limitações identificadas no Ciclo 02:

1. **Limite máximo de gêneros** — prevenir abuso com `@Size(max = 5)`.
2. **Cobertura de testes** — teste específico para `InvalidGenreException`.
3. **Acessibilidade** — ARIA labels no componente `GenreSelect`.
4. **UX** — ordenação alfabética dos gêneros no frontend.
5. **Consistência documental** — atualizar documentação que ainda referenciava o modelo antigo.

---

## Análise Crítica do Ciclo 02

### Pontos Fortes Herdados

- Enum `Genre` com 27 valores padronizados.
- Validação backend completa (gênero inválido → 400, deduplicação automática).
- Componente `GenreSelect` com chips visuais e checkboxes.
- Endpoint `GET /movies/genres` para listar gêneros disponíveis.
- Persistência com `@ElementCollection @Enumerated(STRING)`.
- 40 testes passando.

### Limitações Identificadas no Ciclo 02

| # | Limitação | Impacto | Resolução no Ciclo 03 |
|---|-----------|---------|----------------------|
| 1 | Sem limite máximo de gêneros | Filme pode ter 27 gêneros — abuso possível | `@Size(max = 5)` nos DTOs |
| 2 | Sem teste para `InvalidGenreException` | Cobertura incompleta do handler | Novo teste adicionado |
| 3 | Gêneros não ordenados no frontend | UX inconsistente — ordem do enum | Ordenação alfabética por label |
| 4 | Sem ARIA labels adequados | Acessibilidade limitada | Atributos ARIA completos |
| 5 | Documentação desatualizada | `database-diagram.md` e `prd.md` referenciavam `String genre` | Atualização completa |

---

## Melhorias Aplicadas

### 3.1 — Validação `@Size(max = 5)` nos DTOs

**Arquivos alterados:**
- `CreateMovieRequest.java`
- `UpdateMovieRequest.java`

**Alteração:**
```java
@NotEmpty(message = "Pelo menos um gênero é obrigatório")
@Size(max = 5, message = "Um filme pode ter no máximo 5 gêneros")
private List<String> genres;
```

**Justificativa:** Um filme com mais de 5 gêneros perde significado semântico. O limite previne abuso e mantém a integridade dos dados. A validação é aplicada via Bean Validation antes de chegar ao use case.

---

### 3.2 — Teste para `InvalidGenreException`

**Arquivo alterado:** `GlobalExceptionHandlerTest.java`

**Novo teste:**
```java
@Test
@DisplayName("deve retornar 400 com mensagem descritiva quando gênero inválido")
void deveRetornar400QuandoGeneroInvalido()
```

**Validações do teste:**
- Status HTTP 400 Bad Request
- Campo `error` = "Bad Request"
- Campo `message` contém "Gênero inválido: INVALIDO"
- Campo `path` = "/movies"
- Campo `timestamp` presente

**Resultado:** Total de testes subiu de 40 para 41.

---

### 3.3 — Ordenação Alfabética dos Gêneros

**Arquivo alterado:** `GenreSelect.tsx`

**Alteração:**
```typescript
getGenres()
  .then((data) => {
    const sorted = [...data].sort((a, b) => a.label.localeCompare(b.label, 'pt-BR'));
    setOptions(sorted);
  })
```

**Justificativa:** Gêneros eram exibidos na ordem de declaração do enum (ACTION, ANIME, ANIMATION...). Com a ordenação por `label` usando locale `pt-BR`, o usuário vê: Ação, Animação, Anime, Aventura... — ordem natural e intuitiva.

---

### 3.4 — ARIA Labels para Acessibilidade

**Arquivo alterado:** `GenreSelect.tsx`, `GenreSelect.module.css`

**Atributos ARIA adicionados:**

| Elemento | Atributo | Valor |
|----------|----------|-------|
| Container | `role="group"` | Agrupa os elementos do seletor |
| Container | `aria-labelledby` | Referencia o label oculto |
| Label oculto | `id="genre-select-label"` | "Seleção de gêneros do filme" |
| Chips container | `aria-label` | "Gêneros selecionados" |
| Botão remover | `aria-label` | "Remover gênero {label}" |
| Botão trigger | `aria-expanded` | Estado aberto/fechado |
| Botão trigger | `aria-haspopup="listbox"` | Indica popup de lista |
| Botão trigger | `aria-label` | "Abrir lista de gêneros disponíveis" |
| Listbox | `aria-label` | "Lista de gêneros disponíveis" |
| Options | `role="option"` | Identifica cada opção |
| Options | `aria-selected` | Estado de seleção |
| Checkbox | `aria-label` | "Gênero {label}" |
| Erro | `role="alert"` | Anuncia erro para leitores de tela |

**CSS adicionado:** Classe `.srOnly` para label visualmente oculto mas acessível a leitores de tela.

---

## Atualizações de Documentação

### `docs/database-diagram.md`

| Seção | Alteração |
|-------|-----------|
| Entidades Principais | `genre String` → `genres List<Genre>` com tabela `movie_genres` |
| Detalhamento | Descrição do campo `genres` com enum, limites e validação |
| Obrigatoriedade | `genre Sim` → `genres Sim (mín. 1, máx. 5)` |
| Tamanhos e Limites | `genre VARCHAR 100` → `genres VARCHAR(50) tabela movie_genres` |
| Validações | `@NotBlank` → `@NotEmpty, @Size(max=5)` |
| Diagrama ER | Adicionada tabela `MOVIE_GENRES` com FK para `MOVIES` |
| Estrutura da Tabela | Removida coluna `genre`; adicionada seção `movie_genres` |
| Constraints | Adicionada FK `fk_movie_genres_movie` |

### `docs/prd.md`

| Seção | Alteração |
|-------|-----------|
| Regras de Negócio | RN02: `genre @NotBlank` → `genres` mín. 1, máx. 5 valores do enum `Genre` |

### `docs/c4-model.md`

O C4 Model não continha referências diretas ao campo `genre` no nível de detalhe que exigisse alteração. A documentação de componentes já era genérica o suficiente para acomodar a mudança.

---

## Resultados de Validação

### Backend

```
mvn compile → BUILD SUCCESS
  - 0 Checkstyle violations
  - Todas as classes compilam sem erros

mvn test → BUILD SUCCESS
  - Tests run: 41, Failures: 0, Errors: 0, Skipped: 0
  - Novo teste InvalidGenreException: PASSED
```

### Frontend

```
tsc --noEmit → exit code 0
  - 0 erros TypeScript
  - Componente GenreSelect compila corretamente com novos atributos ARIA
```

---

## Tabela Comparativa — Evolução dos 3 Ciclos

| Aspecto | Ciclo 01 (Zero-Shot) | Ciclo 02 (Few-Shot) | Ciclo 03 (Refinamento) |
|---------|---------------------|---------------------|------------------------|
| **Modelagem** | `List<String>` | `Enum Genre` (27 valores) | `Enum Genre` + `@Size(max=5)` |
| **Validação backend** | `@NotEmpty` apenas | Rejeita inválidos + dedup | + limite máximo 5 gêneros |
| **Consistência** | Nenhuma (case-sensitive) | Enum garante padronização | Idem + documentação alinhada |
| **Duplicatas** | Permitidas | Removidas (LinkedHashSet) | Idem |
| **Frontend UX** | Input texto + vírgula | Multi-select com chips | + ordenação alfabética |
| **Acessibilidade** | Nenhuma | `aria-label` no botão remover | ARIA completo (12+ atributos) |
| **Endpoint gêneros** | Inexistente | `GET /movies/genres` | Idem |
| **Limite de gêneros** | Sem limite | Sem limite | Máximo 5 por filme |
| **Testes** | 40 (migrados) | 40 (com enum) | 41 (+InvalidGenreException) |
| **Documentação** | Não atualizada | Ciclo 02 doc criado | Docs globais atualizados |
| **Checkstyle** | 0 violations | 0 violations | 0 violations |
| **TypeScript** | 0 errors | 0 errors | 0 errors |

---

## Avaliação Final

### O que este ciclo demonstra

1. **Maturidade técnica** — refinamentos cirúrgicos sem reescrever código funcional.
2. **Consistência documental** — documentação alinhada com a implementação real.
3. **Acessibilidade** — componente frontend com ARIA labels profissionais.
4. **Hardening** — validação de limites que previne abuso.
5. **Cobertura de testes** — cenário de erro específico coberto.

### Limitações que permanecem (decisão consciente)

| Limitação | Justificativa para não resolver |
|-----------|-------------------------------|
| Enum rígido (requer deploy para novos gêneros) | Aceitável para escopo acadêmico; entidade Genre seria overengineering |
| `@ElementCollection` com delete-all + re-insert | Performance aceitável para volume esperado; `@ManyToMany` adicionaria complexidade desnecessária |
| Sem filtro por gênero na API | Fora do escopo do requisito de 3 ciclos |
| Sem internacionalização | Projeto em português; i18n seria scope creep |

---

## Conclusões sobre Engenharia de Prompts

### Evolução observada

| Ciclo | Técnica | Resultado |
|-------|---------|-----------|
| 01 | Zero-Shot | Funcional mas simplista — `List<String>` sem validação |
| 02 | Few-Shot | Robusto — enum, validação, dedup, UX profissional |
| 03 | Refinamento dirigido | Polido — limites, acessibilidade, documentação |

### Lições aprendidas

1. **Zero-Shot** produz soluções que funcionam mas carecem de qualidade profissional. A IA toma decisões conservadoras (string livre) quando não há direcionamento.

2. **Few-Shot** com exemplos concretos e checklist técnico produz resultados significativamente superiores. A IA segue o padrão demonstrado nos exemplos.

3. **Refinamento iterativo** é essencial. Mesmo com Few-Shot, a solução precisa de polimento: limites de negócio, acessibilidade e consistência documental não emergem espontaneamente.

4. **Documentação deve acompanhar o código.** Sem atualização explícita, a documentação fica desalinhada — a IA não atualiza docs automaticamente ao mudar código.

5. **Prompts mais específicos = menos iterações de correção.** O Ciclo 01 precisou de 3+ iterações; o Ciclo 02 precisou de 2; o Ciclo 03 foi executado em uma única passada.

### Impacto mensurável da engenharia de prompts

| Métrica | Ciclo 01 | Ciclo 02 | Ciclo 03 |
|---------|----------|----------|----------|
| Iterações de correção | 3+ | 2 | 0 |
| Problemas de build | 2 (checkstyle + teste) | 1 (movieService sobrescrito) | 0 |
| Qualidade da solução | Funcional | Profissional | Polida |
| Cobertura de edge cases | Nenhuma | Parcial | Completa |
| Documentação gerada | Nenhuma | Ciclo doc | Ciclo doc + docs globais |

---

## Evidências

### Arquivos Alterados (Backend)

- `src/main/java/com/cinerankai/api/dto/request/CreateMovieRequest.java` — `@Size(max=5)`
- `src/main/java/com/cinerankai/api/dto/request/UpdateMovieRequest.java` — `@Size(max=5)`
- `src/test/java/com/cinerankai/api/exception/handler/GlobalExceptionHandlerTest.java` — novo teste

### Arquivos Alterados (Frontend)

- `frontend/src/components/GenreSelect/GenreSelect.tsx` — ARIA + ordenação
- `frontend/src/components/GenreSelect/GenreSelect.module.css` — classe `.srOnly`

### Documentação Atualizada

- `docs/database-diagram.md` — tabela `movie_genres`, diagrama ER, validações
- `docs/prd.md` — RN02 atualizada para refletir enum com limites

### Resultados de Validação

```
mvn compile → BUILD SUCCESS (0 checkstyle violations)
mvn test → Tests run: 41, Failures: 0, Errors: 0, Skipped: 0 → BUILD SUCCESS
tsc --noEmit → exit code 0 (0 erros TypeScript)
```

---

## Relação com o Projeto Avaliativo

Este documento encerra o ciclo de 3 iterações de engenharia de prompts aplicada ao desenvolvimento de software com IA:

- **Ciclo 01 (Zero-Shot)** — demonstra o baseline: prompt simples → solução funcional mas limitada.
- **Ciclo 02 (Few-Shot)** — demonstra o impacto de exemplos e critérios técnicos → solução profissional.
- **Ciclo 03 (Refinamento)** — demonstra maturidade: polimento, hardening e consistência → solução completa.

A progressão evidencia que **a qualidade do output da IA é diretamente proporcional à qualidade do input (prompt)**. Engenharia de prompts não é apenas "pedir melhor" — é fornecer contexto, exemplos, critérios de aceite e direcionamento arquitetural que permitem à IA produzir código de qualidade profissional.

---

*Documento gerado com apoio de IA — CineRank AI · Projeto Avaliativo · IA para Desenvolvedores*

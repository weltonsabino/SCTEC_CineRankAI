# Pipeline CI/CD — CineRank AI

> **Arquivo:** `.github/workflows/ci.yml`
> **Ferramenta:** GitHub Actions
> **Criado com suporte de IA:** Kiro (Claude)
> **Issue:** [#20 — [TECH] Configurar pipeline de CI/CD com GitHub Actions e suporte de IA](https://github.com/IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI/issues/20)

---

## Objetivo

Validar automaticamente a integridade do projeto CineRank AI a cada push ou pull request, garantindo que:

- o backend compila sem erros;
- todos os testes unitários e de controller passam;
- o artefato JAR é gerado com sucesso;
- o frontend (quando implementado) passa por lint, testes e build.

---

## Gatilhos

| Evento | Branches |
|---|---|
| `push` | `main`, `develop`, `feature/**`, `bugfix/**` |
| `pull_request` | `main`, `develop` |

---

## Jobs

### Job 1 — Backend (sempre executado)

| Step | Comando | Descrição |
|---|---|---|
| Checkout | `actions/checkout@v4` | Clona o repositório |
| Java 21 | `actions/setup-java@v4` (temurin) | Configura JDK 21 |
| Cache Maven | `actions/cache@v4` | Cache de `~/.m2` por hash do `pom.xml` |
| Compilar | `mvn clean compile` | Valida compilação sem erros |
| Testes | `mvn test` | Executa JUnit 5 + Mockito + MockMvc |
| Artefato | `mvn clean package -DskipTests` | Gera JAR de produção |
| Upload | `actions/upload-artifact@v4` | Publica relatório Surefire por 7 dias |

### Job 2 — Frontend (condicional)

Executado **somente se `frontend/package.json` existir**. Enquanto o frontend não estiver implementado, o step de verificação registra a ausência e os demais steps são ignorados — o pipeline não falha.

| Step | Condição | Descrição |
|---|---|---|
| Verificar frontend | sempre | Detecta presença de `frontend/package.json` |
| Node.js 20 | `exists == true` | Configura Node com cache npm |
| `npm ci` | `exists == true` | Instala dependências de forma determinística |
| Lint | `exists == true` | Executa `npm run lint` se o script existir |
| Testes | `exists == true` | Executa `npm run test` se o script existir |
| Build | `exists == true` | Executa `npm run build` com `VITE_API_BASE_URL` |

---

## Como validar localmente

### Backend

```bash
# Na raiz do projeto
mvn clean compile          # deve completar sem erros
mvn test                   # todos os testes devem passar
mvn clean package -DskipTests  # JAR gerado em target/
```

### Frontend (quando implementado)

```bash
cd frontend
npm ci
npm run lint    # se configurado
npm run test    # se configurado
npm run build
```

---

## Como a IA apoiou a criação do pipeline

1. **Geração inicial:** Kiro gerou a estrutura base do `ci.yml` com jobs separados para backend e frontend.
2. **Refinamento — frontend condicional:** A IA identificou que o frontend ainda não estava implementado e sugeriu o padrão de verificação com `$GITHUB_OUTPUT` para evitar falhas no pipeline.
3. **Refinamento — `pull_request` trigger:** O workflow original só tinha trigger em `push`. A IA adicionou `pull_request` para validar PRs antes do merge.
4. **Refinamento — upload de artefatos:** A IA sugeriu publicar o relatório Surefire como artefato para rastreabilidade dos testes no GitHub Actions.
5. **Decisão técnica — `--no-transfer-progress`:** Flag adicionada para reduzir ruído nos logs do CI sem impactar o build.

Todos os prompts utilizados estão registrados em [`docs/prompts/`](prompts/).

---

## Limitações atuais

| Limitação | Detalhe |
|---|---|
| Sem deploy | Pipeline valida apenas build e testes — sem deploy em cloud |
| Frontend pendente | Job frontend só ativa quando `frontend/package.json` existir |
| Sem cobertura de código | Relatório de cobertura (JaCoCo) não configurado nesta versão |
| Sem análise estática | SonarQube/Checkstyle não configurados nesta versão |

---

## Melhorias futuras

| # | Melhoria |
|---|---|
| 1 | Adicionar relatório de cobertura com JaCoCo |
| 2 | Configurar análise estática com Checkstyle ou SpotBugs |
| 3 | Adicionar job de deploy para Railway/Render após merge em `main` |
| 4 | Configurar notificações de falha no pipeline |
| 5 | Adicionar badge de status do CI no README |

---

## Relação com o projeto avaliativo

Este pipeline demonstra o uso de IA na etapa de **DevOps/CI/CD** do ciclo de desenvolvimento:

- configuração gerada e refinada com Kiro;
- decisões técnicas documentadas neste arquivo;
- prompts rastreados em `docs/prompts/`;
- pipeline simples, funcional e demonstrável no vídeo avaliativo.

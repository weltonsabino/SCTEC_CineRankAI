#!/bin/bash

set -e

REPO="IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI"

# ── 1. Validação: alterações não commitadas ──────────────────────────────────
if ! git diff --quiet || ! git diff --cached --quiet; then
  echo "⛔ OPERAÇÃO BLOQUEADA: Existem alterações não commitadas. Realize o commit antes de executar o push."
  exit 1
fi

# ── 2. Identificar branch atual ──────────────────────────────────────────────
BRANCH=$(git branch --show-current)

# ── 3. Validação: branch protegida ───────────────────────────────────────────
if [ "$BRANCH" = "main" ] || [ "$BRANCH" = "develop" ]; then
  echo "⛔ OPERAÇÃO BLOQUEADA: Push direto na branch '$BRANCH' é proibido. Use uma branch de feature, bugfix ou docs."
  exit 1
fi

# ── 4. Extração do ISSUE_ID ───────────────────────────────────────────────────
# Padrões aceitos:
#   feature/<slug>_task<N>   (padrão do hook de commit)
#   bugfix/<slug>_task<N>
#   feature/task<N>          (padrão legado)
#   bugfix/task<N>
ISSUE_ID=$(echo "$BRANCH" | sed -E 's/.*_task([0-9]+)$/\1/')

if [ "$ISSUE_ID" = "$BRANCH" ]; then
  # Fallback: padrão legado feature/task<N>
  ISSUE_ID=$(echo "$BRANCH" | sed -E 's#^[a-zA-Z]+/task([0-9]+).*$#\1#')
fi

if [ -z "$ISSUE_ID" ] || [ "$ISSUE_ID" = "$BRANCH" ]; then
  echo "⛔ Erro: não foi possível identificar o número da Issue pela branch '$BRANCH'."
  echo "   Padrões aceitos: feature/<slug>_task<N> ou bugfix/<slug>_task<N>"
  exit 1
fi

# ── 5. Buscar título da issue no GitHub ──────────────────────────────────────
ISSUE_TITLE=$(gh issue view "$ISSUE_ID" --repo "$REPO" --json title --jq '.title')

if [ -z "$ISSUE_TITLE" ]; then
  echo "⛔ Erro: não foi possível obter o título da Issue #$ISSUE_ID no repositório $REPO."
  exit 1
fi

# Remove prefixo de tipo [STORY], [EPIC], [DOCS], [TECH], [BUG] e espaços iniciais
PR_TITLE=$(echo "$ISSUE_TITLE" \
  | sed -E 's/^\[(STORY|EPIC|DOCS|TECH|BUG)\] *//')

# ── 6. Determinar tipo de commit pelo prefixo da branch ──────────────────────
COMMIT_TYPE="feat"
case "$BRANCH" in
  docs/*)   COMMIT_TYPE="docs" ;;
  bugfix/*) COMMIT_TYPE="fix" ;;
esac

# ── 7. Coletar commits da branch em relação a develop ────────────────────────
COMMIT_LOG=$(git log origin/develop..HEAD --pretty=format:"%s" 2>/dev/null)
if [ -z "$COMMIT_LOG" ]; then
  COMMIT_LOG=$(git log develop..HEAD --pretty=format:"%s" 2>/dev/null)
fi

COMMIT_COUNT=$(echo "$COMMIT_LOG" | grep -c . || true)

# ── 8. Montar seção de resumo dos commits ────────────────────────────────────
if [ -z "$COMMIT_LOG" ] || [ "$COMMIT_COUNT" -eq 0 ]; then
  O_QUE_FOI_FEITO="Implementação relacionada à Issue #$ISSUE_ID."
elif [ "$COMMIT_COUNT" -eq 1 ]; then
  O_QUE_FOI_FEITO="$COMMIT_LOG"
else
  COMMIT_BULLETS=$(echo "$COMMIT_LOG" | sed 's/^/- /')
  O_QUE_FOI_FEITO="Resumo dos $COMMIT_COUNT commits implementados neste PR:

$COMMIT_BULLETS"
fi

# ── 9. Montar body do PR em arquivo temporário ───────────────────────────────
BODY_FILE=$(mktemp --suffix=.md)

cat > "$BODY_FILE" <<EOF
## O que foi feito

$O_QUE_FOI_FEITO

## Issue relacionada

Closes #$ISSUE_ID

## Validação da Issue

- [ ] Todos os itens aplicáveis do checklist técnico da Issue foram concluídos
- [ ] Os critérios BDD foram considerados, quando aplicável
- [ ] A Issue relacionada está pronta para ser fechada

## Checklist

- [ ] A User Story foi considerada, quando aplicável
- [ ] O código foi testado, quando aplicável
- [ ] A documentação foi atualizada, quando necessário
EOF

# ── 10. Push da branch ───────────────────────────────────────────────────────
echo "🚀 Executando push da branch '$BRANCH'..."
git push -u origin "$BRANCH"

# ── 11. Criar ou atualizar Pull Request ──────────────────────────────────────
echo "🔍 Verificando se já existe PR para esta branch..."
EXISTING_PR=$(gh pr view "$BRANCH" --repo "$REPO" --json url --jq '.url' 2>/dev/null || true)

if [ -n "$EXISTING_PR" ]; then
  echo "ℹ️  PR já existe: $EXISTING_PR"
  echo "📝 Atualizando body do PR com resumo dos commits..."
  gh pr edit "$EXISTING_PR" --repo "$REPO" --body-file "$BODY_FILE"
  PR_URL="$EXISTING_PR"
  echo "✅ Body do PR atualizado: $PR_URL"
else
  echo "📬 Abrindo Pull Request para develop..."
  PR_URL=$(gh pr create \
    --repo "$REPO" \
    --base develop \
    --head "$BRANCH" \
    --title "$COMMIT_TYPE: $PR_TITLE" \
    --body-file "$BODY_FILE")

  if [ -z "$PR_URL" ]; then
    echo "⛔ Erro ao criar PR. Verifique em: https://github.com/$REPO/pulls"
    rm "$BODY_FILE"
    exit 1
  fi

  echo "✅ Pull Request criado: $PR_URL"

  # ── 12. Adicionar PR ao projeto Kanban ─────────────────────────────────────
  echo "📋 Adicionando PR ao projeto Kanban..."
  gh project item-add 19 --owner IA-para-DEVs-SCTEC-T2 --url "$PR_URL"
  echo "✅ PR adicionado ao Kanban com sucesso."
fi

rm "$BODY_FILE"

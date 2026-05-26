#Requires -Version 5.1
$ErrorActionPreference = "Stop"

$REPO = "IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI"

# ── 1. Validação: alterações não commitadas ──────────────────────────────────
git diff --quiet 2>&1 | Out-Null
$hasDiff = $LASTEXITCODE -ne 0
git diff --cached --quiet 2>&1 | Out-Null
$hasCached = $LASTEXITCODE -ne 0

if ($hasDiff -or $hasCached) {
    Write-Host "⛔ OPERAÇÃO BLOQUEADA: Existem alterações não commitadas. Realize o commit antes de executar o push."
    exit 1
}

# ── 2. Identificar branch atual ──────────────────────────────────────────────
$branch = git branch --show-current

# ── 3. Validação: branch protegida ───────────────────────────────────────────
if ($branch -eq "main" -or $branch -eq "develop") {
    Write-Host "⛔ OPERAÇÃO BLOQUEADA: Push direto na branch '$branch' é proibido. Use uma branch de feature, bugfix ou docs."
    exit 1
}

# ── 4. Extração do ISSUE_ID ───────────────────────────────────────────────────
# Padrões aceitos:
#   feature/<slug>_task<N>   (padrão do hook de commit)
#   bugfix/<slug>_task<N>
#   feature/task<N>          (padrão legado)
#   bugfix/task<N>
if ($branch -match '_task(\d+)$') {
    $issueId = $Matches[1]
} elseif ($branch -match '^[a-zA-Z]+/task(\d+)') {
    $issueId = $Matches[1]
} else {
    Write-Host "⛔ Erro: não foi possível identificar o número da Issue pela branch '$branch'."
    Write-Host "   Padrões aceitos: feature/<slug>_task<N> ou bugfix/<slug>_task<N>"
    exit 1
}

# ── 5. Buscar título da issue no GitHub ──────────────────────────────────────
$issueTitle = gh issue view $issueId --repo $REPO --json title --jq '.title'
if (-not $issueTitle) {
    Write-Host "⛔ Erro: não foi possível obter o título da Issue #$issueId no repositório $REPO."
    exit 1
}

# Remove prefixo de tipo [STORY], [EPIC], [DOCS], [TECH], [BUG] e espaços iniciais
$prTitle = $issueTitle -replace '^\[(STORY|EPIC|DOCS|TECH|BUG)\]\s*', ''

# ── 6. Determinar tipo de commit pelo prefixo da branch ──────────────────────
$commitType = switch -Wildcard ($branch) {
    "docs/*"   { "docs" }
    "bugfix/*" { "fix" }
    default    { "feat" }
}

# ── 7. Montar body do PR em arquivo temporário ───────────────────────────────
$bodyFile = [System.IO.Path]::GetTempFileName() + ".md"

@"
## O que foi feito

Implementação relacionada à Issue #$issueId.

## Issue relacionada

Closes #$issueId

## Validação da Issue

- [ ] Todos os itens aplicáveis do checklist técnico da Issue foram concluídos
- [ ] Os critérios BDD foram considerados, quando aplicável
- [ ] A Issue relacionada está pronta para ser fechada

## Checklist

- [ ] A User Story foi considerada, quando aplicável
- [ ] O código foi testado, quando aplicável
- [ ] A documentação foi atualizada, quando necessário
"@ | Set-Content -Path $bodyFile -Encoding UTF8

# ── 8. Push da branch ────────────────────────────────────────────────────────
Write-Host "🚀 Executando push da branch '$branch'..."
git push -u origin $branch

# ── 9. Criar Pull Request ────────────────────────────────────────────────────
Write-Host "📬 Abrindo Pull Request para develop..."
$prUrl = gh pr create `
    --repo $REPO `
    --base develop `
    --head $branch `
    --title "${commitType}: $prTitle" `
    --body-file $bodyFile

Remove-Item -Path $bodyFile -Force

if (-not $prUrl) {
    Write-Host "ℹ️  O PR pode já existir para esta branch. Verifique em: https://github.com/$REPO/pulls"
    exit 0
}

Write-Host "✅ Pull Request criado: $prUrl"

# ── 10. Adicionar PR ao projeto Kanban ───────────────────────────────────────
Write-Host "📋 Adicionando PR ao projeto Kanban..."
gh project item-add 19 --owner IA-para-DEVs-SCTEC-T2 --url $prUrl
Write-Host "✅ PR adicionado ao Kanban com sucesso."

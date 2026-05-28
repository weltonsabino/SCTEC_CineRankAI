#Requires -Version 5.1
$ErrorActionPreference = "Stop"

$REPO = "IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI"

# -- 1. Validacao: alteracoes nao commitadas ----------------------------------
git diff --quiet 2>&1 | Out-Null
$hasDiff = $LASTEXITCODE -ne 0
git diff --cached --quiet 2>&1 | Out-Null
$hasCached = $LASTEXITCODE -ne 0

if ($hasDiff -or $hasCached) {
    Write-Host "OPERACAO BLOQUEADA: Existem alteracoes nao commitadas. Realize o commit antes de executar o push."
    exit 1
}

# -- 2. Identificar branch atual ----------------------------------------------
$branch = git branch --show-current

# -- 3. Validacao: branch protegida -------------------------------------------
if ($branch -eq "main" -or $branch -eq "develop") {
    Write-Host "OPERACAO BLOQUEADA: Push direto na branch '$branch' e proibido. Use uma branch de feature, bugfix ou docs."
    exit 1
}

# -- 4. Extracao do ISSUE_ID --------------------------------------------------
# Padroes aceitos:
#   feature/<slug>_task<N>   (padrao do hook de commit)
#   bugfix/<slug>_task<N>
#   feature/task<N>          (padrao legado)
#   bugfix/task<N>
if ($branch -match '_task(\d+)$') {
    $issueId = $Matches[1]
} elseif ($branch -match '^[a-zA-Z]+/task(\d+)') {
    $issueId = $Matches[1]
} else {
    Write-Host "Erro: nao foi possivel identificar o numero da Issue pela branch '$branch'."
    Write-Host "   Padroes aceitos: feature/<slug>_task<N> ou bugfix/<slug>_task<N>"
    exit 1
}

# -- 5. Buscar titulo da issue no GitHub --------------------------------------
$issueTitle = gh issue view $issueId --repo $REPO --json title --jq '.title'
if (-not $issueTitle) {
    Write-Host "Erro: nao foi possivel obter o titulo da Issue #$issueId no repositorio $REPO."
    exit 1
}

# Remove prefixo de tipo [STORY], [EPIC], [DOCS], [TECH], [BUG] e espacos iniciais
$prTitle = $issueTitle -replace '^\[(STORY|EPIC|DOCS|TECH|BUG)\]\s*', ''

# -- 6. Determinar tipo de commit pelo prefixo da branch ----------------------
$commitType = switch -Wildcard ($branch) {
    "docs/*"   { "docs" }
    "bugfix/*" { "fix" }
    default    { "feat" }
}

# -- 7. Coletar commits da branch em relacao a develop ------------------------
$commitLog = git log origin/develop..HEAD --pretty=format:"%s" 2>$null
if (-not $commitLog) {
    # fallback: commits locais ainda nao pushados
    $commitLog = git log develop..HEAD --pretty=format:"%s" 2>$null
}
$commitLines = $commitLog -split "`n" | Where-Object { $_.Trim() -ne "" }
$commitCount = $commitLines.Count

# -- 8. Montar secao de resumo dos commits ------------------------------------
function Build-CommitSummary {
    param([string[]]$commits)

    if ($commits.Count -eq 0) {
        return "Implementacao relacionada a Issue #$issueId."
    }

    if ($commits.Count -eq 1) {
        return $commits[0]
    }

    # Mais de 1 commit: listar todos como bullets
    $lines = $commits | ForEach-Object { "- $_" }
    return ($lines -join "`n")
}

$commitSummary = Build-CommitSummary -commits $commitLines

# Secao "O que foi feito" varia conforme quantidade de commits
if ($commitCount -le 1) {
    $oQuefoiFeito = $commitSummary
} else {
    $oQuefoiFeito = "Resumo dos $commitCount commits implementados neste PR:`n`n$commitSummary"
}

# -- 9. Montar body do PR em arquivo temporario -------------------------------
$bodyFile = [System.IO.Path]::GetTempFileName() + ".md"

@"
## O que foi feito

$oQuefoiFeito

## Issue relacionada

Closes #$issueId

## Validacao da Issue

- [ ] Todos os itens aplicaveis do checklist tecnico da Issue foram concluidos
- [ ] Os criterios BDD foram considerados, quando aplicavel
- [ ] A Issue relacionada esta pronta para ser fechada

## Checklist

- [ ] A User Story foi considerada, quando aplicavel
- [ ] O codigo foi testado, quando aplicavel
- [ ] A documentacao foi atualizada, quando necessario
"@ | Set-Content -Path $bodyFile -Encoding UTF8

# -- 10. Push da branch -------------------------------------------------------
Write-Host "Executando push da branch '$branch'..."
git push -u origin $branch

# -- 11. Criar ou atualizar Pull Request --------------------------------------
Write-Host "Verificando se ja existe PR para esta branch..."
try {
    $existingPr = gh pr view $branch --repo $REPO --json number,url --jq '.url' 2>$null
} catch {
    $existingPr = $null
}

if ($existingPr) {
    Write-Host "PR ja existe: $existingPr"
    Write-Host "Atualizando body do PR com resumo dos commits..."
    gh pr edit $existingPr --repo $REPO --body-file $bodyFile
    $prUrl = $existingPr
    Write-Host "Body do PR atualizado: $prUrl"
} else {
    Write-Host "Abrindo Pull Request para develop..."
    $prUrl = gh pr create `
        --repo $REPO `
        --base develop `
        --head $branch `
        --title "${commitType}: $prTitle" `
        --body-file $bodyFile

    if (-not $prUrl) {
        Write-Host "Erro ao criar PR. Verifique em: https://github.com/$REPO/pulls"
        Remove-Item -Path $bodyFile -Force
        exit 1
    }

    Write-Host "Pull Request criado: $prUrl"

    # -- 12. Adicionar PR ao projeto Kanban -----------------------------------
    Write-Host "Adicionando PR ao projeto Kanban..."
    gh project item-add 19 --owner IA-para-DEVs-SCTEC-T2 --url $prUrl
    Write-Host "PR adicionado ao Kanban com sucesso."
}

Remove-Item -Path $bodyFile -Force

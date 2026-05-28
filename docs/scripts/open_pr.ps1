#Requires -Version 5.1
$ErrorActionPreference = "Stop"

$REPO = "IA-para-DEVs-SCTEC-T2/projeto-avaliativo-m12-ai-CineRankAI"

# ── 1. Validação: alterações não commitadas ──────────────────────────────────
# Usar --exit-code em vez de --quiet para evitar exceção com ErrorActionPreference=Stop
$null = git diff --exit-code 2>&1
$hasDiff = $LASTEXITCODE -ne 0
$null = git diff --cached --exit-code 2>&1
$hasCached = $LASTEXITCODE -ne 0

if ($hasDiff -or $hasCached) {
    Write-Host "OPERACAO BLOQUEADA: Existem alteracoes nao commitadas. Realize o commit antes de executar o push."
    exit 1
}

# ── 2. Identificar branch atual ──────────────────────────────────────────────
$branch = git branch --show-current

# ── 3. Validação: branch protegida ───────────────────────────────────────────
if ($branch -eq "main" -or $branch -eq "develop") {
    Write-Host "OPERACAO BLOQUEADA: Push direto na branch '$branch' e proibido. Use uma branch de feature, bugfix ou docs."
    exit 1
}

# ── 4. Extração do ISSUE_ID ──────────────────────────────────────────────────
if ($branch -match '_task(\d+)$') {
    $issueId = $Matches[1]
} elseif ($branch -match '^[a-zA-Z]+/task(\d+)') {
    $issueId = $Matches[1]
} else {
    Write-Host "Erro: nao foi possivel identificar o numero da Issue pela branch '$branch'."
    Write-Host "   Padroes aceitos: feature/<slug>_task<N> ou bugfix/<slug>_task<N>"
    exit 1
}

# ── 5. Buscar título da issue no GitHub ──────────────────────────────────────
$issueTitle = gh issue view $issueId --repo $REPO --json title --jq '.title'
if (-not $issueTitle) {
    Write-Host "Erro: nao foi possivel obter o titulo da Issue #$issueId no repositorio $REPO."
    exit 1
}

$prTitle = $issueTitle -replace '^\[(STORY|EPIC|DOCS|TECH|BUG)\]\s*', ''

# ── 6. Determinar tipo de commit pelo prefixo da branch ──────────────────────
$commitType = switch -Wildcard ($branch) {
    "docs/*"   { "docs" }
    "bugfix/*" { "fix" }
    default    { "feat" }
}

# ── 7. Coletar commits da branch em relação a develop ────────────────────────
$commitLog = $null
try { $commitLog = git log origin/develop..HEAD --pretty=format:"%s" 2>$null } catch { $commitLog = $null }
if (-not $commitLog) {
    try { $commitLog = git log develop..HEAD --pretty=format:"%s" 2>$null } catch { $commitLog = $null }
}
$commitLines = if ($commitLog) { $commitLog -split "`n" | Where-Object { $_.Trim() -ne "" } } else { @() }
$commitCount = $commitLines.Count

# ── 8. Coletar arquivos alterados em relação a develop ───────────────────────
$changedFiles = $null
try { $changedFiles = git diff origin/develop..HEAD --name-only 2>$null } catch { $changedFiles = $null }
if (-not $changedFiles) {
    try { $changedFiles = git diff develop..HEAD --name-only 2>$null } catch { $changedFiles = $null }
}
$fileList = if ($changedFiles) { $changedFiles -split "`n" | Where-Object { $_.Trim() -ne "" } } else { @() }

# ── 9. Classificar arquivos por camada ───────────────────────────────────────
function Get-FilesByLayer {
    param([string[]]$files)

    $layers = @{
        Controllers  = @()
        UseCases     = @()
        Services     = @()
        Domain       = @()
        DTOs         = @()
        Mappers      = @()
        Exceptions   = @()
        Persistence  = @()
        Config       = @()
        Tests        = @()
        Frontend     = @()
        CiCd         = @()
        Docs         = @()
        Other        = @()
    }

    foreach ($f in $files) {
        $fn = $f.ToLower()
        if ($fn -match 'controller') { $layers.Controllers += $f }
        elseif ($fn -match 'usecase|use.case') { $layers.UseCases += $f }
        elseif ($fn -match 'service') { $layers.Services += $f }
        elseif ($fn -match 'domain/model|domain\\model') { $layers.Domain += $f }
        elseif ($fn -match 'dto|request|response') { $layers.DTOs += $f }
        elseif ($fn -match 'mapper') { $layers.Mappers += $f }
        elseif ($fn -match 'exception|handler') { $layers.Exceptions += $f }
        elseif ($fn -match 'persistence|repository|entity') { $layers.Persistence += $f }
        elseif ($fn -match 'config|configuration') { $layers.Config += $f }
        elseif ($fn -match 'src/test|src\\test') { $layers.Tests += $f }
        elseif ($fn -match '^frontend/') { $layers.Frontend += $f }
        elseif ($fn -match '\.github|\.yml|\.yaml') { $layers.CiCd += $f }
        elseif ($fn -match '^docs/') { $layers.Docs += $f }
        else { $layers.Other += $f }
    }

    return $layers
}

$layers = Get-FilesByLayer -files $fileList

# ── 10. Detectar endpoints via diff ──────────────────────────────────────────
function Get-DetectedEndpoints {
    param([string[]]$controllerFiles)

    $endpoints = @()
    foreach ($f in $controllerFiles) {
        $currentContent = $null
        try { $currentContent = git show "HEAD:$f" 2>$null } catch { $currentContent = $null }
        if (-not $currentContent) { continue }

        $lines = $currentContent -split "`n"
        $method = ""
        foreach ($line in $lines) {
            if ($line -match '@(GetMapping|PostMapping|PutMapping|PatchMapping|DeleteMapping)\s*\(?"?([^")\s]*)"?\)?') {
                $httpVerb = switch ($Matches[1]) {
                    "GetMapping"    { "GET" }
                    "PostMapping"   { "POST" }
                    "PutMapping"    { "PUT" }
                    "PatchMapping"  { "PATCH" }
                    "DeleteMapping" { "DELETE" }
                }
                $path = if ($Matches[2]) { $Matches[2] } else { "/" }
                $method = "$httpVerb $path"
            }
            if ($method -ne "" -and $line -match '@Operation\s*\(\s*summary\s*=\s*"([^"]+)"') {
                $endpoints += [PSCustomObject]@{ Method = $method; Summary = $Matches[1] }
                $method = ""
            }
        }
    }
    return $endpoints
}

$detectedEndpoints = Get-DetectedEndpoints -controllerFiles ([string[]]$layers.Controllers)

# ── 11. Detectar testes adicionados ──────────────────────────────────────────
function Get-TestSummary {
    param([string[]]$testFiles)

    if ($testFiles.Count -eq 0) { return $null }

    $testMethods = @()
    foreach ($f in $testFiles) {
        $content = $null
        try { $content = git show "HEAD:$f" 2>$null } catch { $content = $null }
        if (-not $content) { continue }
        $matches = [regex]::Matches($content, '@Test[\s\S]*?void\s+(\w+)\s*\(')
        foreach ($m in $matches) {
            $testMethods += $m.Groups[1].Value
        }
    }
    return $testMethods
}

$testMethods = Get-TestSummary -testFiles ([string[]]$layers.Tests)

# ── 12. Construir seções do body ─────────────────────────────────────────────

# Objetivo
$objetivo = "Implementacao referente a Issue #${issueId}: **$prTitle**."
if ($commitCount -eq 1) {
    $objetivo = "$($commitLines[0]) - Issue #${issueId}."
}

# Principais Alterações
function Build-AlteracoesSection {
    param($layers)

    $lines = @()

    if ($layers.Controllers.Count -gt 0) {
        $lines += '**Backend - Controllers:**'
        $layers.Controllers | ForEach-Object { $lines += "  - ``$_``" }
    }
    if ($layers.UseCases.Count -gt 0) {
        $lines += '**Backend - Use Cases:**'
        $layers.UseCases | ForEach-Object { $lines += "  - ``$_``" }
    }
    if ($layers.Services.Count -gt 0) {
        $lines += '**Backend - Services:**'
        $layers.Services | ForEach-Object { $lines += "  - ``$_``" }
    }
    if ($layers.Domain.Count -gt 0) {
        $lines += "**Domínio:**"
        $layers.Domain | ForEach-Object { $lines += "  - ``$_``" }
    }
    if ($layers.DTOs.Count -gt 0) {
        $lines += "**DTOs (Request / Response):**"
        $layers.DTOs | ForEach-Object { $lines += "  - ``$_``" }
    }
    if ($layers.Mappers.Count -gt 0) {
        $lines += "**Mappers:**"
        $layers.Mappers | ForEach-Object { $lines += "  - ``$_``" }
    }
    if ($layers.Exceptions.Count -gt 0) {
        $lines += "**Exceptions / Error Handling:**"
        $layers.Exceptions | ForEach-Object { $lines += "  - ``$_``" }
    }
    if ($layers.Persistence.Count -gt 0) {
        $lines += "**Persistência (JPA / Repository):**"
        $layers.Persistence | ForEach-Object { $lines += "  - ``$_``" }
    }
    if ($layers.Config.Count -gt 0) {
        $lines += "**Configuração:**"
        $layers.Config | ForEach-Object { $lines += "  - ``$_``" }
    }
    if ($layers.Tests.Count -gt 0) {
        $lines += "**Testes:**"
        $layers.Tests | ForEach-Object { $lines += "  - ``$_``" }
    }
    if ($layers.Frontend.Count -gt 0) {
        $lines += "**Frontend:**"
        $layers.Frontend | ForEach-Object { $lines += "  - ``$_``" }
    }
    if ($layers.CiCd.Count -gt 0) {
        $lines += "**CI/CD:**"
        $layers.CiCd | ForEach-Object { $lines += "  - ``$_``" }
    }
    if ($layers.Docs.Count -gt 0) {
        $lines += "**Documentação:**"
        $layers.Docs | ForEach-Object { $lines += "  - ``$_``" }
    }
    if ($layers.Other.Count -gt 0) {
        $lines += "**Outros:**"
        $layers.Other | ForEach-Object { $lines += "  - ``$_``" }
    }

    if ($lines.Count -eq 0) {
        return "_Nenhum arquivo identificado nas camadas conhecidas._"
    }

    return ($lines -join "`n")
}

$alteracoesSection = Build-AlteracoesSection -layers $layers

# Impacto Técnico
function Build-ImpactoSection {
    param($layers, [int]$totalFiles)

    $impactos = @()

    $backendCount = $layers.Controllers.Count + $layers.UseCases.Count + $layers.Services.Count + $layers.Domain.Count
    $infraCount   = $layers.Persistence.Count + $layers.Config.Count
    $testCount    = $layers.Tests.Count
    $frontCount   = $layers.Frontend.Count

    if ($backendCount -gt 0) {
        $impactos += "- **Backend:** $backendCount arquivo(s) alterado(s) nas camadas de API, aplicação e domínio."
    }
    if ($infraCount -gt 0) {
        $impactos += "- **Infraestrutura:** $infraCount arquivo(s) alterado(s) em persistência e configuração."
    }
    if ($layers.Exceptions.Count -gt 0) {
        $impactos += "- **Tratamento de erros:** handler(s) de exceção adicionado(s) ou modificado(s)."
    }
    if ($layers.Mappers.Count -gt 0) {
        $impactos += "- **Mapeamento:** conversao entre camadas (DTO <-> Dominio <-> Entidade JPA) atualizada."
    }
    if ($testCount -gt 0) {
        $impactos += "- **Testes:** $testCount arquivo(s) de teste adicionado(s) ou modificado(s)."
    }
    if ($frontCount -gt 0) {
        $impactos += "- **Frontend:** $frontCount arquivo(s) React/TypeScript alterado(s)."
    }
    if ($layers.CiCd.Count -gt 0) {
        $impactos += "- **CI/CD:** pipeline ou workflow GitHub Actions modificado."
    }

    $impactos += "- **Total de arquivos alterados:** $totalFiles"

    return ($impactos -join "`n")
}

$impactoSection = Build-ImpactoSection -layers $layers -totalFiles $fileList.Count

# Endpoints
function Build-EndpointsSection {
    param($endpoints, [string[]]$controllerFiles)

    if ($controllerFiles.Count -eq 0) {
        return $null
    }

    if ($endpoints.Count -gt 0) {
        $table  = "| Método | Endpoint | Descrição |`n"
        $table += '|--------|----------|-----------|' + "`n"
        foreach ($ep in $endpoints) {
            $parts = $ep.Method -split ' ', 2
            $verb  = $parts[0]
            $path  = if ($parts.Count -gt 1) { $parts[1] } else { "/" }
            $table += "| ``$verb`` | ``$path`` | $($ep.Summary) |`n"
        }
        return $table
    }

    # Fallback: listar controllers sem detalhar endpoints
    $lines = $controllerFiles | ForEach-Object { "- ``$_``" }
    return ("Controllers modificados (endpoints não detectados automaticamente):`n" + ($lines -join "`n"))
}

$endpointsSection = Build-EndpointsSection -endpoints $detectedEndpoints -controllerFiles ([string[]]$layers.Controllers)

# Testes
function Build-TestesSection {
    param([string[]]$testFiles, [string[]]$methods)

    if ($testFiles.Count -eq 0) {
        return "_Nenhum arquivo de teste identificado neste PR._"
    }

    $lines = @()
    $lines += "**Arquivos de teste:**"
    $testFiles | ForEach-Object { $lines += "- ``$_``" }

    if ($methods -and $methods.Count -gt 0) {
        $lines += ""
        $lines += "**Cenários validados:**"
        $methods | Select-Object -First 10 | ForEach-Object { $lines += "- ``$_``" }
        if ($methods.Count -gt 10) {
            $lines += "- _... e mais $($methods.Count - 10) cenário(s)_"
        }
    }

    return ($lines -join "`n")
}

$testesSection = Build-TestesSection -testFiles ([string[]]$layers.Tests) -methods $testMethods

# Commits
$commitBullets = if ($commitLines.Count -gt 0) {
    ($commitLines | ForEach-Object { "- $_" }) -join "`n"
} else {
    "- _Nenhum commit identificado além do base._"
}

# ── 13. Montar body do PR ────────────────────────────────────────────────────
$bodyFile = [System.IO.Path]::GetTempFileName() + ".md"

$endpointsBlock = if ($endpointsSection) {
    @"

## Endpoints Alterados

$endpointsSection
"@
} else { "" }

@"
## Objetivo

$objetivo

## Principais Alterações

$alteracoesSection

## Impacto Técnico

$impactoSection
$endpointsBlock
## Testes

$testesSection

## Evidências

- Issue relacionada: Closes #$issueId
- Implementação guiada por IA (Kiro) — prompts registrados em ``docs/prompts/``
- Projeto avaliativo: demonstração de Clean Architecture + Hexagonal + SOLID com suporte de IA generativa

## Checklist

- [ ] Código revisado e limpo
- [ ] Testes executados com sucesso
- [ ] Documentação atualizada
- [ ] Swagger atualizado (quando aplicável)
- [ ] Sem erros de lint ou compilação
- [ ] Build funcionando no CI

## Commits neste PR

$commitBullets

## Observações

> _Preencher manualmente se houver riscos, limitações técnicas ou próximos passos relevantes._
"@ | Set-Content -Path $bodyFile -Encoding UTF8

# ── 14. Push da branch ───────────────────────────────────────────────────────
Write-Host "Executando push da branch '$branch'..."
git push -u origin $branch

# ── 15. Criar ou atualizar Pull Request ──────────────────────────────────────
Write-Host "Verificando se ja existe PR para esta branch..."
try {
    $existingPr = gh pr view $branch --repo $REPO --json number,url --jq '.url' 2>$null
} catch {
    $existingPr = $null
}

if ($existingPr) {
    Write-Host "PR ja existe: $existingPr"
    Write-Host "Atualizando body do PR..."
    gh pr edit $existingPr --body-file $bodyFile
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

    # ── 16. Adicionar PR ao projeto Kanban ───────────────────────────────────
    Write-Host "Adicionando PR ao projeto Kanban..."
    gh project item-add 19 --owner IA-para-DEVs-SCTEC-T2 --url $prUrl
    Write-Host "PR adicionado ao Kanban com sucesso."
}

Remove-Item -Path $bodyFile -Force

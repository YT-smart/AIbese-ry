param(
    [switch]$SkipBackend,
    [switch]$SkipFrontend,
    [switch]$SkipInstall
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot

if (-not $SkipBackend) {
    Push-Location (Join-Path $projectRoot 'server')
    try {
        & mvn.cmd --no-transfer-progress -DskipTests -pl yudao-module-platform -am package
        if ($LASTEXITCODE -ne 0) { throw "后端构建失败：$LASTEXITCODE" }
    } finally {
        Pop-Location
    }
}

if (-not $SkipFrontend) {
    Push-Location (Join-Path $projectRoot 'admin')
    try {
        if (-not $SkipInstall -and -not (Test-Path 'node_modules')) {
            & corepack pnpm install --frozen-lockfile
            if ($LASTEXITCODE -ne 0) { throw "前端依赖安装失败：$LASTEXITCODE" }
        }
        & corepack pnpm build:local
        if ($LASTEXITCODE -ne 0) { throw "前端构建失败：$LASTEXITCODE" }
    } finally {
        Pop-Location
    }
}

Write-Host 'AIbase-ry 验证通过。' -ForegroundColor Green


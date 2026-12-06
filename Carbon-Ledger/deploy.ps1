param(
    [switch]$Build,
    [switch]$Down
)

$ErrorActionPreference = "Stop"
Set-Location -LiteralPath $PSScriptRoot

if (-not (Test-Path ".env")) {
    Copy-Item "deploy.env.example" ".env"
    Write-Host "Created .env from deploy.env.example - update DB_PASSWORD, JWT_SECRET and ENCRYPTION_KEY." -ForegroundColor Yellow
}

if ($Down) {
    docker compose down
    exit $LASTEXITCODE
}

if ($Build) {
    docker compose build
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

docker compose up -d
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

docker compose ps
Write-Host "`nFrontend: http://localhost/" -ForegroundColor Green
Write-Host "Backend : http://localhost:8080" -ForegroundColor Green
Write-Host "API docs: http://localhost:8080/api/docs" -ForegroundColor Green

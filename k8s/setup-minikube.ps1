# Minikube Setup Script (PowerShell)
# Sets up Minikube environment and loads images

$ErrorActionPreference = "Stop"

$SCRIPT_DIR = Split-Path -Parent $MyInvocation.MyCommand.Path
$PROJECT_ROOT = Split-Path -Parent $SCRIPT_DIR

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Minikube Setup Script" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check if minikube is installed
if (-not (Get-Command minikube -ErrorAction SilentlyContinue)) {
    Write-Host "❌ Minikube is not installed" -ForegroundColor Red
    Write-Host "Install from: https://minikube.sigs.k8s.io/docs/start/"
    exit 1
}

# Check if minikube is running
try {
    minikube status | Out-Null
} catch {
    Write-Host "Minikube is not running. Starting Minikube..." -ForegroundColor Yellow
    minikube start
}

Write-Host "✅ Minikube is running" -ForegroundColor Green
Write-Host ""

# Configure Docker to use Minikube's Docker daemon
Write-Host "Configuring Docker to use Minikube's Docker daemon..." -ForegroundColor Yellow
$minikubeEnv = minikube docker-env
Invoke-Expression $minikubeEnv
Write-Host "✅ Docker configured" -ForegroundColor Green
Write-Host ""

# Build images
Write-Host "Building Docker images in Minikube..." -ForegroundColor Cyan
Write-Host ""
Set-Location $PROJECT_ROOT
& "$SCRIPT_DIR\build-images.ps1"
Write-Host ""

# Verify images
Write-Host "Verifying images in Minikube..." -ForegroundColor Yellow
minikube ssh -- docker images | Select-String "ticket-backend"
Write-Host ""

# Update manifests to use local images (no registry prefix)
Write-Host "Updating Kubernetes manifests..." -ForegroundColor Yellow
Set-Location $SCRIPT_DIR
$deployments = Get-ChildItem -Filter "*-deployment.yaml"
foreach ($deployment in $deployments) {
    $content = Get-Content $deployment.FullName -Raw
    $content = $content -replace "image: .*/ticket-backend-", "image: ticket-backend-"
    Set-Content -Path $deployment.FullName -Value $content -NoNewline
}
Write-Host "✅ Manifests updated" -ForegroundColor Green
Write-Host ""

# Deploy
Write-Host "Deploying to Minikube..." -ForegroundColor Cyan
Write-Host ""
& "$SCRIPT_DIR\kubectl-apply.ps1"

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  Minikube Setup Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "Useful commands:"
Write-Host "  - View dashboard: minikube dashboard"
Write-Host "  - Get service URL: minikube service api-gateway -n ticket-backend"
Write-Host "  - Access via tunnel: minikube tunnel"


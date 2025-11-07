# Complete Kubernetes Deployment Script (PowerShell)
# Builds Docker images and deploys to Kubernetes

$ErrorActionPreference = "Stop"

# Configuration
$REGISTRY = $env:DOCKER_REGISTRY
$IMAGE_TAG = if ($env:IMAGE_TAG) { $env:IMAGE_TAG } else { "latest" }
$K8S_CONTEXT = $env:K8S_CONTEXT
$MINIKUBE_MODE = $false

# Get script directory
$SCRIPT_DIR = Split-Path -Parent $MyInvocation.MyCommand.Path
$PROJECT_ROOT = Split-Path -Parent $SCRIPT_DIR

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Kubernetes Deployment Script" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check prerequisites
function Check-Prerequisites {
    Write-Host "Checking prerequisites..." -ForegroundColor Yellow
    
    if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
        Write-Host "❌ Docker is not installed" -ForegroundColor Red
        exit 1
    }
    
    if (-not (Get-Command kubectl -ErrorAction SilentlyContinue)) {
        Write-Host "❌ kubectl is not installed" -ForegroundColor Red
        exit 1
    }
    
    try {
        docker info | Out-Null
    } catch {
        Write-Host "❌ Docker daemon is not running" -ForegroundColor Red
        exit 1
    }
    
    try {
        kubectl cluster-info | Out-Null
    } catch {
        Write-Host "❌ Cannot connect to Kubernetes cluster" -ForegroundColor Red
        exit 1
    }
    
    Write-Host "✅ Prerequisites check passed" -ForegroundColor Green
    Write-Host ""
}

# Setup Minikube environment
function Setup-Minikube {
    if ($MINIKUBE_MODE -or (Get-Command minikube -ErrorAction SilentlyContinue)) {
        if (Get-Command minikube -ErrorAction SilentlyContinue) {
            Write-Host "Configuring for Minikube..." -ForegroundColor Yellow
            $env:DOCKER_HOST = minikube docker-env | Select-String -Pattern "DOCKER_HOST" | ForEach-Object { $_.ToString().Split('=')[1] }
            $env:DOCKER_TLS_VERIFY = minikube docker-env | Select-String -Pattern "DOCKER_TLS_VERIFY" | ForEach-Object { $_.ToString().Split('=')[1] }
            $env:DOCKER_CERT_PATH = minikube docker-env | Select-String -Pattern "DOCKER_CERT_PATH" | ForEach-Object { $_.ToString().Split('=')[1] }
            Write-Host "✅ Minikube Docker environment configured" -ForegroundColor Green
            Write-Host ""
        }
    }
}

# Build images
function Build-Images {
    Write-Host "Building Docker images..." -ForegroundColor Cyan
    Write-Host ""
    
    Set-Location $PROJECT_ROOT
    
    if (Test-Path "$SCRIPT_DIR\build-images.ps1") {
        $env:DOCKER_REGISTRY = $REGISTRY
        $env:IMAGE_TAG = $IMAGE_TAG
        & "$SCRIPT_DIR\build-images.ps1"
    } else {
        Write-Host "❌ build-images.ps1 not found" -ForegroundColor Red
        exit 1
    }
    
    Write-Host ""
}

# Update Kubernetes manifests
function Update-Manifests {
    Write-Host "Updating Kubernetes manifests with image names..." -ForegroundColor Yellow
    
    Set-Location $SCRIPT_DIR
    
    # Update all deployment files
    $deployments = Get-ChildItem -Filter "*-deployment.yaml"
    foreach ($deployment in $deployments) {
        $content = Get-Content $deployment.FullName -Raw
        
        # Update image names if registry is specified
        if ($REGISTRY) {
            $content = $content -replace "image: ticket-backend-", "image: ${REGISTRY}/ticket-backend-"
        }
        
        # Update image tag
        $content = $content -replace ":latest", ":${IMAGE_TAG}"
        
        Set-Content -Path $deployment.FullName -Value $content -NoNewline
    }
    
    Write-Host "✅ Manifests updated" -ForegroundColor Green
    Write-Host ""
}

# Deploy to Kubernetes
function Deploy-K8s {
    Write-Host "Deploying to Kubernetes..." -ForegroundColor Cyan
    Write-Host ""
    
    Set-Location $SCRIPT_DIR
    
    if ($K8S_CONTEXT) {
        kubectl config use-context $K8S_CONTEXT
    }
    
    if (Test-Path "$SCRIPT_DIR\kubectl-apply.ps1") {
        & "$SCRIPT_DIR\kubectl-apply.ps1"
    } else {
        Write-Host "❌ kubectl-apply.ps1 not found" -ForegroundColor Red
        exit 1
    }
}

# Main execution
function Main {
    Check-Prerequisites
    Setup-Minikube
    Build-Images
    Update-Manifests
    Deploy-K8s
    
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "  Deployment Complete!" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "Next steps:"
    Write-Host "  1. Check pod status: kubectl get pods -n ticket-backend"
    Write-Host "  2. View logs: kubectl logs -f <pod-name> -n ticket-backend"
    Write-Host "  3. Access services: kubectl port-forward svc/api-gateway 8082:8082 -n ticket-backend"
}

# Parse arguments
$args = $MyInvocation.UnboundArguments
for ($i = 0; $i -lt $args.Length; $i++) {
    switch ($args[$i]) {
        "--registry" {
            $REGISTRY = $args[++$i]
        }
        "--tag" {
            $IMAGE_TAG = $args[++$i]
        }
        "--context" {
            $K8S_CONTEXT = $args[++$i]
        }
        "--minikube" {
            $MINIKUBE_MODE = $true
        }
        "--help" {
            Write-Host "Usage: .\build-and-deploy.ps1 [OPTIONS]"
            Write-Host ""
            Write-Host "Options:"
            Write-Host "  --registry REGISTRY   Docker registry prefix"
            Write-Host "  --tag TAG             Image tag (default: latest)"
            Write-Host "  --context CONTEXT     Kubernetes context"
            Write-Host "  --minikube            Enable Minikube mode"
            Write-Host "  --help                Show this help"
            exit 0
        }
    }
}

Main


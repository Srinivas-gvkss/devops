# Docker Build Script for Ticket Backend Microservices (PowerShell)
# Builds all Docker images for Kubernetes deployment

$ErrorActionPreference = "Stop"

# Configuration
$REGISTRY = $env:DOCKER_REGISTRY
$IMAGE_TAG = if ($env:IMAGE_TAG) { $env:IMAGE_TAG } else { "latest" }
$BUILD_CONTEXT = "."

# Services to build
$SERVICES = @(
    "service-discovery",
    "user-service",
    "ticket-service",
    "assignment-service",
    "notification-service",
    "reporting-service",
    "api-gateway"
)

# Function to build image
function Build-Image {
    param($service)
    
    $dockerfile = ".\${service}\Dockerfile"
    $imageName = "ticket-backend-${service}"
    
    if ($REGISTRY) {
        $imageName = "${REGISTRY}/${imageName}"
    }
    
    $imageName = "${imageName}:${IMAGE_TAG}"
    
    Write-Host "🔨 Building ${service}..." -ForegroundColor Cyan
    Write-Host "   Image: ${imageName}" -ForegroundColor Yellow
    
    if (-not (Test-Path $dockerfile)) {
        Write-Host "❌ Dockerfile not found: ${dockerfile}" -ForegroundColor Red
        return $false
    }
    
    $buildResult = docker build -t $imageName -f $dockerfile $BUILD_CONTEXT
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Successfully built ${service}" -ForegroundColor Green
        Write-Host "   Image: ${imageName}" -ForegroundColor Gray
        return $true
    } else {
        Write-Host "❌ Failed to build ${service}" -ForegroundColor Red
        return $false
    }
}

# Main build process
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Docker Build Script" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Registry: $(if ($REGISTRY) { $REGISTRY } else { '<none>' })"
Write-Host "Tag: ${IMAGE_TAG}"
Write-Host "Context: ${BUILD_CONTEXT}"
Write-Host ""

# Check if Docker is available
try {
    docker info | Out-Null
    Write-Host "✅ Docker is available" -ForegroundColor Green
} catch {
    Write-Host "❌ Docker is not installed or daemon is not running" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Build all services
$failedBuilds = @()
foreach ($service in $SERVICES) {
    if (-not (Build-Image $service)) {
        $failedBuilds += $service
    }
    Write-Host ""
}

# Summary
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Build Summary" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

if ($failedBuilds.Count -eq 0) {
    Write-Host "✅ All images built successfully!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Built images:"
    foreach ($service in $SERVICES) {
        $imageName = "ticket-backend-${service}"
        if ($REGISTRY) {
            $imageName = "${REGISTRY}/${imageName}"
        }
        Write-Host "  - ${imageName}:${IMAGE_TAG}"
    }
} else {
    Write-Host "❌ Some builds failed:" -ForegroundColor Red
    foreach ($service in $failedBuilds) {
        Write-Host "  - ${service}" -ForegroundColor Red
    }
    exit 1
}


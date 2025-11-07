# Kubernetes Deployment Script for Ticket Backend Microservices (PowerShell)
# This script applies all Kubernetes manifests in the correct order

$ErrorActionPreference = "Stop"

Write-Host "🚀 Starting Kubernetes deployment for Ticket Backend Microservices..." -ForegroundColor Cyan
Write-Host ""

# Function to check if kubectl is available
function Check-Kubectl {
    if (-not (Get-Command kubectl -ErrorAction SilentlyContinue)) {
        Write-Host "❌ kubectl is not installed or not in PATH" -ForegroundColor Red
        exit 1
    }
    Write-Host "✅ kubectl found" -ForegroundColor Green
}

# Function to check cluster connectivity
function Check-Cluster {
    try {
        kubectl cluster-info | Out-Null
        Write-Host "✅ Connected to Kubernetes cluster" -ForegroundColor Green
    } catch {
        Write-Host "❌ Cannot connect to Kubernetes cluster" -ForegroundColor Red
        exit 1
    }
}

# Function to apply manifests
function Apply-Manifest {
    param($file)
    Write-Host "📄 Applying $file..." -ForegroundColor Yellow
    kubectl apply -f $file
}

# Main deployment process
Write-Host "Checking prerequisites..." -ForegroundColor Cyan
Check-Kubectl
Check-Cluster
Write-Host ""

Write-Host "📦 Step 1: Creating namespace..." -ForegroundColor Cyan
Apply-Manifest "namespace.yaml"
Write-Host ""

Write-Host "🔐 Step 2: Creating secrets..." -ForegroundColor Cyan
Apply-Manifest "secrets.yaml"
Write-Host ""

Write-Host "⚙️  Step 3: Creating configmaps..." -ForegroundColor Cyan
Apply-Manifest "configmap.yaml"
Apply-Manifest "postgres-configmap.yaml"
Write-Host ""

Write-Host "💾 Step 4: Creating PersistentVolumeClaim for PostgreSQL..." -ForegroundColor Cyan
Apply-Manifest "postgres-pvc.yaml"
Write-Host ""

Write-Host "🐘 Step 5: Deploying PostgreSQL..." -ForegroundColor Cyan
Apply-Manifest "postgres-deployment.yaml"
Apply-Manifest "postgres-service.yaml"
Write-Host ""

Write-Host "⏳ Waiting for PostgreSQL to be ready..." -ForegroundColor Yellow
kubectl wait --for=condition=ready pod -l app=postgres -n ticket-backend --timeout=300s
Write-Host ""

Write-Host "🔍 Step 6: Deploying Service Discovery (Eureka)..." -ForegroundColor Cyan
Apply-Manifest "service-discovery-deployment.yaml"
Apply-Manifest "service-discovery-service.yaml"
Write-Host ""

Write-Host "⏳ Waiting for Service Discovery to be ready..." -ForegroundColor Yellow
kubectl wait --for=condition=ready pod -l app=service-discovery -n ticket-backend --timeout=300s
Write-Host ""

Write-Host "👤 Step 7: Deploying User Service..." -ForegroundColor Cyan
Apply-Manifest "user-service-deployment.yaml"
Apply-Manifest "user-service-service.yaml"
Write-Host ""

Write-Host "🎫 Step 8: Deploying Ticket Service..." -ForegroundColor Cyan
Apply-Manifest "ticket-service-deployment.yaml"
Apply-Manifest "ticket-service-service.yaml"
Write-Host ""

Write-Host "📋 Step 9: Deploying Assignment Service..." -ForegroundColor Cyan
Apply-Manifest "assignment-service-deployment.yaml"
Apply-Manifest "assignment-service-service.yaml"
Write-Host ""

Write-Host "📧 Step 10: Deploying Notification Service..." -ForegroundColor Cyan
Apply-Manifest "notification-service-deployment.yaml"
Apply-Manifest "notification-service-service.yaml"
Write-Host ""

Write-Host "📊 Step 11: Deploying Reporting Service..." -ForegroundColor Cyan
Apply-Manifest "reporting-service-deployment.yaml"
Apply-Manifest "reporting-service-service.yaml"
Write-Host ""

Write-Host "🚪 Step 12: Deploying API Gateway..." -ForegroundColor Cyan
Apply-Manifest "api-gateway-deployment.yaml"
Apply-Manifest "api-gateway-service.yaml"
Write-Host ""

Write-Host "✅ Deployment completed!" -ForegroundColor Green
Write-Host ""
Write-Host "📊 Checking deployment status..." -ForegroundColor Cyan
kubectl get pods -n ticket-backend
Write-Host ""
Write-Host "📋 Service endpoints:" -ForegroundColor Cyan
kubectl get services -n ticket-backend
Write-Host ""
Write-Host "💡 To view logs: kubectl logs -f <pod-name> -n ticket-backend" -ForegroundColor Yellow
Write-Host "💡 To check service discovery: kubectl port-forward svc/service-discovery 8761:8761 -n ticket-backend" -ForegroundColor Yellow


# Kubernetes Cleanup Script for Ticket Backend Microservices (PowerShell)
# This script removes all Kubernetes resources

$ErrorActionPreference = "Stop"

Write-Host "🗑️  Starting Kubernetes cleanup for Ticket Backend Microservices..." -ForegroundColor Yellow
Write-Host ""

# Confirmation prompt
$confirm = Read-Host "Are you sure you want to delete all resources? (yes/no)"
if ($confirm -ne "yes") {
    Write-Host "Cleanup cancelled." -ForegroundColor Yellow
    exit 0
}

Write-Host "Deleting all resources in namespace: ticket-backend..." -ForegroundColor Yellow

# Delete all deployments
kubectl delete deployment --all -n ticket-backend --ignore-not-found=true

# Delete all services
kubectl delete service --all -n ticket-backend --ignore-not-found=true

# Delete all configmaps
kubectl delete configmap --all -n ticket-backend --ignore-not-found=true

# Delete all secrets
kubectl delete secret --all -n ticket-backend --ignore-not-found=true

# Delete all PVCs
kubectl delete pvc --all -n ticket-backend --ignore-not-found=true

# Delete namespace (this will delete everything)
Write-Host "Deleting namespace..." -ForegroundColor Yellow
kubectl delete namespace ticket-backend --ignore-not-found=true

Write-Host "✅ Cleanup completed!" -ForegroundColor Green


#!/bin/bash

# Kubernetes Cleanup Script for Ticket Backend Microservices
# This script removes all Kubernetes resources

set -e

echo "🗑️  Starting Kubernetes cleanup for Ticket Backend Microservices..."
echo ""

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Function to delete resources
delete_resources() {
    echo -e "${YELLOW}Deleting all resources in namespace: ticket-backend...${NC}"
    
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
    echo -e "${YELLOW}Deleting namespace...${NC}"
    kubectl delete namespace ticket-backend --ignore-not-found=true
    
    echo -e "${GREEN}✅ Cleanup completed!${NC}"
}

# Confirmation prompt
read -p "Are you sure you want to delete all resources? (yes/no): " confirm
if [ "$confirm" != "yes" ]; then
    echo "Cleanup cancelled."
    exit 0
fi

delete_resources


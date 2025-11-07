#!/bin/bash

# Kubernetes Deployment Script for Ticket Backend Microservices
# This script applies all Kubernetes manifests in the correct order

set -e

echo "🚀 Starting Kubernetes deployment for Ticket Backend Microservices..."
echo ""

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Function to check if kubectl is available
check_kubectl() {
    if ! command -v kubectl &> /dev/null; then
        echo -e "${RED}❌ kubectl is not installed or not in PATH${NC}"
        exit 1
    fi
    echo -e "${GREEN}✅ kubectl found${NC}"
}

# Function to check cluster connectivity
check_cluster() {
    if ! kubectl cluster-info &> /dev/null; then
        echo -e "${RED}❌ Cannot connect to Kubernetes cluster${NC}"
        exit 1
    fi
    echo -e "${GREEN}✅ Connected to Kubernetes cluster${NC}"
}

# Function to apply manifests
apply_manifest() {
    local file=$1
    echo -e "${YELLOW}📄 Applying ${file}...${NC}"
    kubectl apply -f "$file"
}

# Main deployment process
main() {
    echo "Checking prerequisites..."
    check_kubectl
    check_cluster
    echo ""
    
    echo "📦 Step 1: Creating namespace..."
    apply_manifest namespace.yaml
    echo ""
    
    echo "🔐 Step 2: Creating secrets..."
    apply_manifest secrets.yaml
    echo ""
    
    echo "⚙️  Step 3: Creating configmaps..."
    apply_manifest configmap.yaml
    apply_manifest postgres-configmap.yaml
    echo ""
    
    echo "💾 Step 4: Creating PersistentVolumeClaim for PostgreSQL..."
    apply_manifest postgres-pvc.yaml
    echo ""
    
    echo "🐘 Step 5: Deploying PostgreSQL..."
    apply_manifest postgres-deployment.yaml
    apply_manifest postgres-service.yaml
    echo ""
    
    echo "⏳ Waiting for PostgreSQL to be ready..."
    kubectl wait --for=condition=ready pod -l app=postgres -n ticket-backend --timeout=300s
    echo ""
    
    echo "🔍 Step 6: Deploying Service Discovery (Eureka)..."
    apply_manifest service-discovery-deployment.yaml
    apply_manifest service-discovery-service.yaml
    echo ""
    
    echo "⏳ Waiting for Service Discovery to be ready..."
    kubectl wait --for=condition=ready pod -l app=service-discovery -n ticket-backend --timeout=300s
    echo ""
    
    echo "👤 Step 7: Deploying User Service..."
    apply_manifest user-service-deployment.yaml
    apply_manifest user-service-service.yaml
    echo ""
    
    echo "🎫 Step 8: Deploying Ticket Service..."
    apply_manifest ticket-service-deployment.yaml
    apply_manifest ticket-service-service.yaml
    echo ""
    
    echo "📋 Step 9: Deploying Assignment Service..."
    apply_manifest assignment-service-deployment.yaml
    apply_manifest assignment-service-service.yaml
    echo ""
    
    echo "📧 Step 10: Deploying Notification Service..."
    apply_manifest notification-service-deployment.yaml
    apply_manifest notification-service-service.yaml
    echo ""
    
    echo "📊 Step 11: Deploying Reporting Service..."
    apply_manifest reporting-service-deployment.yaml
    apply_manifest reporting-service-service.yaml
    echo ""
    
    echo "🚪 Step 12: Deploying API Gateway..."
    apply_manifest api-gateway-deployment.yaml
    apply_manifest api-gateway-service.yaml
    echo ""
    
    echo -e "${GREEN}✅ Deployment completed!${NC}"
    echo ""
    echo "📊 Checking deployment status..."
    kubectl get pods -n ticket-backend
    echo ""
    echo "📋 Service endpoints:"
    kubectl get services -n ticket-backend
    echo ""
    echo "💡 To view logs: kubectl logs -f <pod-name> -n ticket-backend"
    echo "💡 To check service discovery: kubectl port-forward svc/service-discovery 8761:8761 -n ticket-backend"
}

main "$@"


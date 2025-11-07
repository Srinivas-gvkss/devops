#!/bin/bash

# Complete Kubernetes Deployment Script
# Builds Docker images and deploys to Kubernetes

set -e

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

# Configuration
REGISTRY="${DOCKER_REGISTRY:-}"
IMAGE_TAG="${IMAGE_TAG:-latest}"
K8S_CONTEXT="${K8S_CONTEXT:-}"
MINIKUBE_MODE="${MINIKUBE_MODE:-false}"

# Get script directory
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_ROOT="$( cd "$SCRIPT_DIR/.." && pwd )"

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Kubernetes Deployment Script${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Check prerequisites
check_prerequisites() {
    echo -e "${YELLOW}Checking prerequisites...${NC}"
    
    if ! command -v docker &> /dev/null; then
        echo -e "${RED}❌ Docker is not installed${NC}"
        exit 1
    fi
    
    if ! command -v kubectl &> /dev/null; then
        echo -e "${RED}❌ kubectl is not installed${NC}"
        exit 1
    fi
    
    if ! docker info &> /dev/null; then
        echo -e "${RED}❌ Docker daemon is not running${NC}"
        exit 1
    fi
    
    if ! kubectl cluster-info &> /dev/null; then
        echo -e "${RED}❌ Cannot connect to Kubernetes cluster${NC}"
        exit 1
    fi
    
    echo -e "${GREEN}✅ Prerequisites check passed${NC}"
    echo ""
}

# Setup Minikube environment
setup_minikube() {
    if [ "$MINIKUBE_MODE" = "true" ] || command -v minikube &> /dev/null; then
        if command -v minikube &> /dev/null; then
            echo -e "${YELLOW}Configuring for Minikube...${NC}"
            eval $(minikube docker-env)
            echo -e "${GREEN}✅ Minikube Docker environment configured${NC}"
            echo ""
        fi
    fi
}

# Build images
build_images() {
    echo -e "${BLUE}Building Docker images...${NC}"
    echo ""
    
    cd "$PROJECT_ROOT"
    
    if [ -f "$SCRIPT_DIR/build-images.sh" ]; then
        REGISTRY="$REGISTRY" IMAGE_TAG="$IMAGE_TAG" bash "$SCRIPT_DIR/build-images.sh"
    else
        echo -e "${RED}❌ build-images.sh not found${NC}"
        exit 1
    fi
    
    echo ""
}

# Update Kubernetes manifests with image names
update_manifests() {
    echo -e "${YELLOW}Updating Kubernetes manifests with image names...${NC}"
    
    cd "$SCRIPT_DIR"
    
    # Update all deployment files
    for deployment in *-deployment.yaml; do
        if [ -f "$deployment" ]; then
            # Update image names if registry is specified
            if [ -n "$REGISTRY" ]; then
                sed -i.bak "s|image: ticket-backend-|image: ${REGISTRY}/ticket-backend-|g" "$deployment"
                rm -f "${deployment}.bak"
            fi
            
            # Update image tag
            sed -i.bak "s|:latest|:${IMAGE_TAG}|g" "$deployment"
            rm -f "${deployment}.bak"
        fi
    done
    
    echo -e "${GREEN}✅ Manifests updated${NC}"
    echo ""
}

# Deploy to Kubernetes
deploy_k8s() {
    echo -e "${BLUE}Deploying to Kubernetes...${NC}"
    echo ""
    
    cd "$SCRIPT_DIR"
    
    if [ -n "$K8S_CONTEXT" ]; then
        kubectl config use-context "$K8S_CONTEXT"
    fi
    
    if [ -f "$SCRIPT_DIR/kubectl-apply.sh" ]; then
        bash "$SCRIPT_DIR/kubectl-apply.sh"
    else
        echo -e "${RED}❌ kubectl-apply.sh not found${NC}"
        exit 1
    fi
}

# Main execution
main() {
    check_prerequisites
    setup_minikube
    build_images
    update_manifests
    deploy_k8s
    
    echo -e "${GREEN}========================================${NC}"
    echo -e "${GREEN}  Deployment Complete!${NC}"
    echo -e "${GREEN}========================================${NC}"
    echo ""
    echo "Next steps:"
    echo "  1. Check pod status: kubectl get pods -n ticket-backend"
    echo "  2. View logs: kubectl logs -f <pod-name> -n ticket-backend"
    echo "  3. Access services: kubectl port-forward svc/api-gateway 8082:8082 -n ticket-backend"
}

# Parse arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        --registry)
            REGISTRY="$2"
            shift 2
            ;;
        --tag)
            IMAGE_TAG="$2"
            shift 2
            ;;
        --context)
            K8S_CONTEXT="$2"
            shift 2
            ;;
        --minikube)
            MINIKUBE_MODE="true"
            shift
            ;;
        --help)
            echo "Usage: $0 [OPTIONS]"
            echo ""
            echo "Options:"
            echo "  --registry REGISTRY   Docker registry prefix"
            echo "  --tag TAG             Image tag (default: latest)"
            echo "  --context CONTEXT     Kubernetes context"
            echo "  --minikube            Enable Minikube mode"
            echo "  --help                Show this help"
            exit 0
            ;;
        *)
            echo "Unknown option: $1"
            exit 1
            ;;
    esac
done

main "$@"


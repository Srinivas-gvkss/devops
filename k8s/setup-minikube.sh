#!/bin/bash

# Minikube Setup Script
# Sets up Minikube environment and loads images

set -e

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_ROOT="$( cd "$SCRIPT_DIR/.." && pwd )"

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  Minikube Setup Script${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Check if minikube is installed
if ! command -v minikube &> /dev/null; then
    echo -e "${RED}❌ Minikube is not installed${NC}"
    echo "Install from: https://minikube.sigs.k8s.io/docs/start/"
    exit 1
fi

# Check if minikube is running
if ! minikube status &> /dev/null; then
    echo -e "${YELLOW}Minikube is not running. Starting Minikube...${NC}"
    minikube start
fi

echo -e "${GREEN}✅ Minikube is running${NC}"
echo ""

# Configure Docker to use Minikube's Docker daemon
echo -e "${YELLOW}Configuring Docker to use Minikube's Docker daemon...${NC}"
eval $(minikube docker-env)
echo -e "${GREEN}✅ Docker configured${NC}"
echo ""

# Build images
echo -e "${BLUE}Building Docker images in Minikube...${NC}"
echo ""
cd "$PROJECT_ROOT"
bash "$SCRIPT_DIR/build-images.sh"
echo ""

# Verify images
echo -e "${YELLOW}Verifying images in Minikube...${NC}"
minikube ssh -- docker images | grep ticket-backend || echo "No ticket-backend images found"
echo ""

# Update manifests to use local images (no registry prefix)
echo -e "${YELLOW}Updating Kubernetes manifests...${NC}"
cd "$SCRIPT_DIR"
for deployment in *-deployment.yaml; do
    if [ -f "$deployment" ]; then
        # Ensure no registry prefix
        sed -i.bak 's|image: .*/ticket-backend-|image: ticket-backend-|g' "$deployment"
        rm -f "${deployment}.bak"
    fi
done
echo -e "${GREEN}✅ Manifests updated${NC}"
echo ""

# Deploy
echo -e "${BLUE}Deploying to Minikube...${NC}"
echo ""
bash "$SCRIPT_DIR/kubectl-apply.sh"

echo ""
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  Minikube Setup Complete!${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""
echo "Useful commands:"
echo "  - View dashboard: minikube dashboard"
echo "  - Get service URL: minikube service api-gateway -n ticket-backend"
echo "  - Access via tunnel: minikube tunnel"


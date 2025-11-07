#!/bin/bash

# Docker Build Script for Ticket Backend Microservices
# Builds all Docker images for Kubernetes deployment

set -e

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configuration
REGISTRY="${DOCKER_REGISTRY:-}"
IMAGE_TAG="${IMAGE_TAG:-latest}"
BUILD_CONTEXT="."

# Services to build
SERVICES=(
    "service-discovery"
    "user-service"
    "ticket-service"
    "assignment-service"
    "notification-service"
    "reporting-service"
    "api-gateway"
)

# Function to build image
build_image() {
    local service=$1
    local dockerfile="./${service}/Dockerfile"
    local image_name="ticket-backend-${service}"
    
    if [ -n "$REGISTRY" ]; then
        image_name="${REGISTRY}/${image_name}"
    fi
    
    image_name="${image_name}:${IMAGE_TAG}"
    
    echo -e "${BLUE}🔨 Building ${service}...${NC}"
    echo -e "${YELLOW}   Image: ${image_name}${NC}"
    
    if [ ! -f "$dockerfile" ]; then
        echo -e "${RED}❌ Dockerfile not found: ${dockerfile}${NC}"
        return 1
    fi
    
    docker build -t "$image_name" -f "$dockerfile" "$BUILD_CONTEXT"
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✅ Successfully built ${service}${NC}"
        echo "   Image: ${image_name}"
    else
        echo -e "${RED}❌ Failed to build ${service}${NC}"
        return 1
    fi
}

# Main build process
main() {
    echo -e "${BLUE}========================================${NC}"
    echo -e "${BLUE}  Docker Build Script${NC}"
    echo -e "${BLUE}========================================${NC}"
    echo ""
    echo "Registry: ${REGISTRY:-<none>}"
    echo "Tag: ${IMAGE_TAG}"
    echo "Context: ${BUILD_CONTEXT}"
    echo ""
    
    # Check if Docker is available
    if ! command -v docker &> /dev/null; then
        echo -e "${RED}❌ Docker is not installed or not in PATH${NC}"
        exit 1
    fi
    
    # Check if Docker daemon is running
    if ! docker info &> /dev/null; then
        echo -e "${RED}❌ Docker daemon is not running${NC}"
        exit 1
    fi
    
    echo -e "${GREEN}✅ Docker is available${NC}"
    echo ""
    
    # Build all services
    failed_builds=()
    for service in "${SERVICES[@]}"; do
        if ! build_image "$service"; then
            failed_builds+=("$service")
        fi
        echo ""
    done
    
    # Summary
    echo -e "${BLUE}========================================${NC}"
    echo -e "${BLUE}  Build Summary${NC}"
    echo -e "${BLUE}========================================${NC}"
    
    if [ ${#failed_builds[@]} -eq 0 ]; then
        echo -e "${GREEN}✅ All images built successfully!${NC}"
        echo ""
        echo "Built images:"
        for service in "${SERVICES[@]}"; do
            local image_name="ticket-backend-${service}"
            if [ -n "$REGISTRY" ]; then
                image_name="${REGISTRY}/${image_name}"
            fi
            echo "  - ${image_name}:${IMAGE_TAG}"
        done
    else
        echo -e "${RED}❌ Some builds failed:${NC}"
        for service in "${failed_builds[@]}"; do
            echo "  - ${service}"
        done
        exit 1
    fi
}

# Parse command line arguments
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
            BUILD_CONTEXT="$2"
            shift 2
            ;;
        --help)
            echo "Usage: $0 [OPTIONS]"
            echo ""
            echo "Options:"
            echo "  --registry REGISTRY   Docker registry prefix (e.g., docker.io/username)"
            echo "  --tag TAG            Image tag (default: latest)"
            echo "  --context PATH       Build context path (default: current directory)"
            echo "  --help               Show this help message"
            echo ""
            echo "Environment variables:"
            echo "  DOCKER_REGISTRY      Docker registry prefix"
            echo "  IMAGE_TAG            Image tag"
            exit 0
            ;;
        *)
            echo "Unknown option: $1"
            echo "Use --help for usage information"
            exit 1
            ;;
    esac
done

main "$@"


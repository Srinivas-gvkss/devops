#!/bin/bash

# Complete 6-Step Docker to Kubernetes Workflow
# Implements the workflow from DOCKER_TO_KUBERNETES_WORKFLOW.md

set -e

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m'

# Configuration
REGISTRY="${DOCKER_REGISTRY:-}"
IMAGE_TAG="${IMAGE_TAG:-latest}"
PUSH_TO_REGISTRY="${PUSH_TO_REGISTRY:-false}"
NAMESPACE="${NAMESPACE:-ticket-backend}"
SCALE_REPLICAS="${SCALE_REPLICAS:-2}"

# Get script directory
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_ROOT="$( cd "$SCRIPT_DIR/.." && pwd )"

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

echo -e "${CYAN}========================================${NC}"
echo -e "${CYAN}  6-Step Docker to Kubernetes Workflow${NC}"
echo -e "${CYAN}========================================${NC}"
echo ""

# Step 1: Build Docker Image
step1_build_images() {
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${BLUE}Step 1️⃣ : Build Docker Images${NC}"
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo ""
    
    cd "$PROJECT_ROOT"
    
    for service in "${SERVICES[@]}"; do
        local dockerfile="./${service}/Dockerfile"
        local image_name="ticket-backend-${service}"
        
        if [ -n "$REGISTRY" ]; then
            image_name="${REGISTRY}/${image_name}"
        fi
        
        image_name="${image_name}:${IMAGE_TAG}"
        
        echo -e "${YELLOW}🔨 Building ${service}...${NC}"
        echo -e "   Image: ${image_name}"
        
        if [ ! -f "$dockerfile" ]; then
            echo -e "${RED}❌ Dockerfile not found: ${dockerfile}${NC}"
            return 1
        fi
        
        docker build -t "$image_name" -f "$dockerfile" .
        
        if [ $? -eq 0 ]; then
            echo -e "${GREEN}✅ ${service} built successfully${NC}"
        else
            echo -e "${RED}❌ Failed to build ${service}${NC}"
            return 1
        fi
        echo ""
    done
    
    echo -e "${GREEN}✅ Step 1 Complete: All Docker images built${NC}"
    echo ""
}

# Step 2: Push to Registry
step2_push_to_registry() {
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${BLUE}Step 2️⃣ : Push Docker Images to Registry${NC}"
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo ""
    
    if [ "$PUSH_TO_REGISTRY" != "true" ] && [ -z "$REGISTRY" ]; then
        echo -e "${YELLOW}⚠️  Skipping push (no registry specified or PUSH_TO_REGISTRY=false)${NC}"
        echo -e "${YELLOW}   Set REGISTRY and PUSH_TO_REGISTRY=true to push images${NC}"
        echo ""
        return 0
    fi
    
    if [ -z "$REGISTRY" ]; then
        echo -e "${RED}❌ REGISTRY not specified. Cannot push images.${NC}"
        echo -e "${YELLOW}   Set REGISTRY environment variable (e.g., docker.io/username)${NC}"
        return 1
    fi
    
    echo -e "${YELLOW}📤 Pushing images to registry: ${REGISTRY}${NC}"
    echo ""
    
    for service in "${SERVICES[@]}"; do
        local image_name="ticket-backend-${service}:${IMAGE_TAG}"
        local registry_image="${REGISTRY}/${image_name}"
        
        # Tag image if not already tagged
        if [ "$(docker images -q "$image_name" 2>/dev/null)" ]; then
            echo -e "${YELLOW}📦 Tagging ${image_name} as ${registry_image}...${NC}"
            docker tag "$image_name" "$registry_image"
        fi
        
        echo -e "${YELLOW}📤 Pushing ${registry_image}...${NC}"
        docker push "$registry_image"
        
        if [ $? -eq 0 ]; then
            echo -e "${GREEN}✅ ${service} pushed successfully${NC}"
        else
            echo -e "${RED}❌ Failed to push ${service}${NC}"
            return 1
        fi
        echo ""
    done
    
    echo -e "${GREEN}✅ Step 2 Complete: All images pushed to registry${NC}"
    echo ""
}

# Step 3: Create/Verify K8s Manifests
step3_create_manifests() {
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${BLUE}Step 3️⃣ : Create/Verify Kubernetes Manifests${NC}"
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo ""
    
    cd "$SCRIPT_DIR"
    
    # Required manifest files
    REQUIRED_MANIFESTS=(
        "namespace.yaml"
        "secrets.yaml"
        "configmap.yaml"
        "postgres-configmap.yaml"
        "postgres-pvc.yaml"
        "postgres-deployment.yaml"
        "postgres-service.yaml"
        "service-discovery-deployment.yaml"
        "service-discovery-service.yaml"
        "user-service-deployment.yaml"
        "user-service-service.yaml"
        "ticket-service-deployment.yaml"
        "ticket-service-service.yaml"
        "assignment-service-deployment.yaml"
        "assignment-service-service.yaml"
        "notification-service-deployment.yaml"
        "notification-service-service.yaml"
        "reporting-service-deployment.yaml"
        "reporting-service-service.yaml"
        "api-gateway-deployment.yaml"
        "api-gateway-service.yaml"
    )
    
    echo -e "${YELLOW}📋 Verifying Kubernetes manifests...${NC}"
    echo ""
    
    local missing_files=()
    for manifest in "${REQUIRED_MANIFESTS[@]}"; do
        if [ -f "$manifest" ]; then
            echo -e "${GREEN}✅ ${manifest}${NC}"
        else
            echo -e "${RED}❌ ${manifest} - MISSING${NC}"
            missing_files+=("$manifest")
        fi
    done
    
    if [ ${#missing_files[@]} -gt 0 ]; then
        echo ""
        echo -e "${RED}❌ Missing manifest files:${NC}"
        for file in "${missing_files[@]}"; do
            echo -e "${RED}   - ${file}${NC}"
        done
        return 1
    fi
    
    # Update image names in deployment files if registry is specified
    if [ -n "$REGISTRY" ]; then
        echo ""
        echo -e "${YELLOW}🔄 Updating image names in manifests...${NC}"
        for deployment in *-deployment.yaml; do
            if [ -f "$deployment" ]; then
                sed -i.bak "s|image: ticket-backend-|image: ${REGISTRY}/ticket-backend-|g" "$deployment" 2>/dev/null || true
                sed -i.bak "s|:latest|:${IMAGE_TAG}|g" "$deployment" 2>/dev/null || true
                rm -f "${deployment}.bak" 2>/dev/null || true
            fi
        done
        echo -e "${GREEN}✅ Manifests updated with registry and tag${NC}"
    fi
    
    echo ""
    echo -e "${GREEN}✅ Step 3 Complete: All Kubernetes manifests verified${NC}"
    echo ""
}

# Step 4: Deploy to Cluster
step4_deploy_to_cluster() {
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${BLUE}Step 4️⃣ : Deploy to Kubernetes Cluster${NC}"
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo ""
    
    cd "$SCRIPT_DIR"
    
    # Check kubectl
    if ! command -v kubectl &> /dev/null; then
        echo -e "${RED}❌ kubectl is not installed${NC}"
        return 1
    fi
    
    # Check cluster connectivity
    if ! kubectl cluster-info &> /dev/null; then
        echo -e "${RED}❌ Cannot connect to Kubernetes cluster${NC}"
        return 1
    fi
    
    echo -e "${YELLOW}🚀 Deploying to Kubernetes cluster...${NC}"
    echo ""
    
    # Deploy in order
    echo -e "${CYAN}1. Creating namespace...${NC}"
    kubectl apply -f namespace.yaml
    
    echo -e "${CYAN}2. Creating secrets...${NC}"
    kubectl apply -f secrets.yaml
    
    echo -e "${CYAN}3. Creating configmaps...${NC}"
    kubectl apply -f configmap.yaml
    kubectl apply -f postgres-configmap.yaml
    
    echo -e "${CYAN}4. Creating PostgreSQL storage...${NC}"
    kubectl apply -f postgres-pvc.yaml
    
    echo -e "${CYAN}5. Deploying PostgreSQL...${NC}"
    kubectl apply -f postgres-deployment.yaml
    kubectl apply -f postgres-service.yaml
    
    echo -e "${CYAN}6. Waiting for PostgreSQL to be ready...${NC}"
    kubectl wait --for=condition=ready pod -l app=postgres -n "$NAMESPACE" --timeout=300s || true
    
    echo -e "${CYAN}7. Deploying Service Discovery...${NC}"
    kubectl apply -f service-discovery-deployment.yaml
    kubectl apply -f service-discovery-service.yaml
    
    echo -e "${CYAN}8. Waiting for Service Discovery...${NC}"
    kubectl wait --for=condition=ready pod -l app=service-discovery -n "$NAMESPACE" --timeout=300s || true
    
    echo -e "${CYAN}9. Deploying microservices...${NC}"
    kubectl apply -f user-service-deployment.yaml
    kubectl apply -f user-service-service.yaml
    kubectl apply -f ticket-service-deployment.yaml
    kubectl apply -f ticket-service-service.yaml
    kubectl apply -f assignment-service-deployment.yaml
    kubectl apply -f assignment-service-service.yaml
    kubectl apply -f notification-service-deployment.yaml
    kubectl apply -f notification-service-service.yaml
    kubectl apply -f reporting-service-deployment.yaml
    kubectl apply -f reporting-service-service.yaml
    
    echo -e "${CYAN}10. Deploying API Gateway...${NC}"
    kubectl apply -f api-gateway-deployment.yaml
    kubectl apply -f api-gateway-service.yaml
    
    echo ""
    echo -e "${GREEN}✅ Step 4 Complete: Deployed to Kubernetes cluster${NC}"
    echo ""
}

# Step 5: Expose Services
step5_expose_services() {
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${BLUE}Step 5️⃣ : Expose Services${NC}"
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo ""
    
    echo -e "${YELLOW}📡 Checking service exposure...${NC}"
    echo ""
    
    # Wait a bit for services to be created
    sleep 5
    
    echo -e "${CYAN}Services in namespace ${NAMESPACE}:${NC}"
    kubectl get svc -n "$NAMESPACE"
    echo ""
    
    echo -e "${CYAN}Service endpoints:${NC}"
    for service in "${SERVICES[@]}"; do
        local service_name="$service"
        if kubectl get svc "$service_name" -n "$NAMESPACE" &>/dev/null; then
            local service_type=$(kubectl get svc "$service_name" -n "$NAMESPACE" -o jsonpath='{.spec.type}')
            echo -e "${GREEN}✅ ${service_name} (Type: ${service_type})${NC}"
        fi
    done
    
    echo ""
    echo -e "${YELLOW}💡 To access services:${NC}"
    echo -e "   API Gateway: kubectl port-forward svc/api-gateway 8082:8082 -n $NAMESPACE"
    echo -e "   Service Discovery: kubectl port-forward svc/service-discovery 8761:8761 -n $NAMESPACE"
    echo ""
    
    echo -e "${GREEN}✅ Step 5 Complete: Services exposed${NC}"
    echo ""
}

# Step 6: Monitor & Scale Pods
step6_monitor_and_scale() {
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${BLUE}Step 6️⃣ : Monitor & Scale Pods${NC}"
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo ""
    
    echo -e "${YELLOW}📊 Current pod status:${NC}"
    kubectl get pods -n "$NAMESPACE"
    echo ""
    
    echo -e "${YELLOW}📈 Scaling deployments to ${SCALE_REPLICAS} replicas...${NC}"
    for service in "${SERVICES[@]}"; do
        local deployment_name="$service"
        if kubectl get deployment "$deployment_name" -n "$NAMESPACE" &>/dev/null; then
            kubectl scale deployment "$deployment_name" --replicas="$SCALE_REPLICAS" -n "$NAMESPACE"
            echo -e "${GREEN}✅ Scaled ${deployment_name} to ${SCALE_REPLICAS} replicas${NC}"
        fi
    done
    echo ""
    
    echo -e "${YELLOW}⏳ Waiting for pods to be ready...${NC}"
    sleep 10
    
    echo -e "${CYAN}📊 Final pod status:${NC}"
    kubectl get pods -n "$NAMESPACE"
    echo ""
    
    echo -e "${CYAN}📈 Deployment status:${NC}"
    kubectl get deployments -n "$NAMESPACE"
    echo ""
    
    echo -e "${YELLOW}💡 Useful monitoring commands:${NC}"
    echo -e "   Watch pods: kubectl get pods -n $NAMESPACE -w"
    echo -e "   View logs: kubectl logs -f deployment/<deployment-name> -n $NAMESPACE"
    echo -e "   Describe pod: kubectl describe pod <pod-name> -n $NAMESPACE"
    echo -e "   Scale service: kubectl scale deployment <deployment-name> --replicas=N -n $NAMESPACE"
    echo ""
    
    echo -e "${GREEN}✅ Step 6 Complete: Monitoring and scaling configured${NC}"
    echo ""
}

# Main execution
main() {
    step1_build_images
    step2_push_to_registry
    step3_create_manifests
    step4_deploy_to_cluster
    step5_expose_services
    step6_monitor_and_scale
    
    echo -e "${GREEN}========================================${NC}"
    echo -e "${GREEN}  ✅ All 6 Steps Completed Successfully!${NC}"
    echo -e "${GREEN}========================================${NC}"
    echo ""
    echo -e "${CYAN}🎉 Your application is now deployed to Kubernetes!${NC}"
    echo ""
    echo -e "${YELLOW}Next steps:${NC}"
    echo -e "  1. Check pod status: kubectl get pods -n $NAMESPACE"
    echo -e "  2. View service logs: kubectl logs -f deployment/user-service -n $NAMESPACE"
    echo -e "  3. Access API Gateway: kubectl port-forward svc/api-gateway 8082:8082 -n $NAMESPACE"
    echo -e "  4. Monitor services: kubectl get all -n $NAMESPACE"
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
        --push)
            PUSH_TO_REGISTRY="true"
            shift
            ;;
        --namespace)
            NAMESPACE="$2"
            shift 2
            ;;
        --replicas)
            SCALE_REPLICAS="$2"
            shift 2
            ;;
        --help)
            echo "Usage: $0 [OPTIONS]"
            echo ""
            echo "Options:"
            echo "  --registry REGISTRY   Docker registry prefix (e.g., docker.io/username)"
            echo "  --tag TAG             Image tag (default: latest)"
            echo "  --push                Push images to registry (requires --registry)"
            echo "  --namespace NAMESPACE Kubernetes namespace (default: ticket-backend)"
            echo "  --replicas N          Number of replicas per service (default: 2)"
            echo "  --help                Show this help"
            echo ""
            echo "Environment variables:"
            echo "  DOCKER_REGISTRY       Docker registry prefix"
            echo "  IMAGE_TAG             Image tag"
            echo "  PUSH_TO_REGISTRY      Set to 'true' to push images"
            exit 0
            ;;
        *)
            echo "Unknown option: $1"
            exit 1
            ;;
    esac
done

main "$@"


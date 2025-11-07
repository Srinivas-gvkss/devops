# Kubernetes Deployment Guide for Ticket Backend Microservices

This directory contains all Kubernetes manifests and scripts needed to deploy the Ticket Backend microservices to a Kubernetes cluster.

## 📋 Prerequisites

1. **Kubernetes Cluster**: Minikube, Docker Desktop Kubernetes, or any cloud Kubernetes cluster
2. **kubectl**: Kubernetes command-line tool installed and configured
3. **Docker Images**: All microservice images must be built and available in your cluster's registry

## 🏗️ Architecture Overview

The deployment includes:
- **PostgreSQL**: Database with persistent storage
- **Service Discovery**: Eureka server for service registration
- **Microservices**:
  - User Service (port 8080)
  - Ticket Service (port 8083)
  - Assignment Service (port 8086)
  - Notification Service (port 8084)
  - Reporting Service (port 8085)
- **API Gateway**: Entry point (port 8082)

## 📦 Building Docker Images

### Option 1: Automated Build Scripts (Recommended)

**Linux/Mac:**
```bash
cd k8s
chmod +x build-images.sh
./build-images.sh

# With custom registry
./build-images.sh --registry docker.io/yourusername --tag v1.0.0
```

**Windows (PowerShell):**
```powershell
cd k8s
.\build-images.ps1

# With custom registry
$env:DOCKER_REGISTRY="docker.io/yourusername"
$env:IMAGE_TAG="v1.0.0"
.\build-images.ps1
```

### Option 2: Manual Build

Build images individually:
```bash
# From project root
docker build -t ticket-backend-service-discovery:latest -f service-discovery/Dockerfile .
docker build -t ticket-backend-user-service:latest -f user-service/Dockerfile .
docker build -t ticket-backend-ticket-service:latest -f ticket-service/Dockerfile .
docker build -t ticket-backend-assignment-service:latest -f assignment-service/Dockerfile .
docker build -t ticket-backend-notification-service:latest -f notification-service/Dockerfile .
docker build -t ticket-backend-reporting-service:latest -f reporting-service/Dockerfile .
docker build -t ticket-backend-api-gateway:latest -f api-gateway/Dockerfile .
```

**For remote registry:**
```bash
# Tag and push
docker tag ticket-backend-user-service:latest your-registry/ticket-backend-user-service:latest
docker push your-registry/ticket-backend-user-service:latest
```

## 🚀 Quick Start

### Option 0: Complete 6-Step Workflow (Recommended)

**Linux/Mac:**
```bash
cd k8s
chmod +x workflow-6-steps.sh
./workflow-6-steps.sh

# With registry push
./workflow-6-steps.sh --registry docker.io/yourusername --tag v1.0.0 --push
```

**Windows (PowerShell):**
```powershell
cd k8s
.\workflow-6-steps.ps1

# With registry push
.\workflow-6-steps.ps1 --registry docker.io/yourusername --tag v1.0.0 --push
```

This script implements the complete workflow:
1. ✅ Build Docker Images
2. ✅ Push to Registry (optional)
3. ✅ Create/Verify K8s Manifests
4. ✅ Deploy to Cluster
5. ✅ Expose Services
6. ✅ Monitor & Scale Pods

See [DOCKER_TO_KUBERNETES_WORKFLOW.md](./DOCKER_TO_KUBERNETES_WORKFLOW.md) for details.

### Option 1: Complete Automated Deployment (Build + Deploy)

**Linux/Mac:**
```bash
cd k8s
chmod +x build-and-deploy.sh build-images.sh kubectl-apply.sh
./build-and-deploy.sh

# For Minikube
./setup-minikube.sh

# With custom registry
./build-and-deploy.sh --registry docker.io/yourusername --tag v1.0.0
```

**Windows (PowerShell):**
```powershell
cd k8s
.\build-and-deploy.ps1

# For Minikube
.\setup-minikube.ps1

# With custom registry
.\build-and-deploy.ps1 --registry docker.io/yourusername --tag v1.0.0
```

### Option 2: Build Images First, Then Deploy

**Step 1: Build Images**
```bash
cd k8s
./build-images.sh  # or .\build-images.ps1 on Windows
```

**Step 2: Deploy to Kubernetes**
```bash
# Linux/Mac
./kubectl-apply.sh

# Windows
.\kubectl-apply.ps1
```

### Option 3: Manual Deployment (Images Already Built)

Deploy resources in order:

```bash
# 1. Create namespace
kubectl apply -f namespace.yaml

# 2. Create secrets
kubectl apply -f secrets.yaml

# 3. Create configmaps
kubectl apply -f configmap.yaml
kubectl apply -f postgres-configmap.yaml

# 4. Create PVC
kubectl apply -f postgres-pvc.yaml

# 5. Deploy PostgreSQL
kubectl apply -f postgres-deployment.yaml
kubectl apply -f postgres-service.yaml

# Wait for PostgreSQL to be ready
kubectl wait --for=condition=ready pod -l app=postgres -n ticket-backend --timeout=300s

# 6. Deploy Service Discovery
kubectl apply -f service-discovery-deployment.yaml
kubectl apply -f service-discovery-service.yaml

# Wait for Service Discovery
kubectl wait --for=condition=ready pod -l app=service-discovery -n ticket-backend --timeout=300s

# 7. Deploy all microservices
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

# 8. Deploy API Gateway
kubectl apply -f api-gateway-deployment.yaml
kubectl apply -f api-gateway-service.yaml
```

## 🔍 Verification

### Check Pod Status
```bash
kubectl get pods -n ticket-backend
```

### Check Services
```bash
kubectl get services -n ticket-backend
```

### Check Logs
```bash
# View logs for a specific pod
kubectl logs -f <pod-name> -n ticket-backend

# View logs for a deployment
kubectl logs -f deployment/user-service -n ticket-backend
```

### Access Services

**Service Discovery (Eureka Dashboard):**
```bash
kubectl port-forward svc/service-discovery 8761:8761 -n ticket-backend
# Then open http://localhost:8761 in browser
```

**API Gateway:**
```bash
# If using LoadBalancer, get external IP:
kubectl get svc api-gateway -n ticket-backend

# If using NodePort or port-forward:
kubectl port-forward svc/api-gateway 8082:8082 -n ticket-backend
# Then access http://localhost:8082
```

## 🔧 Configuration

### Updating Image Names

If using a different registry, update image names in all deployment files:
```yaml
image: your-registry/ticket-backend-user-service:latest
```

### Modifying Resource Limits

Edit deployment files to adjust CPU/memory limits:
```yaml
resources:
  requests:
    memory: "512Mi"
    cpu: "250m"
  limits:
    memory: "1Gi"
    cpu: "500m"
```

### Changing Storage Class

Edit `postgres-pvc.yaml` to use a different storage class:
```yaml
storageClassName: your-storage-class
```

### Updating Secrets

For production, update secrets:
```bash
kubectl create secret generic ticket-backend-secrets \
  --from-literal=POSTGRES_PASSWORD='your-secure-password' \
  --from-literal=JWT_SECRET='your-jwt-secret' \
  --namespace=ticket-backend \
  --dry-run=client -o yaml | kubectl apply -f -
```

## 🗑️ Cleanup

**Linux/Mac:**
```bash
./kubectl-delete.sh
```

**Windows (PowerShell):**
```powershell
.\kubectl-delete.ps1
```

**Manual cleanup:**
```bash
kubectl delete namespace ticket-backend
```

## 📊 Service Endpoints

| Service | Port | ClusterIP | External Access |
|---------|------|-----------|-----------------|
| PostgreSQL | 5432 | postgres:5432 | Port-forward |
| Service Discovery | 8761 | service-discovery:8761 | Port-forward |
| User Service | 8080 | user-service:8080 | Via Gateway |
| Ticket Service | 8083 | ticket-service:8083 | Via Gateway |
| Assignment Service | 8086 | assignment-service:8086 | Via Gateway |
| Notification Service | 8084 | notification-service:8084 | Via Gateway |
| Reporting Service | 8085 | reporting-service:8085 | Via Gateway |
| API Gateway | 8082 | api-gateway:8082 | LoadBalancer/NodePort |

## 🔐 Security Notes

1. **Secrets**: Update `secrets.yaml` with production credentials
2. **Network Policies**: Consider adding NetworkPolicy resources for additional security
3. **RBAC**: Set up proper Role-Based Access Control for production
4. **TLS**: Configure TLS certificates for production deployments
5. **Image Scanning**: Scan Docker images for vulnerabilities before deployment

## 🐛 Troubleshooting

### Pods Not Starting
```bash
# Check pod status
kubectl describe pod <pod-name> -n ticket-backend

# Check events
kubectl get events -n ticket-backend --sort-by='.lastTimestamp'
```

### Database Connection Issues
```bash
# Check PostgreSQL logs
kubectl logs -f deployment/postgres -n ticket-backend

# Verify database is accessible
kubectl exec -it deployment/postgres -n ticket-backend -- psql -U postgres -l
```

### Service Discovery Issues
```bash
# Check Eureka logs
kubectl logs -f deployment/service-discovery -n ticket-backend

# Verify service registration
kubectl port-forward svc/service-discovery 8761:8761 -n ticket-backend
# Then check http://localhost:8761
```

### Image Pull Errors
- Ensure images are built and available in your cluster's registry
- Check image pull policy (set to `IfNotPresent` for local development)
- Verify image names match deployment files

## 📝 Notes

- **Replicas**: Microservices are configured with 2 replicas each for high availability
- **Health Checks**: All services include liveness and readiness probes
- **Storage**: PostgreSQL uses PersistentVolumeClaim for data persistence
- **Service Discovery**: Services register with Eureka automatically on startup
- **Startup Order**: PostgreSQL → Service Discovery → Microservices → API Gateway

## 🔄 Rolling Updates

To update a service:
```bash
# Update image
kubectl set image deployment/user-service user-service=your-registry/ticket-backend-user-service:v2 -n ticket-backend

# Check rollout status
kubectl rollout status deployment/user-service -n ticket-backend

# Rollback if needed
kubectl rollout undo deployment/user-service -n ticket-backend
```

## 📚 Additional Resources

### Project Documentation
- [DOCKER_TO_KUBERNETES_WORKFLOW.md](./DOCKER_TO_KUBERNETES_WORKFLOW.md) - Conceptual guide: Docker to Kubernetes workflow
- [QUICK_START.md](./QUICK_START.md) - Quick reference for deployment commands
- [PRODUCTION_DEPLOYMENT.md](./PRODUCTION_DEPLOYMENT.md) - Production deployment guide
- [KUBECTL_COMMANDS.md](./KUBECTL_COMMANDS.md) - kubectl command reference

### External Resources
- [Kubernetes Documentation](https://kubernetes.io/docs/)
- [kubectl Cheat Sheet](https://kubernetes.io/docs/reference/kubectl/cheatsheet/)
- [Spring Cloud Kubernetes](https://spring.io/projects/spring-cloud-kubernetes)


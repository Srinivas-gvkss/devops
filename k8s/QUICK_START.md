# Kubernetes Deployment - Quick Reference

## 📁 Files Overview

### Core Manifests
- `namespace.yaml` - Namespace definition
- `configmap.yaml` - Application configuration
- `secrets.yaml` - Sensitive data (⚠️ update for production!)
- `postgres-configmap.yaml` - Database initialization script
- `postgres-pvc.yaml` - Persistent volume claim

### Database
- `postgres-deployment.yaml` - PostgreSQL deployment
- `postgres-service.yaml` - PostgreSQL service

### Service Discovery
- `service-discovery-deployment.yaml` - Eureka server
- `service-discovery-service.yaml` - Eureka service

### Microservices (each has deployment + service)
- `user-service-*.yaml`
- `ticket-service-*.yaml`
- `assignment-service-*.yaml`
- `notification-service-*.yaml`
- `reporting-service-*.yaml`
- `api-gateway-*.yaml`

### Scripts

**Complete Workflow:**
- `workflow-6-steps.sh` / `workflow-6-steps.ps1` - Complete 6-step workflow (recommended)

**Build Scripts:**
- `build-images.sh` / `build-images.ps1` - Build all Docker images
- `build-and-deploy.sh` / `build-and-deploy.ps1` - Build images and deploy

**Deployment Scripts:**
- `kubectl-apply.sh` / `kubectl-apply.ps1` - Deploy to Kubernetes
- `kubectl-delete.sh` / `kubectl-delete.ps1` - Cleanup/delete everything

**Minikube Scripts:**
- `setup-minikube.sh` / `setup-minikube.ps1` - Complete Minikube setup

### Documentation
- `README.md` - Complete deployment guide
- `PRODUCTION_DEPLOYMENT.md` - Production deployment guide
- `KUBECTL_COMMANDS.md` - Quick kubectl reference

## 🚀 Quick Start Commands

### Complete 6-Step Workflow (Recommended)

**Linux/Mac:**
```bash
cd k8s
chmod +x workflow-6-steps.sh
./workflow-6-steps.sh
```

**Windows:**
```powershell
cd k8s
.\workflow-6-steps.ps1
```

This runs all 6 steps automatically. See [DOCKER_TO_KUBERNETES_WORKFLOW.md](./DOCKER_TO_KUBERNETES_WORKFLOW.md) for details.

### Build Images
```bash
# Linux/Mac
./build-images.sh

# Windows
.\build-images.ps1
```

### Deploy Everything (Build + Deploy)
```bash
# Linux/Mac
./build-and-deploy.sh

# Windows
.\build-and-deploy.ps1

# Minikube
./setup-minikube.sh  # or .\setup-minikube.ps1
```

### Deploy Only (Images Already Built)
```bash
# Linux/Mac
./kubectl-apply.sh

# Windows
.\kubectl-apply.ps1
```

### Cleanup
```bash
# Linux/Mac
./kubectl-delete.sh

# Windows
.\kubectl-delete.ps1
```

## 🔧 Common Tasks

### Check Status
```bash
kubectl get pods -n ticket-backend
kubectl get svc -n ticket-backend
```

### View Logs
```bash
kubectl logs -f deployment/user-service -n ticket-backend
```

### Port Forward
```bash
# API Gateway
kubectl port-forward svc/api-gateway 8082:8082 -n ticket-backend

# Service Discovery
kubectl port-forward svc/service-discovery 8761:8761 -n ticket-backend
```

### Scale Service
```bash
kubectl scale deployment user-service --replicas=3 -n ticket-backend
```

## 📝 Notes

- All scripts support both Linux/Mac (bash) and Windows (PowerShell)
- Default image tag is `latest` - change for production!
- Secrets are set to default values - **MUST update for production!**
- Storage class defaults to `standard` - adjust for your cluster
- All services configured with 2 replicas for HA

## 🔐 Security Checklist

- [ ] Update `secrets.yaml` with production passwords
- [ ] Use strong JWT secret (512+ bits)
- [ ] Configure image pull secrets if using private registry
- [ ] Update image tags to version numbers
- [ ] Review and adjust resource limits
- [ ] Configure network policies
- [ ] Set up SSL/TLS certificates
- [ ] Enable RBAC if needed

## 📚 Documentation

- See `README.md` for detailed deployment instructions
- See `DOCKER_TO_KUBERNETES_WORKFLOW.md` for conceptual Docker to Kubernetes workflow guide
- See `PRODUCTION_DEPLOYMENT.md` for production setup
- See `KUBECTL_COMMANDS.md` for kubectl command reference


# Production Deployment Guide

This guide covers deploying the Ticket Backend microservices to a production Kubernetes cluster.

## 🎯 Prerequisites

1. **Kubernetes Cluster** (1.24+)
   - Cloud provider (AWS EKS, GCP GKE, Azure AKS)
   - Or self-managed cluster with proper configuration

2. **Container Registry**
   - Docker Hub, AWS ECR, GCP GCR, Azure Container Registry, or private registry
   - Push access configured

3. **kubectl** configured and connected to your cluster

4. **Production Secrets** prepared (see Security section)

## 🔐 Security Configuration

### 1. Update Secrets

**⚠️ CRITICAL**: Never use default secrets in production!

Update `secrets.yaml` with production values:

```bash
# Create production secrets
kubectl create secret generic ticket-backend-secrets \
  --from-literal=POSTGRES_PASSWORD='<strong-random-password>' \
  --from-literal=JWT_SECRET='<strong-random-jwt-secret-512-bits>' \
  --namespace=ticket-backend \
  --dry-run=client -o yaml > secrets-production.yaml

# Review and apply
kubectl apply -f secrets-production.yaml
```

**Password Requirements:**
- PostgreSQL password: Minimum 16 characters, mixed case, numbers, symbols
- JWT Secret: Minimum 512 bits (64 characters) for HS512 algorithm

### 2. Configure Image Pull Secrets

If using a private registry:

```bash
# Create registry secret
kubectl create secret docker-registry regcred \
  --docker-server=<your-registry> \
  --docker-username=<username> \
  --docker-password=<password> \
  --docker-email=<email> \
  --namespace=ticket-backend

# Update deployments to use imagePullSecrets
# Add to each deployment spec.template.spec:
imagePullSecrets:
  - name: regcred
```

### 3. Network Policies

Consider adding NetworkPolicy resources to restrict pod-to-pod communication:

```yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: ticket-backend-policy
  namespace: ticket-backend
spec:
  podSelector: {}
  policyTypes:
  - Ingress
  - Egress
  ingress:
  - from:
    - namespaceSelector:
        matchLabels:
          name: ingress-nginx
  egress:
  - to:
    - podSelector:
        matchLabels:
          app: postgres
    ports:
    - protocol: TCP
      port: 5432
  - to:
    - podSelector:
        matchLabels:
          app: service-discovery
    ports:
    - protocol: TCP
      port: 8761
```

## 📦 Building and Pushing Images

### 1. Build Images with Production Tags

```bash
cd k8s

# Build with version tag
./build-images.sh --registry your-registry.com/ticketing \
                  --tag v1.0.0

# Or PowerShell
.\build-images.ps1 --registry your-registry.com/ticketing --tag v1.0.0
```

### 2. Push to Registry

```bash
# Login to registry
docker login your-registry.com

# Push all images
docker push your-registry.com/ticketing/ticket-backend-service-discovery:v1.0.0
docker push your-registry.com/ticketing/ticket-backend-user-service:v1.0.0
docker push your-registry.com/ticketing/ticket-backend-ticket-service:v1.0.0
docker push your-registry.com/ticketing/ticket-backend-assignment-service:v1.0.0
docker push your-registry.com/ticketing/ticket-backend-notification-service:v1.0.0
docker push your-registry.com/ticketing/ticket-backend-reporting-service:v1.0.0
docker push your-registry.com/ticketing/ticket-backend-api-gateway:v1.0.0
```

### 3. Update Deployment Manifests

Update image names in all deployment files:

```bash
# Update all deployments
cd k8s
sed -i 's|image: ticket-backend-|image: your-registry.com/ticketing/ticket-backend-|g' *-deployment.yaml
sed -i 's|:latest|:v1.0.0|g' *-deployment.yaml
```

## 🚀 Deployment Steps

### 1. Create Namespace

```bash
kubectl apply -f namespace.yaml
```

### 2. Create Secrets and ConfigMaps

```bash
kubectl apply -f secrets.yaml  # Use production secrets!
kubectl apply -f configmap.yaml
kubectl apply -f postgres-configmap.yaml
```

### 3. Create Persistent Volume Claim

```bash
kubectl apply -f postgres-pvc.yaml
```

**Note**: Adjust `storageClassName` in `postgres-pvc.yaml` based on your cluster's storage provisioner.

### 4. Deploy Database

```bash
kubectl apply -f postgres-deployment.yaml
kubectl apply -f postgres-service.yaml

# Wait for PostgreSQL to be ready
kubectl wait --for=condition=ready pod -l app=postgres \
  -n ticket-backend --timeout=300s
```

### 5. Deploy Service Discovery

```bash
kubectl apply -f service-discovery-deployment.yaml
kubectl apply -f service-discovery-service.yaml

# Wait for service discovery
kubectl wait --for=condition=ready pod -l app=service-discovery \
  -n ticket-backend --timeout=300s
```

### 6. Deploy Microservices

```bash
# Deploy all services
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
```

### 7. Deploy API Gateway

```bash
kubectl apply -f api-gateway-deployment.yaml
kubectl apply -f api-gateway-service.yaml
```

## 🌐 Exposing Services

### Option 1: LoadBalancer (Cloud Providers)

The API Gateway service is already configured as LoadBalancer. Get the external IP:

```bash
kubectl get svc api-gateway -n ticket-backend
```

### Option 2: Ingress Controller

Create an Ingress resource:

```yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: ticket-backend-ingress
  namespace: ticket-backend
  annotations:
    kubernetes.io/ingress.class: nginx
    cert-manager.io/cluster-issuer: letsencrypt-prod
spec:
  tls:
  - hosts:
    - api.yourdomain.com
    secretName: ticket-backend-tls
  rules:
  - host: api.yourdomain.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: api-gateway
            port:
              number: 8082
```

Apply:
```bash
kubectl apply -f ingress.yaml
```

### Option 3: NodePort

Update `api-gateway-service.yaml`:

```yaml
spec:
  type: NodePort
  ports:
  - port: 8082
    targetPort: 8082
    nodePort: 30082
```

## 📊 Monitoring and Logging

### 1. Resource Limits

Update resource limits in deployment files based on your requirements:

```yaml
resources:
  requests:
    memory: "1Gi"
    cpu: "500m"
  limits:
    memory: "2Gi"
    cpu: "1000m"
```

### 2. Health Checks

Health checks are already configured. Monitor:

```bash
# Check pod health
kubectl get pods -n ticket-backend

# View events
kubectl get events -n ticket-backend --sort-by='.lastTimestamp'

# Check logs
kubectl logs -f deployment/user-service -n ticket-backend
```

### 3. Metrics and Monitoring

Consider integrating:
- Prometheus for metrics collection
- Grafana for visualization
- ELK Stack or Loki for log aggregation

## 🔄 Rolling Updates

### Update a Service

```bash
# Update image
kubectl set image deployment/user-service \
  user-service=your-registry.com/ticketing/ticket-backend-user-service:v1.0.1 \
  -n ticket-backend

# Monitor rollout
kubectl rollout status deployment/user-service -n ticket-backend

# Rollback if needed
kubectl rollout undo deployment/user-service -n ticket-backend
```

## 🗄️ Database Backup

### Manual Backup

```bash
# Create backup
kubectl exec -it deployment/postgres -n ticket-backend -- \
  pg_dumpall -U postgres > backup.sql

# Restore
kubectl exec -i deployment/postgres -n ticket-backend -- \
  psql -U postgres < backup.sql
```

### Automated Backups

Consider using:
- Velero for full cluster backups
- PostgreSQL operators with built-in backup
- CronJob-based backup scripts

## 🧪 Testing Production Deployment

### 1. Verify Pods

```bash
kubectl get pods -n ticket-backend
# All pods should be Running and Ready
```

### 2. Check Services

```bash
kubectl get svc -n ticket-backend
```

### 3. Test Endpoints

```bash
# Port forward API Gateway
kubectl port-forward svc/api-gateway 8082:8082 -n ticket-backend

# Test health endpoint
curl http://localhost:8082/actuator/health

# Test service discovery
kubectl port-forward svc/service-discovery 8761:8761 -n ticket-backend
curl http://localhost:8761
```

## 🚨 Troubleshooting

### Pods Not Starting

```bash
# Describe pod
kubectl describe pod <pod-name> -n ticket-backend

# Check logs
kubectl logs <pod-name> -n ticket-backend

# Check events
kubectl get events -n ticket-backend --sort-by='.lastTimestamp'
```

### Image Pull Errors

```bash
# Verify image exists
docker pull your-registry.com/ticketing/ticket-backend-user-service:v1.0.0

# Check image pull secrets
kubectl get secret regcred -n ticket-backend -o yaml
```

### Database Connection Issues

```bash
# Check PostgreSQL logs
kubectl logs -f deployment/postgres -n ticket-backend

# Verify database connectivity
kubectl exec -it deployment/postgres -n ticket-backend -- \
  psql -U postgres -l
```

## 📝 Maintenance Checklist

- [ ] Secrets updated with production values
- [ ] Images tagged with version numbers
- [ ] Images pushed to registry
- [ ] Image pull secrets configured (if private registry)
- [ ] Storage class configured correctly
- [ ] Resource limits adjusted for production
- [ ] Ingress/LoadBalancer configured
- [ ] SSL/TLS certificates configured
- [ ] Monitoring and logging configured
- [ ] Backup strategy implemented
- [ ] Network policies configured
- [ ] RBAC configured (if needed)

## 🔄 CI/CD Integration

### GitHub Actions Example

```yaml
name: Build and Deploy
on:
  push:
    tags:
      - 'v*'

jobs:
  build-and-deploy:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      
      - name: Build Docker images
        run: |
          cd k8s
          ./build-images.sh --registry ${{ secrets.REGISTRY }} --tag ${{ github.ref_name }}
      
      - name: Push to registry
        run: |
          docker login -u ${{ secrets.REGISTRY_USER }} -p ${{ secrets.REGISTRY_PASS }} ${{ secrets.REGISTRY }}
          docker push ${{ secrets.REGISTRY }}/ticket-backend-*:${{ github.ref_name }}
      
      - name: Deploy to Kubernetes
        run: |
          kubectl set image deployment/user-service user-service=${{ secrets.REGISTRY }}/ticket-backend-user-service:${{ github.ref_name }} -n ticket-backend
          # Repeat for other services
```

## 📚 Additional Resources

- [Kubernetes Production Best Practices](https://kubernetes.io/docs/setup/best-practices/)
- [Container Security](https://kubernetes.io/docs/concepts/security/pod-security-standards/)
- [Resource Management](https://kubernetes.io/docs/concepts/configuration/manage-resources-containers/)


# Kubernetes Quick Reference - kubectl Commands

## 🚀 Deployment Commands

### Deploy Everything (PowerShell)
```powershell
.\kubectl-apply.ps1
```

### Deploy Everything (Bash/Linux/Mac)
```bash
./kubectl-apply.sh
```

## 📊 Status & Monitoring

### Check All Pods
```bash
kubectl get pods -n ticket-backend
```

### Check All Services
```bash
kubectl get services -n ticket-backend
```

### View Pod Logs
```bash
kubectl logs -f <pod-name> -n ticket-backend
```

## 🌐 Accessing Services

### Port Forward Service Discovery (Eureka)
```bash
kubectl port-forward svc/service-discovery 8761:8761 -n ticket-backend
```

### Port Forward API Gateway
```bash
kubectl port-forward svc/api-gateway 8082:8082 -n ticket-backend
```

## 🗑️ Cleanup

### Delete Everything (PowerShell)
```powershell
.\kubectl-delete.ps1
```

### Delete Everything (Bash)
```bash
./kubectl-delete.sh
```


# Docker to Kubernetes Workflow Guide

This guide explains the conceptual workflow of moving from Docker containers to Kubernetes deployment.

## ✅ After Docker, What Kubernetes Does

Once you containerize your app with Docker (Dockerfile → image → container), the next steps in Kubernetes are:

## 1️⃣ Push Docker Image to Registry

Examples: Docker Hub, ECR, GCR, Harbor

```bash
docker build -t myapp:v1 .
docker tag myapp:v1 myrepo/myapp:v1
docker push myrepo/myapp:v1
```

## 2️⃣ Create Kubernetes YAML Manifests

These files tell Kubernetes how to run your Docker container.

### Example Deployment.yaml:

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: myapp
spec:
  replicas: 2
  selector:
    matchLabels:
      app: myapp
  template:
    metadata:
      labels:
        app: myapp
    spec:
      containers:
      - name: myapp
        image: myrepo/myapp:v1
        ports:
        - containerPort: 8080
```

## 3️⃣ Apply Deployment

```bash
kubectl apply -f Deployment.yaml
```

## 4️⃣ Expose the App (Service)

```yaml
apiVersion: v1
kind: Service
metadata:
  name: myapp-service
spec:
  type: NodePort
  selector:
    app: myapp
  ports:
  - port: 80
    targetPort: 8080
    nodePort: 30080
```

Apply:

```bash
kubectl apply -f Service.yaml
```

## 5️⃣ Verify Pods and Service

```bash
kubectl get pods
kubectl get svc
kubectl describe pod <pod-name>
```

## ✅ Flow Summary

| Step | What you do |
|------|-------------|
| 1 | Build Docker Image |
| 2 | Push to Registry |
| 3 | Create K8s manifests |
| 4 | Deploy to cluster |
| 5 | Expose service |
| 6 | Monitor & scale pods |

## 🚀 Automated Implementation

This workflow is fully automated with ready-to-use scripts:

### Linux/Mac (Bash)
```bash
cd k8s
chmod +x workflow-6-steps.sh
./workflow-6-steps.sh

# With registry push
./workflow-6-steps.sh --registry docker.io/yourusername --tag v1.0.0 --push

# Custom namespace and replicas
./workflow-6-steps.sh --namespace my-namespace --replicas 3
```

### Windows (PowerShell)
```powershell
cd k8s
.\workflow-6-steps.ps1

# With registry push
.\workflow-6-steps.ps1 --registry docker.io/yourusername --tag v1.0.0 --push

# Custom namespace and replicas
.\workflow-6-steps.ps1 --namespace my-namespace --replicas 3
```

### Script Options

| Option | Description | Example |
|--------|-------------|---------|
| `--registry` | Docker registry prefix | `docker.io/username` |
| `--tag` | Image tag | `v1.0.0` |
| `--push` | Push images to registry | (flag) |
| `--namespace` | Kubernetes namespace | `ticket-backend` |
| `--replicas` | Number of replicas per service | `3` |
| `--help` | Show help message | (flag) |

### Environment Variables

You can also use environment variables:
```bash
export DOCKER_REGISTRY="docker.io/yourusername"
export IMAGE_TAG="v1.0.0"
export PUSH_TO_REGISTRY="true"
export NAMESPACE="ticket-backend"
export SCALE_REPLICAS="2"

./workflow-6-steps.sh
```

## 📌 Modern Note

Kubernetes no longer requires Docker runtime; it supports containerd, CRI-O, etc.

But Docker images still work because Kubernetes uses the OCI image standard.

## 🔗 Related Documentation

- [README.md](./README.md) - Complete Kubernetes deployment guide for this project
- [QUICK_START.md](./QUICK_START.md) - Quick reference for deployment commands
- [PRODUCTION_DEPLOYMENT.md](./PRODUCTION_DEPLOYMENT.md) - Production deployment guide


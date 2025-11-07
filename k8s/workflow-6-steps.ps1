# Complete 6-Step Docker to Kubernetes Workflow (PowerShell)
# Implements the workflow from DOCKER_TO_KUBERNETES_WORKFLOW.md

$ErrorActionPreference = "Stop"

# Configuration
$REGISTRY = $env:DOCKER_REGISTRY
$IMAGE_TAG = if ($env:IMAGE_TAG) { $env:IMAGE_TAG } else { "latest" }
$PUSH_TO_REGISTRY = if ($env:PUSH_TO_REGISTRY -eq "true") { $true } else { $false }
$NAMESPACE = if ($env:NAMESPACE) { $env:NAMESPACE } else { "ticket-backend" }
$SCALE_REPLICAS = if ($env:SCALE_REPLICAS) { [int]$env:SCALE_REPLICAS } else { 2 }

# Get script directory
$SCRIPT_DIR = Split-Path -Parent $MyInvocation.MyCommand.Path
$PROJECT_ROOT = Split-Path -Parent $SCRIPT_DIR

# Services to build
$SERVICES = @(
    "service-discovery",
    "user-service",
    "ticket-service",
    "assignment-service",
    "notification-service",
    "reporting-service",
    "api-gateway"
)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  6-Step Docker to Kubernetes Workflow" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Step 1: Build Docker Image
function Step1-BuildImages {
    Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Blue
    Write-Host "Step 1️⃣ : Build Docker Images" -ForegroundColor Blue
    Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Blue
    Write-Host ""
    
    Set-Location $PROJECT_ROOT
    
    foreach ($service in $SERVICES) {
        $dockerfile = ".\${service}\Dockerfile"
        $imageName = "ticket-backend-${service}"
        
        if ($REGISTRY) {
            $imageName = "${REGISTRY}/${imageName}"
        }
        
        $imageName = "${imageName}:${IMAGE_TAG}"
        
        Write-Host "🔨 Building ${service}..." -ForegroundColor Yellow
        Write-Host "   Image: ${imageName}"
        
        if (-not (Test-Path $dockerfile)) {
            Write-Host "❌ Dockerfile not found: ${dockerfile}" -ForegroundColor Red
            exit 1
        }
        
        docker build -t $imageName -f $dockerfile .
        
        if ($LASTEXITCODE -eq 0) {
            Write-Host "✅ ${service} built successfully" -ForegroundColor Green
        } else {
            Write-Host "❌ Failed to build ${service}" -ForegroundColor Red
            exit 1
        }
        Write-Host ""
    }
    
    Write-Host "✅ Step 1 Complete: All Docker images built" -ForegroundColor Green
    Write-Host ""
}

# Step 2: Push to Registry
function Step2-PushToRegistry {
    Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Blue
    Write-Host "Step 2️⃣ : Push Docker Images to Registry" -ForegroundColor Blue
    Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Blue
    Write-Host ""
    
    if (-not $PUSH_TO_REGISTRY -and -not $REGISTRY) {
        Write-Host "⚠️  Skipping push (no registry specified or PUSH_TO_REGISTRY=false)" -ForegroundColor Yellow
        Write-Host "   Set REGISTRY and PUSH_TO_REGISTRY=true to push images" -ForegroundColor Yellow
        Write-Host ""
        return
    }
    
    if (-not $REGISTRY) {
        Write-Host "❌ REGISTRY not specified. Cannot push images." -ForegroundColor Red
        Write-Host "   Set REGISTRY environment variable (e.g., docker.io/username)" -ForegroundColor Yellow
        exit 1
    }
    
    Write-Host "📤 Pushing images to registry: ${REGISTRY}" -ForegroundColor Yellow
    Write-Host ""
    
    foreach ($service in $SERVICES) {
        $imageName = "ticket-backend-${service}:${IMAGE_TAG}"
        $registryImage = "${REGISTRY}/${imageName}"
        
        # Tag image if not already tagged
        $existingImage = docker images -q $imageName 2>$null
        if ($existingImage) {
            Write-Host "📦 Tagging ${imageName} as ${registryImage}..." -ForegroundColor Yellow
            docker tag $imageName $registryImage
        }
        
        Write-Host "📤 Pushing ${registryImage}..." -ForegroundColor Yellow
        docker push $registryImage
        
        if ($LASTEXITCODE -eq 0) {
            Write-Host "✅ ${service} pushed successfully" -ForegroundColor Green
        } else {
            Write-Host "❌ Failed to push ${service}" -ForegroundColor Red
            exit 1
        }
        Write-Host ""
    }
    
    Write-Host "✅ Step 2 Complete: All images pushed to registry" -ForegroundColor Green
    Write-Host ""
}

# Step 3: Create/Verify K8s Manifests
function Step3-CreateManifests {
    Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Blue
    Write-Host "Step 3️⃣ : Create/Verify Kubernetes Manifests" -ForegroundColor Blue
    Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Blue
    Write-Host ""
    
    Set-Location $SCRIPT_DIR
    
    # Required manifest files
    $requiredManifests = @(
        "namespace.yaml",
        "secrets.yaml",
        "configmap.yaml",
        "postgres-configmap.yaml",
        "postgres-pvc.yaml",
        "postgres-deployment.yaml",
        "postgres-service.yaml",
        "service-discovery-deployment.yaml",
        "service-discovery-service.yaml",
        "user-service-deployment.yaml",
        "user-service-service.yaml",
        "ticket-service-deployment.yaml",
        "ticket-service-service.yaml",
        "assignment-service-deployment.yaml",
        "assignment-service-service.yaml",
        "notification-service-deployment.yaml",
        "notification-service-service.yaml",
        "reporting-service-deployment.yaml",
        "reporting-service-service.yaml",
        "api-gateway-deployment.yaml",
        "api-gateway-service.yaml"
    )
    
    Write-Host "📋 Verifying Kubernetes manifests..." -ForegroundColor Yellow
    Write-Host ""
    
    $missingFiles = @()
    foreach ($manifest in $requiredManifests) {
        if (Test-Path $manifest) {
            Write-Host "✅ ${manifest}" -ForegroundColor Green
        } else {
            Write-Host "❌ ${manifest} - MISSING" -ForegroundColor Red
            $missingFiles += $manifest
        }
    }
    
    if ($missingFiles.Count -gt 0) {
        Write-Host ""
        Write-Host "❌ Missing manifest files:" -ForegroundColor Red
        foreach ($file in $missingFiles) {
            Write-Host "   - ${file}" -ForegroundColor Red
        }
        exit 1
    }
    
    # Update image names in deployment files if registry is specified
    if ($REGISTRY) {
        Write-Host ""
        Write-Host "🔄 Updating image names in manifests..." -ForegroundColor Yellow
        $deployments = Get-ChildItem -Filter "*-deployment.yaml"
        foreach ($deployment in $deployments) {
            $content = Get-Content $deployment.FullName -Raw
            $content = $content -replace "image: ticket-backend-", "image: ${REGISTRY}/ticket-backend-"
            $content = $content -replace ":latest", ":${IMAGE_TAG}"
            Set-Content -Path $deployment.FullName -Value $content -NoNewline
        }
        Write-Host "✅ Manifests updated with registry and tag" -ForegroundColor Green
    }
    
    Write-Host ""
    Write-Host "✅ Step 3 Complete: All Kubernetes manifests verified" -ForegroundColor Green
    Write-Host ""
}

# Step 4: Deploy to Cluster
function Step4-DeployToCluster {
    Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Blue
    Write-Host "Step 4️⃣ : Deploy to Kubernetes Cluster" -ForegroundColor Blue
    Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Blue
    Write-Host ""
    
    Set-Location $SCRIPT_DIR
    
    # Check kubectl
    if (-not (Get-Command kubectl -ErrorAction SilentlyContinue)) {
        Write-Host "❌ kubectl is not installed" -ForegroundColor Red
        exit 1
    }
    
    # Check cluster connectivity
    try {
        kubectl cluster-info | Out-Null
    } catch {
        Write-Host "❌ Cannot connect to Kubernetes cluster" -ForegroundColor Red
        exit 1
    }
    
    Write-Host "🚀 Deploying to Kubernetes cluster..." -ForegroundColor Yellow
    Write-Host ""
    
    # Deploy in order
    Write-Host "1. Creating namespace..." -ForegroundColor Cyan
    kubectl apply -f namespace.yaml
    
    Write-Host "2. Creating secrets..." -ForegroundColor Cyan
    kubectl apply -f secrets.yaml
    
    Write-Host "3. Creating configmaps..." -ForegroundColor Cyan
    kubectl apply -f configmap.yaml
    kubectl apply -f postgres-configmap.yaml
    
    Write-Host "4. Creating PostgreSQL storage..." -ForegroundColor Cyan
    kubectl apply -f postgres-pvc.yaml
    
    Write-Host "5. Deploying PostgreSQL..." -ForegroundColor Cyan
    kubectl apply -f postgres-deployment.yaml
    kubectl apply -f postgres-service.yaml
    
    Write-Host "6. Waiting for PostgreSQL to be ready..." -ForegroundColor Cyan
    kubectl wait --for=condition=ready pod -l app=postgres -n $NAMESPACE --timeout=300s 2>$null
    
    Write-Host "7. Deploying Service Discovery..." -ForegroundColor Cyan
    kubectl apply -f service-discovery-deployment.yaml
    kubectl apply -f service-discovery-service.yaml
    
    Write-Host "8. Waiting for Service Discovery..." -ForegroundColor Cyan
    kubectl wait --for=condition=ready pod -l app=service-discovery -n $NAMESPACE --timeout=300s 2>$null
    
    Write-Host "9. Deploying microservices..." -ForegroundColor Cyan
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
    
    Write-Host "10. Deploying API Gateway..." -ForegroundColor Cyan
    kubectl apply -f api-gateway-deployment.yaml
    kubectl apply -f api-gateway-service.yaml
    
    Write-Host ""
    Write-Host "✅ Step 4 Complete: Deployed to Kubernetes cluster" -ForegroundColor Green
    Write-Host ""
}

# Step 5: Expose Services
function Step5-ExposeServices {
    Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Blue
    Write-Host "Step 5️⃣ : Expose Services" -ForegroundColor Blue
    Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Blue
    Write-Host ""
    
    Write-Host "📡 Checking service exposure..." -ForegroundColor Yellow
    Write-Host ""
    
    # Wait a bit for services to be created
    Start-Sleep -Seconds 5
    
    Write-Host "Services in namespace ${NAMESPACE}:" -ForegroundColor Cyan
    kubectl get svc -n $NAMESPACE
    Write-Host ""
    
    Write-Host "Service endpoints:" -ForegroundColor Cyan
    foreach ($service in $SERVICES) {
        $serviceName = $service
        try {
            $svc = kubectl get svc $serviceName -n $NAMESPACE 2>$null
            if ($svc) {
                $serviceType = kubectl get svc $serviceName -n $NAMESPACE -o jsonpath='{.spec.type}'
                Write-Host "✅ ${serviceName} (Type: ${serviceType})" -ForegroundColor Green
            }
        } catch {
            # Service might not exist yet
        }
    }
    
    Write-Host ""
    Write-Host "💡 To access services:" -ForegroundColor Yellow
    Write-Host "   API Gateway: kubectl port-forward svc/api-gateway 8082:8082 -n $NAMESPACE"
    Write-Host "   Service Discovery: kubectl port-forward svc/service-discovery 8761:8761 -n $NAMESPACE"
    Write-Host ""
    
    Write-Host "✅ Step 5 Complete: Services exposed" -ForegroundColor Green
    Write-Host ""
}

# Step 6: Monitor & Scale Pods
function Step6-MonitorAndScale {
    Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Blue
    Write-Host "Step 6️⃣ : Monitor & Scale Pods" -ForegroundColor Blue
    Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Blue
    Write-Host ""
    
    Write-Host "📊 Current pod status:" -ForegroundColor Yellow
    kubectl get pods -n $NAMESPACE
    Write-Host ""
    
    Write-Host "📈 Scaling deployments to ${SCALE_REPLICAS} replicas..." -ForegroundColor Yellow
    foreach ($service in $SERVICES) {
        $deploymentName = $service
        try {
            $deployment = kubectl get deployment $deploymentName -n $NAMESPACE 2>$null
            if ($deployment) {
                kubectl scale deployment $deploymentName --replicas=$SCALE_REPLICAS -n $NAMESPACE
                Write-Host "✅ Scaled ${deploymentName} to ${SCALE_REPLICAS} replicas" -ForegroundColor Green
            }
        } catch {
            # Deployment might not exist yet
        }
    }
    Write-Host ""
    
    Write-Host "⏳ Waiting for pods to be ready..." -ForegroundColor Yellow
    Start-Sleep -Seconds 10
    
    Write-Host "📊 Final pod status:" -ForegroundColor Cyan
    kubectl get pods -n $NAMESPACE
    Write-Host ""
    
    Write-Host "📈 Deployment status:" -ForegroundColor Cyan
    kubectl get deployments -n $NAMESPACE
    Write-Host ""
    
    Write-Host "💡 Useful monitoring commands:" -ForegroundColor Yellow
    Write-Host "   Watch pods: kubectl get pods -n $NAMESPACE -w"
    Write-Host "   View logs: kubectl logs -f deployment/<deployment-name> -n $NAMESPACE"
    Write-Host "   Describe pod: kubectl describe pod <pod-name> -n $NAMESPACE"
    Write-Host "   Scale service: kubectl scale deployment <deployment-name> --replicas=N -n $NAMESPACE"
    Write-Host ""
    
    Write-Host "✅ Step 6 Complete: Monitoring and scaling configured" -ForegroundColor Green
    Write-Host ""
}

# Main execution
function Main {
    Step1-BuildImages
    Step2-PushToRegistry
    Step3-CreateManifests
    Step4-DeployToCluster
    Step5-ExposeServices
    Step6-MonitorAndScale
    
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "  ✅ All 6 Steps Completed Successfully!" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "🎉 Your application is now deployed to Kubernetes!" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Next steps:" -ForegroundColor Yellow
    Write-Host "  1. Check pod status: kubectl get pods -n $NAMESPACE"
    Write-Host "  2. View service logs: kubectl logs -f deployment/user-service -n $NAMESPACE"
    Write-Host "  3. Access API Gateway: kubectl port-forward svc/api-gateway 8082:8082 -n $NAMESPACE"
    Write-Host "  4. Monitor services: kubectl get all -n $NAMESPACE"
}

# Parse arguments
$args = $MyInvocation.UnboundArguments
for ($i = 0; $i -lt $args.Length; $i++) {
    switch ($args[$i]) {
        "--registry" {
            $REGISTRY = $args[++$i]
        }
        "--tag" {
            $IMAGE_TAG = $args[++$i]
        }
        "--push" {
            $PUSH_TO_REGISTRY = $true
        }
        "--namespace" {
            $NAMESPACE = $args[++$i]
        }
        "--replicas" {
            $SCALE_REPLICAS = [int]$args[++$i]
        }
        "--help" {
            Write-Host "Usage: .\workflow-6-steps.ps1 [OPTIONS]"
            Write-Host ""
            Write-Host "Options:"
            Write-Host "  --registry REGISTRY   Docker registry prefix (e.g., docker.io/username)"
            Write-Host "  --tag TAG             Image tag (default: latest)"
            Write-Host "  --push                Push images to registry (requires --registry)"
            Write-Host "  --namespace NAMESPACE Kubernetes namespace (default: ticket-backend)"
            Write-Host "  --replicas N          Number of replicas per service (default: 2)"
            Write-Host "  --help                Show this help"
            Write-Host ""
            Write-Host "Environment variables:"
            Write-Host "  DOCKER_REGISTRY       Docker registry prefix"
            Write-Host "  IMAGE_TAG             Image tag"
            Write-Host "  PUSH_TO_REGISTRY      Set to 'true' to push images"
            exit 0
        }
    }
}

Main


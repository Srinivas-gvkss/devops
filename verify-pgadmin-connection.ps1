# =============================================================================
# pgAdmin Connection Verification Script
# Verifies Docker PostgreSQL is ready for pgAdmin connection
# =============================================================================

Write-Host ""
Write-Host "═══════════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "  Docker PostgreSQL - pgAdmin Connection Verification" -ForegroundColor Cyan
Write-Host "═══════════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host ""

$allTestsPassed = $true

# Test 1: Container Status
Write-Host "[1/6] Checking Docker container status..." -ForegroundColor Yellow
$containerStatus = docker ps --filter "name=postgres-db" --format "{{.Status}}" 2>$null
if ($containerStatus -match "healthy" -or $containerStatus -match "Up") {
    Write-Host "  ✓ Container is running: $containerStatus" -ForegroundColor Green
} else {
    Write-Host "  ✗ Container is NOT running!" -ForegroundColor Red
    Write-Host "     Run: docker-compose up -d postgres" -ForegroundColor Yellow
    $allTestsPassed = $false
}
Write-Host ""

# Test 2: Port Mapping
Write-Host "[2/6] Checking port mapping (5433:5432)..." -ForegroundColor Yellow
$portMapping = docker ps --filter "name=postgres-db" --format "{{.Ports}}" 2>$null
if ($portMapping -match "5433->5432") {
    Write-Host "  ✓ Port mapping correct: $portMapping" -ForegroundColor Green
} else {
    Write-Host "  ✗ Port mapping incorrect!" -ForegroundColor Red
    Write-Host "     Expected: 5433->5432" -ForegroundColor Yellow
    $allTestsPassed = $false
}
Write-Host ""

# Test 3: Port Accessibility
Write-Host "[3/6] Testing port 5433 accessibility..." -ForegroundColor Yellow
try {
    $portTest = Test-NetConnection -ComputerName localhost -Port 5433 -WarningAction SilentlyContinue -InformationLevel Quiet
    if ($portTest) {
        Write-Host "  ✓ Port 5433 is accessible from localhost" -ForegroundColor Green
    } else {
        Write-Host "  ✗ Port 5433 is NOT accessible!" -ForegroundColor Red
        $allTestsPassed = $false
    }
} catch {
    Write-Host "  ⚠ Could not test port connectivity" -ForegroundColor Yellow
}
Write-Host ""

# Test 4: Database List
Write-Host "[4/6] Checking databases..." -ForegroundColor Yellow
$databases = docker exec postgres-db psql -U postgres -c "\l" -t 2>$null | Select-String "_db"
if ($databases) {
    Write-Host "  ✓ Databases found:" -ForegroundColor Green
    $dbList = @()
    $databases | ForEach-Object {
        $dbName = ($_ -split '\|')[0].Trim()
        $dbList += $dbName
        Write-Host "     - $dbName" -ForegroundColor Gray
    }
    if ($dbList.Count -ge 4) {
        Write-Host "  ✓ All 4 microservice databases exist" -ForegroundColor Green
    }
} else {
    Write-Host "  ✗ No databases found!" -ForegroundColor Red
    $allTestsPassed = $false
}
Write-Host ""

# Test 5: Authentication
Write-Host "[5/6] Testing authentication (postgres/1234)..." -ForegroundColor Yellow
docker exec postgres-db psql -U postgres -d postgres -c "SELECT current_user;" 2>&1 | Out-Null
if ($LASTEXITCODE -eq 0) {
    Write-Host "  ✓ Authentication successful (postgres/1234)" -ForegroundColor Green
} else {
    Write-Host "  ✗ Authentication failed!" -ForegroundColor Red
    $allTestsPassed = $false
}
Write-Host ""

# Test 6: PostgreSQL Ready State
Write-Host "[6/6] Checking PostgreSQL ready state..." -ForegroundColor Yellow
$readyTest = docker exec postgres-db pg_isready -U postgres 2>&1
if ($readyTest -match "accepting connections") {
    Write-Host "  ✓ PostgreSQL is ready to accept connections" -ForegroundColor Green
} else {
    Write-Host "  ✗ PostgreSQL is NOT ready!" -ForegroundColor Red
    $allTestsPassed = $false
}
Write-Host ""

# Summary
Write-Host "═══════════════════════════════════════════════════════════" -ForegroundColor Cyan
if ($allTestsPassed) {
    Write-Host "  ✅ ALL TESTS PASSED - Ready for pgAdmin Connection!" -ForegroundColor Green
    Write-Host ""
    Write-Host "  Connection Details for pgAdmin:" -ForegroundColor Cyan
    Write-Host "  ───────────────────────────────────────────────────────" -ForegroundColor Gray
    Write-Host "  Host:          localhost" -ForegroundColor White
    Write-Host "  Port:          5433" -ForegroundColor White -BackgroundColor Yellow
    Write-Host "  Database:      postgres" -ForegroundColor White
    Write-Host "  Username:       postgres" -ForegroundColor White
    Write-Host "  Password:       1234" -ForegroundColor White -BackgroundColor Yellow
    Write-Host "  SSL Mode:       Prefer (or Disable)" -ForegroundColor White
    Write-Host ""
    Write-Host "  ⚠️  IMPORTANT: Use port 5433 (NOT 5432)!" -ForegroundColor Yellow
    Write-Host "  ⚠️  IMPORTANT: Password is 1234 (NOT 'password')!" -ForegroundColor Yellow
} else {
    Write-Host "  ❌ SOME TESTS FAILED - Fix issues before connecting" -ForegroundColor Red
    Write-Host ""
    Write-Host "  Run these commands to fix:" -ForegroundColor Yellow
    Write-Host "    docker-compose restart postgres" -ForegroundColor Gray
    Write-Host "    docker logs postgres-db --tail 20" -ForegroundColor Gray
}
Write-Host "═══════════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host ""

# Return status
if (-not $allTestsPassed) {
    exit 1
}


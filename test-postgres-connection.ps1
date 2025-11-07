# PostgreSQL Connection Test Script
# Tests connection to Docker PostgreSQL on port 5433

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Docker PostgreSQL Connection Test" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Test 1: Check if container is running
Write-Host "[1/5] Checking Docker container status..." -ForegroundColor Yellow
$containerStatus = docker ps --filter "name=postgres-db" --format "{{.Status}}" 2>$null
if ($containerStatus) {
    Write-Host "  ✓ Container is running: $containerStatus" -ForegroundColor Green
} else {
    Write-Host "  ✗ Container is NOT running!" -ForegroundColor Red
    Write-Host "  Run: docker-compose up -d" -ForegroundColor Yellow
    exit 1
}
Write-Host ""

# Test 2: Check if port 5433 is listening
Write-Host "[2/5] Checking port 5433..." -ForegroundColor Yellow
$portCheck = netstat -ano | Select-String ":5433" | Select-String "LISTENING"
if ($portCheck) {
    Write-Host "  ✓ Port 5433 is listening" -ForegroundColor Green
    Write-Host "    $portCheck" -ForegroundColor Gray
} else {
    Write-Host "  ✗ Port 5433 is NOT listening!" -ForegroundColor Red
    exit 1
}
Write-Host ""

# Test 3: Check if databases exist
Write-Host "[3/5] Checking databases in container..." -ForegroundColor Yellow
$databases = docker exec postgres-db psql -U postgres -c "\l" -t 2>$null | Select-String "_db"
if ($databases) {
    Write-Host "  ✓ Databases found:" -ForegroundColor Green
    $databases | ForEach-Object {
        $dbName = ($_ -split '\|')[0].Trim()
        Write-Host "    - $dbName" -ForegroundColor Gray
    }
} else {
    Write-Host "  ✗ No databases found!" -ForegroundColor Red
}
Write-Host ""

# Test 4: Test internal connection
Write-Host "[4/5] Testing internal container connection..." -ForegroundColor Yellow
$testQuery = docker exec postgres-db psql -U postgres -d postgres -c "SELECT version();" 2>&1
if ($LASTEXITCODE -eq 0) {
    Write-Host "  ✓ Internal connection successful" -ForegroundColor Green
} else {
    Write-Host "  ✗ Internal connection failed!" -ForegroundColor Red
    Write-Host "  Error: $testQuery" -ForegroundColor Red
}
Write-Host ""

# Test 5: Test external connection (requires psql client)
Write-Host "[5/5] Testing external connection (localhost:5433)..." -ForegroundColor Yellow
Write-Host "  Note: This requires PostgreSQL client tools installed" -ForegroundColor Gray
$psqlPath = Get-Command psql -ErrorAction SilentlyContinue
if ($psqlPath) {
    Write-Host "  Attempting connection with: psql -h localhost -p 5433 -U postgres -d postgres" -ForegroundColor Gray
    Write-Host "  Please enter password: 1234" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "  If connection succeeds, you should see:" -ForegroundColor Gray
    Write-Host "    postgres=# " -ForegroundColor Green
    Write-Host "  Type '\q' to exit" -ForegroundColor Gray
    Write-Host ""
    psql -h localhost -p 5433 -U postgres -d postgres
} else {
    Write-Host "  ⚠ PostgreSQL client (psql) not found in PATH" -ForegroundColor Yellow
    Write-Host "  You can still test connection from pgAdmin" -ForegroundColor Gray
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Connection Details for pgAdmin:" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Host: localhost" -ForegroundColor White
Write-Host "Port: 5433" -ForegroundColor White
Write-Host "Username: postgres" -ForegroundColor White
Write-Host "Password: 1234" -ForegroundColor White
Write-Host "Maintenance Database: postgres" -ForegroundColor White
Write-Host "========================================" -ForegroundColor Cyan


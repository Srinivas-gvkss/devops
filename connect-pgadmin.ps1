# =============================================================================
# Quick pgAdmin Connection Verification
# =============================================================================

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Docker PostgreSQL - Ready for pgAdmin" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Quick checks
Write-Host "Container Status: " -NoNewline
docker ps --filter "name=postgres-db" --format "{{.Status}}" | ForEach-Object { Write-Host $_ -ForegroundColor Green }

Write-Host "Port Mapping: " -NoNewline
docker ps --filter "name=postgres-db" --format "{{.Ports}}" | ForEach-Object { Write-Host $_ -ForegroundColor Green }

Write-Host "Port Access: " -NoNewline
$test = Test-NetConnection -ComputerName localhost -Port 5433 -InformationLevel Quiet -WarningAction SilentlyContinue
if ($test) { Write-Host "Port 5433 is accessible" -ForegroundColor Green } else { Write-Host "Port 5433 NOT accessible" -ForegroundColor Red }

Write-Host "Databases: " -NoNewline
$dbCount = (docker exec postgres-db psql -U postgres -c "\l" -t 2>$null | Select-String "_db").Count
Write-Host "$dbCount databases found" -ForegroundColor Green

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Use these EXACT settings in pgAdmin:" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Host:          localhost" -ForegroundColor White
Write-Host "Port:          5433" -ForegroundColor Yellow -BackgroundColor DarkGray
Write-Host "Database:      postgres" -ForegroundColor White
Write-Host "Username:      postgres" -ForegroundColor White
Write-Host "Password:      1234" -ForegroundColor Yellow -BackgroundColor DarkGray
Write-Host "SSL Mode:      Prefer" -ForegroundColor White
Write-Host ""
Write-Host "IMPORTANT:" -ForegroundColor Red
Write-Host "  - Port must be 5433 (NOT 5432!)" -ForegroundColor Yellow
Write-Host "  - Password is 1234 (NOT 'password'!)" -ForegroundColor Yellow
Write-Host ""


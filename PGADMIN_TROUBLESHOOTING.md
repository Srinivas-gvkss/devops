# pgAdmin Troubleshooting Guide - Docker PostgreSQL

## ✅ Current Status Check

Based on automated checks:
- ✅ Docker container is **running and healthy**
- ✅ Port **5433** is **listening**
- ✅ All **4 databases exist**: `user_db`, `ticket_db`, `assignment_db`, `reporting_db`
- ✅ Container authentication working internally

## 🔍 Troubleshooting Steps

### Step 1: Run Connection Test Script

```powershell
.\test-postgres-connection.ps1
```

This will verify all connection prerequisites.

---

### Step 2: Verify pgAdmin Connection Settings

**IMPORTANT - Double-check these exact values:**

| Setting | Value | ⚠️ Common Mistakes |
|---------|-------|---------------------|
| **Host** | `localhost` | ❌ NOT `127.0.0.1`, NOT `postgres`, NOT `postgres-db` |
| **Port** | `5433` | ❌ NOT `5432` (that's your local PostgreSQL) |
| **Maintenance Database** | `postgres` | ✅ Must be `postgres` for initial connection |
| **Username** | `postgres` | ❌ NOT `root`, NOT empty |
| **Password** | `1234` | ❌ NOT `password`, NOT empty |

---

### Step 3: Check pgAdmin Server Settings

#### General Tab:
```
Name: Docker PostgreSQL
[✓] Save password?
```

#### Connection Tab:
```
Host name/address: localhost
Port: 5433
Maintenance database: postgres
Username: postgres
Password: 1234
[✓] Save password?
```

#### SSL Tab:
- Try **"Prefer"** or **"Disable"** (not "Require")
- If connection fails, try disabling SSL first

---

### Step 4: Common Error Messages & Solutions

#### ❌ Error: "Server doesn't listen"
**Cause:** Port not accessible or container not running

**Fix:**
```powershell
# Check container status
docker ps | findstr postgres

# Restart if needed
docker-compose restart postgres
```

---

#### ❌ Error: "Password authentication failed"
**Cause:** Wrong password or password not set correctly

**Fix:**
1. Verify password in docker-compose.yml is `1234`
2. Try resetting password:
   ```powershell
   docker exec -it postgres-db psql -U postgres -c "ALTER USER postgres PASSWORD '1234';"
   ```
3. Restart container:
   ```powershell
   docker-compose restart postgres
   ```

---

#### ❌ Error: "Connection refused"
**Cause:** Port 5433 not mapped correctly

**Fix:**
1. Check docker-compose.yml has: `"5433:5432"`
2. Check port is listening:
   ```powershell
   netstat -ano | findstr ":5433"
   ```
3. Restart containers:
   ```powershell
   docker-compose down
   docker-compose up -d
   ```

---

#### ❌ Error: "Server closed the connection unexpectedly"
**Cause:** Container crashed or not fully started

**Fix:**
```powershell
# Check container logs
docker logs postgres-db --tail 50

# Check container status
docker ps -a | findstr postgres

# Restart if needed
docker-compose restart postgres
```

---

#### ❌ Error: "could not connect to server: Connection timed out"
**Cause:** Firewall blocking port 5433

**Fix:**
1. Check Windows Firewall settings
2. Allow PostgreSQL through firewall:
   ```powershell
   New-NetFirewallRule -DisplayName "PostgreSQL Docker" -Direction Inbound -LocalPort 5433 -Protocol TCP -Action Allow
   ```

---

#### ❌ Can connect but see no databases
**Cause:** Connected to wrong server or database not expanded

**Fix:**
1. Make sure you're connected to **"Docker PostgreSQL"** server (not local PostgreSQL)
2. Expand: **Servers → Docker PostgreSQL → Databases**
3. You should see:
   - `postgres` (default)
   - `user_db`
   - `ticket_db`
   - `assignment_db`
   - `reporting_db`

---

### Step 5: Verify Connection Using PowerShell

Test connection directly:
```powershell
# If you have PostgreSQL client installed
psql -h localhost -p 5433 -U postgres -d postgres
# Enter password: 1234

# Or test from inside container
docker exec -it postgres-db psql -U postgres -c "\l"
```

---

### Step 6: Check Docker Network

Verify containers can communicate:
```powershell
# Check network
docker network inspect ticket-backend_ticketing-network

# Check container IP
docker inspect postgres-db --format='{{range .NetworkSettings.Networks}}{{.IPAddress}}{{end}}'
```

---

### Step 7: Reset Everything (Last Resort)

If nothing works, reset the PostgreSQL container:

```powershell
# Stop and remove containers and volumes
docker-compose down -v

# Start fresh
docker-compose up -d postgres

# Wait for initialization (check logs)
docker logs -f postgres-db
# Wait until you see: "database system is ready to accept connections"

# Then try connecting again in pgAdmin
```

---

## 🔧 Manual Connection Test

If pgAdmin still doesn't work, test with command line:

### Option 1: Using docker exec (always works)
```powershell
docker exec -it postgres-db psql -U postgres -d user_db -c "SELECT current_database();"
```

### Option 2: Using psql client (if installed)
```powershell
$env:PGPASSWORD='1234'
psql -h localhost -p 5433 -U postgres -d postgres
```

### Option 3: Using PowerShell Test-NetConnection
```powershell
Test-NetConnection -ComputerName localhost -Port 5433
```

---

## 📊 Expected pgAdmin View

Once connected successfully, you should see:

```
📁 Servers
  └── 📁 Docker PostgreSQL
      ├── 📁 Databases
      │   ├── 📁 postgres
      │   ├── 📁 user_db          ← Your microservice databases
      │   ├── 📁 ticket_db
      │   ├── 📁 assignment_db
      │   └── 📁 reporting_db
      ├── 📁 Login/Group Roles
      ├── 📁 Tablespaces
      └── 📁 Languages
```

---

## ✅ Success Checklist

Before contacting for help, verify:
- [ ] Container is running: `docker ps | findstr postgres`
- [ ] Port 5433 is listening: `netstat -ano | findstr ":5433"`
- [ ] Databases exist: `docker exec postgres-db psql -U postgres -c "\l"`
- [ ] Password is correct: `1234`
- [ ] pgAdmin settings match exactly (host: localhost, port: 5433)
- [ ] SSL mode is set to "Prefer" or "Disable"
- [ ] No firewall blocking port 5433

---

## 🆘 Still Not Working?

If you've tried all steps and still can't connect:

1. **Share the exact error message** from pgAdmin
2. **Share the output** of: `docker logs postgres-db --tail 50`
3. **Share the output** of: `netstat -ano | findstr ":5433"`
4. **Confirm** you're using port **5433** (not 5432)

---

## 💡 Quick Reference

**Connection String for pgAdmin:**
```
Host: localhost
Port: 5433
Database: postgres
Username: postgres
Password: 1234
SSL Mode: Prefer
```

**Connection String for Applications (inside Docker):**
```
jdbc:postgresql://postgres:5432/user_db
Username: postgres
Password: 1234
```


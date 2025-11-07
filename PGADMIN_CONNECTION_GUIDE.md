# pgAdmin Connection Guide for Docker PostgreSQL

## ✅ Verified Status
- ✅ Docker PostgreSQL container is **running and healthy**
- ✅ Port **5433** is accessible
- ✅ All 4 databases created: `user_db`, `ticket_db`, `assignment_db`, `reporting_db`

---

## 📋 Step-by-Step Connection Instructions

### Step 1: Open pgAdmin
1. Open pgAdmin 4 application

### Step 2: Add New Server
1. In the **left panel**, find **"Servers"** folder
2. **Right-click** on **"Servers"**
3. Select **"Create"** → **"Server..."**

### Step 3: General Tab
1. In the **"General"** tab:
   - **Name**: `Docker PostgreSQL` (or any name you prefer)
2. Click **"Connection"** tab (top of the dialog)

### Step 4: Connection Tab - IMPORTANT SETTINGS
Fill in the following:

| Field | Value |
|-------|-------|
| **Host name/address** | `localhost` |
| **Port** | `5433` ⚠️ **NOT 5432** |
| **Maintenance database** | `postgres` |
| **Username** | `postgres` |
| **Password** | `1234` |
| **Save password?** | ✅ **Check this box** |

### Step 5: Save Connection
1. Click **"Save"** button at the bottom
2. If connection is successful, you'll see the server appear in the left panel

### Step 6: View Databases
1. **Expand** "Servers" → "Docker PostgreSQL" → "Databases"
2. You should see **5 databases**:
   - `postgres` (default database)
   - `user_db` ✅
   - `ticket_db` ✅
   - `assignment_db` ✅
   - `reporting_db` ✅

---

## 🔍 Verify Connection

### If connection succeeds:
- You'll see the server icon with a ✅ checkmark
- All 5 databases listed under "Databases"
- You can expand each database to see schemas, tables, etc.

### If connection fails:

#### Error: "Server doesn't listen"
- **Check**: Docker container is running
  ```powershell
  docker ps | findstr postgres
  ```
- **Solution**: Restart container
  ```powershell
  docker-compose restart postgres
  ```

#### Error: "Password authentication failed"
- **Check**: Password is `1234` (not `password`)
- **Solution**: Make sure you're using password `1234`

#### Error: "Connection refused"
- **Check**: Port 5433 is accessible
  ```powershell
  netstat -ano | findstr ":5433"
  ```
- **Solution**: Verify docker-compose.yml has port mapping `5433:5432`

#### Error: "Server closed the connection unexpectedly"
- **Check**: Container health
  ```powershell
  docker ps --filter "name=postgres-db"
  ```
- Should show status: `Up X minutes (healthy)`

---

## 📊 Connection Details Summary

```
Server Name: Docker PostgreSQL
Host: localhost
Port: 5433
Database: postgres (for connection, then select your database)
Username: postgres
Password: 1234
```

---

## 🎯 Quick Connection Test Command

Test connection from PowerShell:
```powershell
docker exec postgres-db psql -U postgres -d user_db -c "SELECT version();"
```

If this works, pgAdmin should also work!

---

## 📝 Notes

- **Port 5432**: Your local PostgreSQL (used by other applications)
- **Port 5433**: Docker PostgreSQL (for your microservices)
- Both can run simultaneously without conflict

---

## 🆘 Troubleshooting

If you encounter any issues, check:
1. Container is running: `docker ps`
2. Port is listening: `netstat -ano | findstr ":5433"`
3. Logs are clean: Check Docker Desktop logs for postgres-db container
4. Password matches: `1234` (as set in docker-compose.yml)

---

## ✅ Success Indicators

Once connected, you'll be able to:
- ✅ See all 5 databases in pgAdmin
- ✅ Expand databases to see schemas/tables
- ✅ Query data using pgAdmin Query Tool
- ✅ Monitor database connections and activity


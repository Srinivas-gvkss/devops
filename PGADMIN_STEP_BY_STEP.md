# pgAdmin Connection - Step-by-Step Guide

## ✅ Verified Working:
- ✅ Docker container running (healthy)
- ✅ All 4 databases exist: `user_db`, `ticket_db`, `assignment_db`, `reporting_db`
- ✅ Internal Docker connections working
- ✅ Port 5433 mapped correctly

---

## 📋 EXACT pgAdmin Connection Steps

### Step 1: Open pgAdmin
1. Launch pgAdmin 4
2. Enter your pgAdmin master password (if prompted)

### Step 2: Create New Server
1. In the **left panel**, find **"Servers"** (under Browser section)
2. **Right-click** on **"Servers"**
3. Select **"Create"** → **"Server..."**

### Step 3: General Tab
Fill in exactly:
```
Name: Docker PostgreSQL
(or any name you prefer)

☑ Save password?  (CHECK THIS BOX - Important!)
```

Then click **"Connection"** tab (at the top)

### Step 4: Connection Tab - CRITICAL SETTINGS
Fill in **EXACTLY** as shown:

| Field | Value | ⚠️ DO NOT USE |
|-------|-------|--------------|
| **Host name/address** | `localhost` | ❌ NOT `127.0.0.1`<br>❌ NOT `postgres`<br>❌ NOT `postgres-db`<br>❌ NOT `172.18.0.3` |
| **Port** | `5433` | ❌ NOT `5432` (that's your local PostgreSQL) |
| **Maintenance database** | `postgres` | ❌ NOT empty<br>❌ NOT `user_db`<br>❌ NOT other database name |
| **Username** | `postgres` | ❌ NOT `root`<br>❌ NOT empty<br>❌ NOT `admin` |
| **Password** | `1234` | ❌ NOT `password`<br>❌ NOT empty<br>❌ NOT your pgAdmin password |

**IMPORTANT:**
- ✅ **Check the box**: "Save password?"
- ✅ Double-check **Port is 5433** (not 5432)

Click **"SSL"** tab (at the top)

### Step 5: SSL Tab
**Change SSL mode to:**
```
SSL mode: Prefer
```
OR
```
SSL mode: Disable
```

**Do NOT use:** "Require" (might cause connection issues)

### Step 6: Save Connection
1. Click **"Save"** button at the bottom
2. pgAdmin will attempt to connect

---

## ✅ Success Indicators

### If Connection Succeeds:
You'll see:
- ✅ Server appears in left panel with **green checkmark** ✓
- ✅ Server name: **"Docker PostgreSQL"** (or your name)
- ✅ No error messages

**To see databases:**
1. **Expand** the server: Click the **▶** arrow next to "Docker PostgreSQL"
2. **Expand** "Databases": Click the **▶** arrow next to "Databases"
3. You should see **5 databases**:
   - `postgres` (default)
   - `user_db` ✅
   - `ticket_db` ✅
   - `assignment_db` ✅
   - `reporting_db` ✅

---

## ❌ Troubleshooting Connection Errors

### Error 1: "Server doesn't listen"
**Cause:** Wrong port or container not running

**Fix:**
1. Verify port is **5433** (not 5432)
2. Check container:
   ```powershell
   docker ps | findstr postgres-db
   ```
3. If not running:
   ```powershell
   docker-compose up -d postgres
   ```

---

### Error 2: "Password authentication failed"
**Cause:** Wrong password

**Fix:**
1. Password must be exactly: `1234`
2. Check if password was saved correctly:
   - Right-click server → Properties → Connection tab
   - Re-enter password: `1234`
   - Check "Save password?"

---

### Error 3: "Connection refused"
**Cause:** Port 5433 not accessible

**Fix:**
1. Test port accessibility:
   ```powershell
   Test-NetConnection -ComputerName localhost -Port 5433
   ```
2. If fails, check Docker port mapping:
   ```powershell
   docker ps | findstr postgres-db
   ```
   Should show: `0.0.0.0:5433->5432/tcp`

---

### Error 4: "Server closed the connection"
**Cause:** Container crashed or SSL issue

**Fix:**
1. Change SSL mode to "Prefer" or "Disable"
2. Check container logs:
   ```powershell
   docker logs postgres-db --tail 20
   ```
3. Restart container:
   ```powershell
   docker-compose restart postgres
   ```

---

## 🔍 Verify Settings Checklist

Before clicking "Save", verify:

- [ ] Host: `localhost` (lowercase, no quotes)
- [ ] Port: `5433` (not 5432)
- [ ] Maintenance database: `postgres`
- [ ] Username: `postgres`
- [ ] Password: `1234` (exactly 4 digits)
- [ ] "Save password?" is CHECKED
- [ ] SSL mode: "Prefer" or "Disable"

---

## 🎯 Quick Test After Connection

Once connected, test with a query:

1. **Right-click** on `user_db` database
2. Select **"Query Tool"**
3. Run this query:
   ```sql
   SELECT current_database(), version();
   ```
4. Click **"Execute"** (F5)

**Expected result:**
```
current_database | version
------------------+---------------------------------------
user_db          | PostgreSQL 15.14 ...
```

---

## 📊 Expected pgAdmin Structure

Once connected, your pgAdmin should look like:

```
📁 Servers (1)
  └── 📁 Docker PostgreSQL ✓
      ├── 📁 Databases (5)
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

## 🆘 Still Not Working?

If connection still fails after following all steps:

1. **Check exact error message** from pgAdmin
   - Take a screenshot or copy the error text
   
2. **Verify port 5433** is listening:
   ```powershell
   netstat -ano | findstr ":5433"
   ```
   Should show: `LISTENING`

3. **Test from command line** (if psql installed):
   ```powershell
   $env:PGPASSWORD='1234'
   psql -h localhost -p 5433 -U postgres -d postgres
   ```

4. **Check container logs**:
   ```powershell
   docker logs postgres-db --tail 50
   ```

5. **Restart Docker containers**:
   ```powershell
   docker-compose restart postgres
   ```

---

## 💡 Pro Tips

1. **Use different server names** to distinguish:
   - Local PostgreSQL: Name it "Local PostgreSQL" (port 5432)
   - Docker PostgreSQL: Name it "Docker PostgreSQL" (port 5433)

2. **Save passwords** to avoid re-entering each time

3. **Test connection** before expanding databases

4. **Check server icon color**:
   - 🟢 Green = Connected
   - 🔴 Red = Connection failed
   - ⚪ Gray = Not connected

---

## ✅ Summary

**The exact connection string:**
```
Host: localhost
Port: 5433
Database: postgres
Username: postgres
Password: 1234
SSL Mode: Prefer
```

**Remember:** Port **5433** (not 5432)!


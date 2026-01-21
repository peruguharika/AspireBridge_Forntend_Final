# 🔧 Login Troubleshooting Guide

**Date:** 2026-01-20 10:38 IST  
**Issue:** Login not working  
**Status:** 🔍 Investigating

---

## ✅ Step-by-Step Fix

### Step 1: Verify IP Address is Updated ✅
**File:** `AppConfig.kt`  
**Current Setting:** `http://10.81.35.251:5000/api/`  
**Status:** ✅ Correct IP configured

### Step 2: Verify Server is Running ✅
**Test Command:**
```powershell
Invoke-RestMethod -Uri http://10.81.35.251:5000/api/health
```

**Result:** ✅ Server is running
```json
{
  "status": "OK",
  "database": "Connected",
  "uptime": 48+ minutes
}
```

### Step 3: Verify Database Has Users ✅
**Test Command:**
```powershell
Invoke-RestMethod -Uri http://10.81.35.251:5000/api/users
```

**Result:** ✅ 25 users found in database

### Step 4: **REBUILD THE APP** ⚠️ **CRITICAL**

**This is the most likely issue!**

The IP address change in `AppConfig.kt` will NOT take effect until you rebuild the app.

#### How to Rebuild:

**Option 1: In Android Studio**
1. Click `Build` menu
2. Select `Rebuild Project`
3. Wait for build to complete
4. Run the app again

**Option 2: Clean and Rebuild**
1. Click `Build` menu
2. Select `Clean Project`
3. Wait for it to finish
4. Click `Build` > `Rebuild Project`
5. Run the app

**Option 3: Gradle Command**
```powershell
cd c:\Users\perug\AndroidStudioProjects\ASPIREBRIDGE
.\gradlew.bat clean assembleDebug
```

---

## 🧪 Test Credentials

### Admin Login
```
Email: admin@aspirebridge.com
Password: admin123
```
**Note:** Admin uses environment variables from `.env` file

### Test Aspirant/Achiever
You need to use credentials from your existing 25 users in the database.

**To find a test user:**
1. Check the database directly
2. Or create a new account via Signup

---

## 🔍 Debugging Steps

### Check Logcat for Errors

When you try to login, check Android Studio's Logcat for these messages:

**Look for:**
```
LOGIN: Attempting login to: http://10.81.35.251:5000/api/
LOGIN: Response: [code] - [body]
```

**Common Error Messages:**

| Error | Cause | Solution |
|-------|-------|----------|
| `Network Error: Unable to resolve host` | Old IP still in use | Rebuild the app |
| `Connection refused` | Server not running | Start server: `node server.js` |
| `Invalid credentials` | Wrong email/password | Check credentials |
| `Timeout` | Network issue | Check WiFi connection |

---

## 📱 Complete Testing Checklist

### Before Testing Login:

- [ ] **IP address updated** in `AppConfig.kt` to `10.81.35.251`
- [ ] **App rebuilt** (Build > Rebuild Project)
- [ ] **Server running** on port 5000
- [ ] **Database connected** (check health endpoint)
- [ ] **Phone/Emulator on same network** as development machine

### During Login Test:

- [ ] Open Logcat in Android Studio
- [ ] Filter by "LOGIN" tag
- [ ] Enter test credentials
- [ ] Click Login button
- [ ] Watch for log messages

### Expected Log Output (Success):

```
LOGIN: Attempting login to: http://10.81.35.251:5000/api/
LOGIN: Response: 200 - AuthResponse(success=true, ...)
```

### Expected Log Output (Failure):

```
LOGIN: Attempting login to: http://192.168.1.6:5000/api/  ← OLD IP!
LOGIN: Exception: Unable to resolve host
```

If you see the OLD IP (192.168.1.6), it means **the app wasn't rebuilt**.

---

## 🚨 Most Common Issues

### 1. App Not Rebuilt ⚠️ **MOST COMMON**
**Symptom:** Still getting network errors  
**Cause:** IP change not applied  
**Fix:** Rebuild the app

### 2. Wrong Network
**Symptom:** Connection timeout  
**Cause:** Phone and PC on different networks  
**Fix:** Connect both to same WiFi

### 3. Server Not Running
**Symptom:** Connection refused  
**Cause:** Node.js server stopped  
**Fix:** Run `node server.js` in `app/src/nodejs`

### 4. Firewall Blocking
**Symptom:** Connection timeout on physical device  
**Cause:** Windows Firewall blocking port 5000  
**Fix:** Allow Node.js through firewall

---

## 🔧 Quick Fixes

### Fix 1: Force Rebuild
```powershell
cd c:\Users\perug\AndroidStudioProjects\ASPIREBRIDGE
.\gradlew.bat clean
.\gradlew.bat assembleDebug
```

### Fix 2: Verify Current IP
```powershell
ipconfig | findstr /i "IPv4"
```
Should show: `10.81.35.251`

### Fix 3: Test API Directly
```powershell
# Test health endpoint
Invoke-RestMethod -Uri http://10.81.35.251:5000/api/health

# Test login endpoint (will fail with invalid credentials, but proves API works)
Invoke-RestMethod -Uri http://10.81.35.251:5000/api/auth/login `
  -Method POST `
  -Body (@{email="test@test.com"; password="test"} | ConvertTo-Json) `
  -ContentType "application/json"
```

---

## 📊 Network Configuration

### Current Setup
```
PC IP Address: 10.81.35.251
Server Port: 5000
API Base URL: http://10.81.35.251:5000/api/
Database: MongoDB Atlas (Cloud)
```

### Testing on Emulator
If using Android Emulator, you might need:
```kotlin
const val BASE_URL = "http://10.0.2.2:5000/api/"
```
(10.0.2.2 is the emulator's alias for localhost)

### Testing on Physical Device
Must use actual IP:
```kotlin
const val BASE_URL = "http://10.81.35.251:5000/api/"
```

---

## 🎯 Action Plan

### Immediate Steps:

1. **REBUILD THE APP** ← Start here!
   - Build > Rebuild Project in Android Studio
   - Or run: `.\gradlew.bat clean assembleDebug`

2. **Run the app** on your device/emulator

3. **Try logging in** with admin credentials:
   - Email: `admin@aspirebridge.com`
   - Password: `admin123`

4. **Check Logcat** for any errors

5. **Report back** with:
   - What error message you see (if any)
   - Logcat output
   - Whether you rebuilt the app

---

## 📝 Verification Commands

Run these to verify everything is working:

```powershell
# 1. Check IP
ipconfig | findstr /i "IPv4"

# 2. Check server
Invoke-RestMethod -Uri http://10.81.35.251:5000/api/health

# 3. Check users exist
Invoke-RestMethod -Uri http://10.81.35.251:5000/api/users

# 4. Check if server is listening
netstat -ano | findstr :5000
```

All should return successful responses.

---

## ✅ Success Criteria

Login is working when:
- ✅ App connects to `10.81.35.251:5000`
- ✅ Logcat shows successful API response
- ✅ User is redirected to dashboard
- ✅ No network errors appear

---

**Next Step:** REBUILD THE APP and try again!

If login still doesn't work after rebuilding, please share:
1. Logcat output (filter by "LOGIN")
2. Exact error message shown
3. Screenshot of the error (if any)

# 🔧 FINAL SOLUTION - Network Connection Fix

**Issue:** Network error even after rebuild  
**New Approach:** Using actual PC IP + Firewall fix  
**Status:** Ready to test

---

## ✅ WHAT I JUST CHANGED

### Changed IP Address:
```kotlin
// OLD (wasn't working)
const val BASE_URL = "http://10.0.2.2:5000/api/"

// NEW (should work now)
const val BASE_URL = "http://10.81.35.251:5000/api/"
```

**Why?** The emulator alias (10.0.2.2) wasn't working. Using your actual PC IP instead.

---

## 🔧 CRITICAL: CHECK WINDOWS FIREWALL

The emulator might be blocked by Windows Firewall!

### Allow Node.js Through Firewall:

**Method 1: Quick Command (Run this)**

Open PowerShell as Administrator and run:

```powershell
New-NetFirewallRule -DisplayName "Node.js Server" -Direction Inbound -Program "C:\Program Files\nodejs\node.exe" -Action Allow
```

**Method 2: Manual Steps**

1. Press **Windows + R**
2. Type: `firewall.cpl`
3. Press Enter
4. Click **"Allow an app or feature through Windows Defender Firewall"**
5. Click **"Change settings"**
6. Click **"Allow another app..."**
7. Browse to: `C:\Program Files\nodejs\node.exe`
8. Click **"Add"**
9. Make sure both **Private** and **Public** are checked
10. Click **OK**

---

## 🎯 NOW REBUILD AGAIN

### In Android Studio:

1. **Build** → **Clean Project** (wait)
2. **Build** → **Rebuild Project** (wait)
3. Click **Run (▶️)**

### Test Login:
```
Email: test@aspirebridge.com
Password: test123
```

---

## 🔍 IF STILL NOT WORKING

### Check if Emulator Can Reach Your PC:

**In Android Studio Terminal:**

```bash
adb shell ping -c 4 10.81.35.251
```

**Expected:** Should see ping responses  
**If fails:** Emulator cannot reach your PC (firewall issue)

---

## 📊 TROUBLESHOOTING CHECKLIST

- [ ] Changed IP to 10.81.35.251 ✅ (just did this)
- [ ] Allowed Node.js through firewall
- [ ] Rebuilt the app
- [ ] Emulator and PC on same network
- [ ] Server is running (node server.js)
- [ ] Used correct credentials (test@aspirebridge.com)

---

## 🚀 ALTERNATIVE: USE LOCALHOST TUNNEL

If firewall is too complicated, use localtunnel:

### In a new terminal:

```bash
npx localtunnel --port 5000
```

This will give you a public URL like: `https://xyz-abc-123.loca.lt`

### Then update AppConfig.kt:

```kotlin
const val BASE_URL = "https://xyz-abc-123.loca.lt/api/"
```

Rebuild and test.

---

## ✅ SUMMARY

**Changed:** IP from 10.0.2.2 to 10.81.35.251  
**Why:** Emulator alias wasn't working  
**Next:** Allow through firewall + rebuild  
**Alternative:** Use localtunnel for public URL  

---

**DO THIS:**
1. Allow Node.js through Windows Firewall
2. Rebuild app (Clean → Rebuild → Run)
3. Test login with test@aspirebridge.com / test123

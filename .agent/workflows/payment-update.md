---
description: Update app with payment flow changes (UPI + Dashboard navigation)
---

# Payment Flow Update Workflow

This workflow rebuilds and installs the app with the latest payment changes:
- UPI enabled in Razorpay
- Navigate to dashboard after successful payment

## Steps:

### 1. Sync Gradle Files
In Android Studio:
- Click **File** → **Sync Project with Gradle Files**
- Wait for sync to complete (check bottom status bar)

### 2. Clean Project
- Click **Build** → **Clean Project**
- Wait for "BUILD SUCCESSFUL" message

### 3. Rebuild Project
- Click **Build** → **Rebuild Project**
- Wait 2-5 minutes for completion
- Look for "BUILD SUCCESSFUL in XXs" message

### 4. Install on Device
Make sure your Samsung device is connected via USB, then:
- Click the green play button (▶️) at the top toolbar, OR
- Click **Run** → **Run 'app'**, OR
- Press **Shift + F10**

### 5. Verify Installation
On your phone:
- Open the AspireBridge app
- Login as aspirant
- Try to book a session
- Click "Pay Now"
- **Verify UPI option appears** in payment methods

### 6. Test Payment Flow
- Select UPI or any payment method
- Complete payment
- **Verify:** Toast message "Booking Successful! ✅" appears
- **Verify:** Navigates to Aspirant Dashboard
- **Verify:** Booked session appears in Bookings tab

## Expected Result:
- ✅ UPI option visible in Razorpay
- ✅ All payment methods available (Cards, Netbanking, Wallet, UPI)
- ✅ After payment, navigates to dashboard
- ✅ Success toast message shows
- ✅ Booked session visible in Bookings tab

## If Build Fails:
1. Check Build output for errors
2. Try **File** → **Invalidate Caches / Restart**
3. Ensure Gradle sync completed successfully
4. Check that all code changes are saved

## If App Doesn't Install:
1. Uninstall old app from phone first
2. Enable USB debugging on phone
3. Accept "Allow USB Debugging" prompt
4. Try running again

## Manual Installation (if Run button doesn't work):
After successful rebuild:
```powershell
cd C:\Users\perug\AndroidStudioProjects\ASPIREBRIDGE
C:\Users\perug\AppData\Local\Android\Sdk\platform-tools\adb.exe install -r app\build\outputs\apk\debug\app-debug.apk
```

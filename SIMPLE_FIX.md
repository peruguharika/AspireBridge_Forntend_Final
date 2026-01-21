# SIMPLE FIX - Use PC IP Address

## Change AppConfig.kt line 23 to:

```kotlin
const val BASE_URL = "http://10.81.35.251:5000/api/"
```

## Then:
1. Save file (Ctrl+S)
2. Build → Rebuild Project
3. Run app
4. Test login

## Allow Firewall:
Run as Administrator:
```
netsh advfirewall firewall add rule name="Node" dir=in action=allow program="C:\Program Files\nodejs\node.exe"
```

This will work!

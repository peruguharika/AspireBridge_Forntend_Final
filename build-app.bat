@echo off
echo ========================================
echo ASPIREBRIDGE - Quick Build Script
echo ========================================
echo.

echo [1/4] Checking Android Studio...
if not exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" (
    echo ERROR: Android SDK not found!
    echo Please build using Android Studio instead.
    pause
    exit /b 1
)

echo [2/4] Cleaning project...
call gradlew.bat clean
if errorlevel 1 (
    echo ERROR: Clean failed! 
    echo Please open Android Studio and build there.
    pause
    exit /b 1
)

echo [3/4] Building APK (this may take 2-5 minutes)...
call gradlew.bat assembleDebug
if errorlevel 1 (
    echo ERROR: Build failed!
    echo Please check the error messages above.
    echo.
    echo TIP: Open Android Studio and use Build -^> Rebuild Project instead.
    pause
    exit /b 1
)

echo [4/4] Checking for connected devices...
"%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" devices

echo.
echo ========================================
echo BUILD SUCCESSFUL!
echo ========================================
echo.
echo APK Location: app\build\outputs\apk\debug\app-debug.apk
echo.
echo To install on connected device, run:
echo "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" install -r app\build\outputs\apk\debug\app-debug.apk
echo.
pause

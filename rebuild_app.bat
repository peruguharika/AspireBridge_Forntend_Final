@echo off
echo ========================================
echo ASPIREBRIDGE - App Rebuild Script
echo ========================================
echo.
echo This will rebuild your app with the new IP configuration
echo.
pause

echo.
echo Step 1: Cleaning old build files...
echo ----------------------------------------
cd /d "%~dp0"
call gradlew.bat clean
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Clean failed!
    echo Try rebuilding from Android Studio instead:
    echo 1. Build -^> Clean Project
    echo 2. Build -^> Rebuild Project
    pause
    exit /b 1
)

echo.
echo Step 2: Rebuilding app...
echo ----------------------------------------
call gradlew.bat assembleDebug
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Build failed!
    echo Check the error messages above.
    pause
    exit /b 1
)

echo.
echo Step 3: Installing on device...
echo ----------------------------------------
call gradlew.bat installDebug
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Install failed!
    echo Make sure your emulator is running.
    pause
    exit /b 1
)

echo.
echo ========================================
echo SUCCESS! App rebuilt and installed!
echo ========================================
echo.
echo Now test login with:
echo Email: test@aspirebridge.com
echo Password: test123
echo.
pause

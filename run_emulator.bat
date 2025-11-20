@echo off
echo ========================================
echo  Farmer AI App - Emulator Runner
echo ========================================
echo.

REM Check if Flutter is installed
where flutter >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Flutter is not installed or not in PATH!
    echo Please install Flutter from: https://docs.flutter.dev/get-started/install
    pause
    exit /b 1
)

echo [OK] Flutter found
echo.

REM Check for emulator
where emulator >nul 2>&1
if %errorlevel% neq 0 (
    echo [WARNING] Android emulator not found in PATH
    echo Please make sure Android SDK is installed
    echo.
)

echo What would you like to do?
echo.
echo 1. List available devices
echo 2. Run on any connected device/emulator
echo 3. Start emulator and run app
echo 4. Build release APK
echo.
set /p choice="Enter choice (1-4): "

if "%choice%"=="1" goto list_devices
if "%choice%"=="2" goto run_app
if "%choice%"=="3" goto start_emulator
if "%choice%"=="4" goto build_apk
echo Invalid choice!
pause
exit /b 1

:list_devices
echo.
echo =====================================
echo Available Devices
echo =====================================
flutter devices
echo.
echo =====================================
echo Available Emulators
echo =====================================
emulator -list-avds
echo.
pause
exit /b 0

:run_app
echo.
echo [INFO] Detecting devices...
flutter devices
echo.
echo [INFO] Running app...
flutter run
pause
exit /b 0

:start_emulator
echo.
echo Available emulators:
emulator -list-avds
echo.
set /p emu_name="Enter emulator name (or press Enter for first available): "

if "%emu_name%"=="" (
    echo [INFO] Getting first available emulator...
    for /f "delims=" %%i in ('emulator -list-avds') do (
        set emu_name=%%i
        goto :found_emulator
    )
    echo [ERROR] No emulators found!
    echo Please create one in Android Studio first.
    pause
    exit /b 1
)

:found_emulator
echo [INFO] Starting emulator: %emu_name%
start /min emulator -avd %emu_name%

echo [INFO] Waiting for emulator to boot...
timeout /t 5 /nobreak >nul

:wait_loop
adb wait-for-device
adb shell getprop sys.boot_completed 2>nul | findstr "1" >nul
if %errorlevel% neq 0 (
    echo     Still booting...
    timeout /t 3 /nobreak >nul
    goto wait_loop
)

echo [OK] Emulator is ready!
echo.
echo [INFO] Running app...
flutter run
pause
exit /b 0

:build_apk
echo.
echo [INFO] Building release APK...
flutter build apk --release
echo.
echo [OK] Build complete!
echo.
echo APK location: build\app\outputs\flutter-apk\app-release.apk
if exist "build\app\outputs\flutter-apk\app-release.apk" (
    for %%A in ("build\app\outputs\flutter-apk\app-release.apk") do echo APK size: %%~zA bytes
)
echo.
pause
exit /b 0

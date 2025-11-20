# 📱 Android Emulator Guide

## Quick Start (Windows)

### Method 1: Simple Command (Recommended)

```bash
cd farmer_ai_app
flutter run
```

Flutter will automatically:
1. Detect any running emulators
2. Launch the app
3. Hot reload on code changes

### Method 2: Use the Batch Script

**Double-click** `run_emulator.bat` or run:

```cmd
cd farmer_ai_app
run_emulator.bat
```

This script will:
- Check Flutter installation
- List available devices
- Start emulator if needed
- Run the app

---

## Setting Up Your First Emulator

### Prerequisites

1. **Android Studio** (includes SDK and emulator)
   - Download: https://developer.android.com/studio
   - Install with default settings

2. **Flutter SDK**
   - Download: https://docs.flutter.dev/get-started/install/windows
   - Add to PATH

### Create Emulator via Android Studio (Easy Way)

#### Step 1: Open Device Manager
```
Android Studio → Tools → Device Manager
(or click the device icon in toolbar)
```

#### Step 2: Create Virtual Device
```
Click "Create Device" button
```

#### Step 3: Choose Hardware
```
Recommended: Pixel 6 or Pixel 7
- Good performance
- Standard screen size
- Modern Android version
```

#### Step 4: Select System Image
```
Recommended: API 33 (Android 13) or API 30 (Android 11)
- Click "Download" if not installed
- Choose "x86_64" image (faster on PC)
```

#### Step 5: Configure AVD
```
AVD Name: Pixel_6_API_33 (or your choice)
Startup orientation: Portrait
Enable: Device Frame
Graphics: Hardware
RAM: 2048 MB (or more if available)
```

#### Step 6: Finish
```
Click "Finish"
Your emulator is ready! ✅
```

---

## Running the App

### Option A: From Command Line

```bash
# Navigate to project
cd farmer_ai_app

# Start emulator (if not running)
# Replace with your emulator name
emulator -avd Pixel_6_API_33

# In another terminal, run the app
flutter run
```

### Option B: From Android Studio

```
1. Open Android Studio
2. Open folder: farmer_ai_app
3. Click Device Manager → Start emulator (▶️)
4. Click Run (▶️) or press Shift+F10
```

### Option C: Use VS Code

```
1. Open VS Code
2. Open folder: farmer_ai_app
3. Press F5
4. Select "Dart & Flutter"
5. Choose your emulator from list
```

---

## Useful Commands

### Check Connected Devices
```bash
flutter devices
```

Output example:
```
3 connected devices:

sdk gphone64 x86 64 (mobile) • emulator-5554 • android-x86_64 • Android 13 (API 33)
Windows (desktop)            • windows       • windows-x64    • Microsoft Windows [Version 10.0.19045.3803]
Chrome (web)                 • chrome        • web-javascript • Google Chrome 119.0.6045.199
```

### List Available Emulators
```bash
emulator -list-avds
```

### Start Specific Emulator
```bash
# Replace Pixel_6_API_33 with your emulator name
emulator -avd Pixel_6_API_33
```

### Start Emulator in Background
```bash
start /min emulator -avd Pixel_6_API_33
```

### Kill All Emulators
```bash
adb emu kill
```

### Check Emulator Status
```bash
adb devices
```

---

## Troubleshooting

### Problem: "No devices found"

**Solution:**
```bash
# Check emulator is running
adb devices

# If no devices, start emulator
emulator -list-avds
emulator -avd YOUR_EMULATOR_NAME
```

### Problem: Emulator is slow

**Solutions:**
1. Enable Hardware Acceleration (HAXM on Intel, WHPX on Windows)
2. Increase RAM in AVD settings (2048+ MB)
3. Use x86_64 image (not ARM)
4. Close other programs
5. Use "Cold Boot" instead of "Quick Boot"

**Check HAXM:**
```bash
# In Android Studio
Tools → SDK Manager → SDK Tools → Intel x86 Emulator Accelerator (HAXM)
```

### Problem: App crashes on emulator

**Solutions:**
```bash
# Clear Flutter cache
flutter clean
flutter pub get

# Uninstall from emulator
adb uninstall com.example.farmer_ai_app

# Reinstall
flutter run
```

### Problem: "emulator: command not found"

**Solution:** Add Android SDK to PATH

**Windows:**
```
1. Open System Properties → Environment Variables
2. Add to PATH:
   C:\Users\YOUR_USERNAME\AppData\Local\Android\Sdk\emulator
   C:\Users\YOUR_USERNAME\AppData\Local\Android\Sdk\platform-tools
```

**Verify:**
```bash
emulator -version
adb version
```

### Problem: Emulator stuck at boot

**Solutions:**
```bash
# Method 1: Cold boot
emulator -avd YOUR_EMULATOR -no-snapshot-load

# Method 2: Wipe data
emulator -avd YOUR_EMULATOR -wipe-data

# Method 3: Delete and recreate emulator in Device Manager
```

---

## Performance Tips

### 1. Recommended Emulator Settings

```
RAM: 2048 MB (minimum) or 4096 MB (better)
VM Heap: 512 MB
Internal Storage: 2048 MB
SD Card: Not needed
Graphics: Hardware - GLES 2.0
Multi-Core CPU: 4 cores (if available)
```

### 2. Use Release Build for Testing

```bash
# Debug build (slower, ~200 MB)
flutter run

# Release build (faster, ~110 MB)
flutter run --release
```

### 3. Disable Animations (if slow)

In emulator:
```
Settings → Developer Options → Window animation scale → Animation off
Settings → Developer Options → Transition animation scale → Animation off
Settings → Developer Options → Animator duration scale → Animation off
```

### 4. Use Physical Device (if available)

Physical devices are often faster:
```bash
# Enable USB debugging on phone
# Connect via USB
flutter run
```

---

## Expected Behavior

### First Launch
```
1. App opens (1-2 seconds)
2. Shows welcome message
3. Ready for questions
```

### First Query
```
1. User types question
2. Shows "Thinking..." (2-5 seconds - loading model)
3. Generates response (3-10 seconds)
4. Displays answer
```

### Subsequent Queries
```
1. User types question
2. Shows "Thinking..." (3-10 seconds)
3. Displays answer
```

---

## Emulator Specifications for This App

### Minimum Requirements
- Android API 24+ (Android 7.0)
- 200 MB free RAM
- x86_64 or ARM64 architecture
- 150 MB storage for app

### Recommended
- Android API 30+ (Android 11+)
- 512 MB free RAM
- x86_64 architecture (faster on PC)
- Hardware graphics acceleration

### Tested Configurations

| Emulator | API | Performance |
|----------|-----|-------------|
| Pixel 6 | 33 | Excellent (3-5s) |
| Pixel 5 | 30 | Good (5-8s) |
| Nexus 5X | 28 | Acceptable (8-12s) |

---

## Quick Reference Card

```bash
# Setup (one time)
1. Install Android Studio
2. Create emulator in Device Manager
3. cd farmer_ai_app

# Every time
1. emulator -avd YOUR_EMULATOR_NAME
2. flutter run

# Or just
flutter run  # (if emulator already running)
```

---

## Video Tutorial (Recommended)

Search YouTube for:
- "How to create Android emulator in Android Studio"
- "Flutter Android emulator setup"

---

## Still Stuck?

Check logs:
```bash
# Flutter logs
flutter run --verbose

# Android logs
adb logcat | grep flutter
```

For more help, see:
- [Flutter Documentation](https://docs.flutter.dev/get-started/install/windows)
- [Android Studio Emulator Docs](https://developer.android.com/studio/run/emulator)

---

**That's it! Your app should now run on the emulator.** 🚀

The first query will take 5-10 seconds (model loading), then subsequent queries are faster (3-8 seconds).

Happy testing! 🌾

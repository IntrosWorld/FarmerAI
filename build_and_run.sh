#!/bin/bash

echo "🌾 Farmer AI App - Build Script"
echo "================================"
echo ""

# Check if Flutter is installed
if ! command -v flutter &> /dev/null
then
    echo "❌ Flutter is not installed!"
    echo "📥 Please install Flutter from: https://docs.flutter.dev/get-started/install"
    exit 1
fi

echo "✅ Flutter found: $(flutter --version | head -n 1)"
echo ""

# Check if model files exist
if [ ! -f "assets/farmer_model_torchscript.pt" ]; then
    echo "❌ Model file not found: assets/farmer_model_torchscript.pt"
    exit 1
fi

if [ ! -f "assets/vocab.json" ]; then
    echo "❌ Vocab file not found: assets/vocab.json"
    exit 1
fi

if [ ! -f "assets/merges.txt" ]; then
    echo "❌ Merges file not found: assets/merges.txt"
    exit 1
fi

echo "✅ Model files verified:"
echo "   - farmer_model_torchscript.pt ($(du -h assets/farmer_model_torchscript.pt | cut -f1))"
echo "   - vocab.json ($(du -h assets/vocab.json | cut -f1))"
echo "   - merges.txt ($(du -h assets/merges.txt | cut -f1))"
echo ""

# Clean previous builds
echo "🧹 Cleaning previous builds..."
flutter clean

# Get dependencies
echo "📦 Getting Flutter dependencies..."
flutter pub get

# Ask user what they want to do
echo ""
echo "What would you like to do?"
echo "1) Run on connected device/emulator (debug mode)"
echo "2) Build release APK"
echo "3) Start emulator (if available)"
echo "4) List available devices"
read -p "Enter choice (1-4): " choice

case $choice in
    1)
        echo ""
        echo "🔍 Detecting devices..."
        flutter devices
        echo ""
        echo "🚀 Running on connected device/emulator..."
        flutter run
        ;;
    2)
        echo ""
        echo "🏗️ Building release APK..."
        flutter build apk --release
        echo ""
        echo "✅ Build complete!"
        echo "📦 APK location: build/app/outputs/flutter-apk/app-release.apk"
        echo "📊 APK size: $(du -h build/app/outputs/flutter-apk/app-release.apk | cut -f1)"
        ;;
    3)
        echo ""
        echo "📱 Available emulators:"
        emulator -list-avds
        echo ""
        read -p "Enter emulator name: " emu_name
        echo "🚀 Starting emulator: $emu_name"
        emulator -avd "$emu_name" &
        echo ""
        echo "⏳ Waiting for emulator to boot (30 seconds)..."
        sleep 30
        echo "🚀 Running app..."
        flutter run
        ;;
    4)
        echo ""
        echo "🔍 Available devices:"
        flutter devices
        echo ""
        echo "📱 Available emulators:"
        emulator -list-avds
        ;;
    *)
        echo "❌ Invalid choice"
        exit 1
        ;;
esac

echo ""
echo "🎉 Done!"

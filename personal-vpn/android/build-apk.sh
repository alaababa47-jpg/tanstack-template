#!/bin/bash
set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

echo -e "${GREEN}=== Build Personal VPN APK ===${NC}"
echo ""

# Check Java
if ! command -v java &>/dev/null; then
    echo -e "${RED}Java not found. Install JDK 17:${NC}"
    echo "  Ubuntu/Debian: sudo apt install openjdk-17-jdk"
    echo "  macOS:         brew install openjdk@17"
    exit 1
fi

JAVA_VER=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VER" -lt 17 ]; then
    echo -e "${RED}Need Java 17+. Found Java $JAVA_VER${NC}"
    exit 1
fi

# Check Android SDK
if [ -z "$ANDROID_HOME" ] && [ -z "$ANDROID_SDK_ROOT" ]; then
    echo -e "${RED}ANDROID_HOME not set.${NC}"
    echo "  Set it to your Android SDK path, e.g.:"
    echo "  export ANDROID_HOME=\$HOME/Android/Sdk"
    echo ""
    echo "  Or install Android Studio which sets this automatically."
    exit 1
fi

# Check VpnConfig is filled in
CONFIG_FILE="app/src/main/java/com/personalvpn/app/VpnConfig.kt"
if grep -q "REPLACE_WITH" "$CONFIG_FILE"; then
    echo -e "${RED}VpnConfig.kt not configured yet!${NC}"
    echo ""
    echo "  Run on your server:  ./get-android-config.sh"
    echo "  Then fill in:        $CONFIG_FILE"
    echo ""
    exit 1
fi

echo -e "${YELLOW}Building release APK...${NC}"
./gradlew assembleRelease

APK_PATH="app/build/outputs/apk/release/app-release.apk"
if [ -f "$APK_PATH" ]; then
    echo ""
    echo -e "${GREEN}=== Build Successful! ===${NC}"
    echo ""
    echo -e "  APK: ${GREEN}$(pwd)/$APK_PATH${NC}"
    echo ""
    echo -e "${YELLOW}Install on your Android device:${NC}"
    echo "  Option A (USB cable):"
    echo "    adb install $APK_PATH"
    echo ""
    echo "  Option B (manual):"
    echo "    1. Copy the APK to your phone"
    echo "    2. Enable 'Install unknown apps' in Settings"
    echo "    3. Tap the APK file to install"
    echo ""
else
    echo -e "${RED}Build failed — check output above.${NC}"
    exit 1
fi

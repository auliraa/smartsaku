#!/bin/bash

# SmartSaku Emulator Startup Script
# This script starts your Android emulator with proper network configuration

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Configuration
ANDROID_SDK_ROOT="$HOME/Library/Android/sdk"
EMULATOR_PATH="$ANDROID_SDK_ROOT/emulator"
DEFAULT_AVD="Pixel_8"
DNS_SERVERS="8.8.8.8,8.8.4.4"

echo -e "${BLUE}🚀 SmartSaku Emulator Launcher${NC}"
echo "================================="

# Check if Android SDK exists
if [ ! -d "$ANDROID_SDK_ROOT" ]; then
    echo -e "${RED}❌ Android SDK not found at: $ANDROID_SDK_ROOT${NC}"
    exit 1
fi

# Check if emulator binary exists
if [ ! -f "$EMULATOR_PATH/emulator" ]; then
    echo -e "${RED}❌ Emulator binary not found at: $EMULATOR_PATH/emulator${NC}"
    exit 1
fi

# Function to list available AVDs
list_avds() {
    echo -e "${BLUE}Available AVDs:${NC}"
    "$EMULATOR_PATH/emulator" -list-avds
}

# Check if AVD name is provided as argument
if [ $# -eq 0 ]; then
    AVD_NAME="$DEFAULT_AVD"
    echo -e "${YELLOW}ℹ️  No AVD specified, using default: $AVD_NAME${NC}"
else
    AVD_NAME="$1"
    echo -e "${BLUE}📱 Using AVD: $AVD_NAME${NC}"
fi

# Verify AVD exists
AVAILABLE_AVDS=$("$EMULATOR_PATH/emulator" -list-avds)
if ! echo "$AVAILABLE_AVDS" | grep -q "^$AVD_NAME$"; then
    echo -e "${RED}❌ AVD '$AVD_NAME' not found!${NC}"
    echo ""
    list_avds
    exit 1
fi

# Kill any existing emulator processes
echo -e "${YELLOW}🔄 Stopping existing emulators...${NC}"
adb kill-server > /dev/null 2>&1

# Start emulator with proper configuration
echo -e "${GREEN}🎯 Starting emulator with configuration:${NC}"
echo "  📱 AVD: $AVD_NAME"
echo "  🌐 DNS: $DNS_SERVERS"
echo "  ❄️  Cold boot enabled"
echo ""

cd "$EMULATOR_PATH"

# Start emulator in background with all necessary flags
./emulator -avd "$AVD_NAME" \
    -dns-server "$DNS_SERVERS" \
    -no-snapshot-load \
    -netdelay none \
    -netspeed full \
    -no-audio \
    -gpu auto &

EMULATOR_PID=$!

echo -e "${GREEN}✅ Emulator started successfully!${NC}"
echo -e "${BLUE}📝 Process ID: $EMULATOR_PID${NC}"
echo ""
echo -e "${YELLOW}💡 Tip: The emulator is running in the background${NC}"
echo -e "${YELLOW}💡 To stop it: kill $EMULATOR_PID${NC}"
echo ""
echo -e "${GREEN}🔗 Now you can run your SmartSaku app!${NC}"
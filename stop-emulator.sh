#!/bin/bash

# SmartSaku Emulator Stop Script

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${BLUE}🛑 SmartSaku Emulator Stopper${NC}"
echo "==============================="

# Kill all emulator processes
echo -e "${YELLOW}🔄 Stopping all emulators...${NC}"

# Kill emulator processes
EMULATOR_PIDS=$(pgrep -f "emulator.*-avd")
if [ -n "$EMULATOR_PIDS" ]; then
    echo -e "${BLUE}📱 Found running emulators: $EMULATOR_PIDS${NC}"
    kill $EMULATOR_PIDS
    echo -e "${GREEN}✅ Emulators stopped${NC}"
else
    echo -e "${YELLOW}ℹ️  No running emulators found${NC}"
fi

# Kill adb server
echo -e "${YELLOW}🔄 Stopping ADB server...${NC}"
adb kill-server > /dev/null 2>&1
echo -e "${GREEN}✅ ADB server stopped${NC}"

echo -e "${GREEN}🎯 All done! Emulators have been stopped.${NC}"
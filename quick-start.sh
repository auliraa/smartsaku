#!/bin/bash

# Quick Start Script for SmartSaku Development

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${BLUE}🚀 SmartSaku Quick Start${NC}"
echo "========================"

echo -e "${YELLOW}1. Starting emulator with network fix...${NC}"
./start-emulator.sh &

echo -e "${YELLOW}2. Waiting for emulator to start...${NC}"
sleep 5

echo -e "${YELLOW}3. Building and installing app...${NC}"
./gradlew installDebug

echo -e "${GREEN}✅ SmartSaku is ready!${NC}"
echo -e "${BLUE}📱 Check your emulator${NC}"
#!/bin/bash
# =============================================================
# Hospital Management System - Build Script
# =============================================================
# Prerequisites: Java JDK 11 or higher
# =============================================================

echo "=========================================="
echo " Hospital Management System - Build Script"
echo "=========================================="

# Check Java
if ! command -v javac &> /dev/null; then
    echo "[ERROR] Java JDK not found. Please install JDK 11 or higher."
    echo "  Ubuntu/Debian: sudo apt install default-jdk"
    echo "  Windows: Download from https://adoptium.net"
    exit 1
fi

echo "[INFO] Java version: $(javac -version 2>&1)"

# Create output directories
mkdir -p out
mkdir -p dist

echo "[INFO] Compiling source files..."
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt

if [ $? -ne 0 ]; then
    echo "[ERROR] Compilation failed!"
    exit 1
fi
echo "[INFO] Compilation successful."

# Package JAR
echo "[INFO] Creating JAR file..."
jar cfm dist/HospitalMS.jar manifest.txt -C out .

if [ $? -eq 0 ]; then
    echo "[SUCCESS] JAR created: dist/HospitalMS.jar"
    echo ""
    echo "  Run with: java -jar dist/HospitalMS.jar"
else
    echo "[ERROR] JAR creation failed!"
    exit 1
fi

echo "=========================================="
echo " Build complete!"
echo "=========================================="

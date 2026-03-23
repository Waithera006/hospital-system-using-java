@echo off
REM =============================================================
REM Hospital Management System - Windows Build Script
REM =============================================================
echo ==========================================
echo  Hospital Management System - Build
echo ==========================================

where javac >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Java JDK not found. Install JDK 11+ from https://adoptium.net
    pause
    exit /b 1
)

echo [INFO] Java version:
javac -version

if not exist out mkdir out
if not exist dist mkdir dist

echo [INFO] Compiling...
dir /b /s src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed!
    pause
    exit /b 1
)
echo [INFO] Compilation successful.

echo [INFO] Creating JAR...
jar cfm dist\HospitalMS.jar manifest.txt -C out .

echo [SUCCESS] dist\HospitalMS.jar created!
echo Run with: java -jar dist\HospitalMS.jar
pause

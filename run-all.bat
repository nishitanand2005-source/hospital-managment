@echo off
REM Hospital Management System - Run Script
REM This script starts the application using the pre-built JAR

REM Change to the directory where this batch file is located
cd /d "%~dp0"

echo =====================================
echo Hospital Management System
echo SDG-3: Good Health and Well-Being
echo =====================================
echo.
echo Working directory: %CD%
echo.

REM Check if Java is installed
echo [1/3] Checking Java installation...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    echo.
    echo Please install OpenJDK 17 or higher from: https://adoptium.net/
    echo After installation, set JAVA_HOME and add to PATH
    echo.
    pause
    exit /b 1
)

echo Java found!
java -version 2>&1 | findstr "version"
echo.

REM Check if JAR exists
echo [2/3] Looking for application JAR...
if exist "target\hospital-management-full.jar" (
    set JAR_PATH=target\hospital-management-full.jar
    echo Found JAR at: %JAR_PATH%
) else (
    echo ERROR: Application JAR not found at target\hospital-management-full.jar
    echo.
    echo Current directory: %CD%
    echo.
    echo Please build the project first:
    echo    mvn clean package
    echo.
    echo Or use build-and-run.bat to build and run automatically
    echo.
    pause
    exit /b 1
)
echo.

REM Start the application with more memory
echo [3/3] Starting Hospital Management System...
echo.
echo =====================================
echo Server will start on http://localhost:8080
echo JavaFX UI will launch automatically
echo Press Ctrl+C to stop the server
echo =====================================
echo.

REM Run with increased memory allocation (1GB heap)
java -Xmx1024m -jar %JAR_PATH%

REM If we get here, the application has stopped
echo.
echo Application stopped.
pause

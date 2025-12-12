@echo off
REM Hospital Management System - Build and Run Script
REM This script builds the project from source and then runs it

echo =====================================
echo Hospital Management System
echo Build and Run Script
echo =====================================
echo.

REM Check if Java is installed
echo [1/4] Checking Java installation...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    echo.
    echo Please install OpenJDK 17 from: https://adoptium.net/
    echo.
    pause
    exit /b 1
)
echo Java OK
echo.

REM Check if Maven is installed
echo [2/4] Checking Maven installation...
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo.
    echo Please install Apache Maven from: https://maven.apache.org/download.cgi
    echo.
    pause
    exit /b 1
)
echo Maven OK
mvn -version
echo.

REM Build the project
echo [3/4] Building project with Maven...
echo This may take a few minutes on first run (downloading dependencies)
echo.
call mvn clean package -DskipTests
if %errorlevel% neq 0 (
    echo.
    echo ERROR: Maven build failed
    echo Check the output above for errors
    echo.
    pause
    exit /b 1
)
echo.
echo Build successful!
echo.

REM Run the application
echo [4/4] Starting Hospital Management System...
echo.
echo =====================================
echo Server will start on http://localhost:8080
echo JavaFX UI will launch automatically
echo Press Ctrl+C to stop the server
echo =====================================
echo.

java -jar target\hospital-management-full.jar

REM If we get here, the application has stopped
echo.
echo Application stopped.
pause

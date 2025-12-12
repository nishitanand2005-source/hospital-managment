@echo off
REM Simple launcher - just double-click this!

REM Go to this script's directory
cd /d "%~dp0"

echo.
echo ========================================
echo   Hospital Management System Launcher
echo ========================================
echo.
echo Starting application...
echo.

REM Run with 1GB memory
java -Xmx1024m -jar target\hospital-management-full.jar

echo.
echo Application closed.
echo.
pause

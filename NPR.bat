@echo off
REM ============================================
REM   NPR Hospital Management System
REM   Quick Launch Script
REM ============================================

title NPR Hospital Management System

color 0B
echo.
echo ============================================================
echo.
echo   ███╗   ██╗██████╗ ██████╗ 
echo   ████╗  ██║██╔══██╗██╔══██╗
echo   ██╔██╗ ██║██████╔╝██████╔╝
echo   ██║╚██╗██║██╔═══╝ ██╔══██╗
echo   ██║ ╚████║██║     ██║  ██║
echo   ╚═╝  ╚═══╝╚═╝     ╚═╝  ╚═╝
echo.
echo   Hospital Management System - Version 2.5
echo   Professional Edition
echo.
echo   Developed by: NISHIT ^| PAYAL ^| RIYA
echo.
echo ============================================================
echo.
echo [NPR] Starting application...
echo.

REM Check if compiled
if not exist "target\classes\com\example\hospital\ui\HospitalAppEnhanced.class" (
    echo [NPR] Compiling application...
    call build-and-run.bat
) else (
    echo [NPR] Launching Hospital Management System...
    echo.
    echo ----------------------------------------
    echo Login credentials:
    echo   Username: admin
    echo   Password: admin123
    echo ----------------------------------------
    echo.
    echo [TIP] NPR - NISHIT, PAYAL, RIYA
    echo.
    
    REM Run with JavaFX modules properly configured
    java --module-path "portable/lib" ^
         --add-modules javafx.controls ^
         -cp "portable/lib/*;target/classes" ^
         com.example.hospital.ui.HospitalAppEnhanced
    
    echo.
    echo [NPR] Application closed
)

echo.
pause

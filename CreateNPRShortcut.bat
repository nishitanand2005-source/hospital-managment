@echo off
REM ============================================
REM   Create Desktop Shortcut for NPR
REM   Hospital Management System
REM ============================================

setlocal enabledelayedexpansion

echo.
echo ========================================
echo   NPR Desktop Shortcut Creator
echo ========================================
echo.

REM Get current directory
set CURRENT_DIR=%~dp0
set CURRENT_DIR=%CURRENT_DIR:~0,-1%

REM Get Desktop path
for /f "usebackq tokens=3*" %%A in (`reg query "HKCU\Software\Microsoft\Windows\CurrentVersion\Explorer\User Shell Folders" /v Desktop`) do set DESKTOP=%%B
for /f "delims=" %%a in ('echo %DESKTOP%') do set DESKTOP=%%a

REM Expand environment variables
call set DESKTOP=%DESKTOP%

echo [INFO] Desktop location: %DESKTOP%
echo [INFO] Application location: %CURRENT_DIR%
echo.

REM Create VBS script to make shortcut
set SHORTCUT_PATH=%DESKTOP%\NPR Hospital.lnk
set TARGET_PATH=%CURRENT_DIR%\NPR.bat
set ICON_PATH=%SystemRoot%\System32\SHELL32.dll,13

echo Set oWS = WScript.CreateObject("WScript.Shell") > CreateShortcut.vbs
echo sLinkFile = "%SHORTCUT_PATH%" >> CreateShortcut.vbs
echo Set oLink = oWS.CreateShortcut(sLinkFile) >> CreateShortcut.vbs
echo oLink.TargetPath = "%TARGET_PATH%" >> CreateShortcut.vbs
echo oLink.WorkingDirectory = "%CURRENT_DIR%" >> CreateShortcut.vbs
echo oLink.Description = "NPR Hospital Management System - NISHIT, PAYAL, RIYA" >> CreateShortcut.vbs
echo oLink.IconLocation = "%ICON_PATH%" >> CreateShortcut.vbs
echo oLink.Save >> CreateShortcut.vbs

REM Execute VBS script
cscript //nologo CreateShortcut.vbs

REM Clean up
del CreateShortcut.vbs

if exist "%SHORTCUT_PATH%" (
    echo [SUCCESS] Desktop shortcut created successfully!
    echo.
    echo Shortcut name: NPR Hospital
    echo Location: %DESKTOP%
    echo.
    echo You can now double-click "NPR Hospital" on your desktop
    echo to launch the Hospital Management System!
    echo.
    echo [TIP] NPR stands for: NISHIT, PAYAL, RIYA
) else (
    echo [ERROR] Failed to create shortcut
)

echo.
echo ========================================
pause

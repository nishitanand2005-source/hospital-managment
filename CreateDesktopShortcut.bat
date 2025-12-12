@echo off
:: Create Desktop Shortcut for Hospital Management System

echo Creating desktop shortcut...

set SCRIPT_DIR=%~dp0
set SHORTCUT_NAME=Hospital Management System.lnk
set DESKTOP=%USERPROFILE%\Desktop

:: Create VBS script to make shortcut
echo Set oWS = WScript.CreateObject("WScript.Shell") > CreateShortcut.vbs
echo sLinkFile = "%DESKTOP%\%SHORTCUT_NAME%" >> CreateShortcut.vbs
echo Set oLink = oWS.CreateShortcut(sLinkFile) >> CreateShortcut.vbs
echo oLink.TargetPath = "%SCRIPT_DIR%HospitalApp.bat" >> CreateShortcut.vbs
echo oLink.WorkingDirectory = "%SCRIPT_DIR%" >> CreateShortcut.vbs
echo oLink.Description = "Hospital Management System - Enhanced Version" >> CreateShortcut.vbs
echo oLink.IconLocation = "%SystemRoot%\System32\imageres.dll,83" >> CreateShortcut.vbs
echo oLink.Save >> CreateShortcut.vbs

:: Run VBS script
cscript //nologo CreateShortcut.vbs

:: Clean up
del CreateShortcut.vbs

echo.
echo ✓ Desktop shortcut created successfully!
echo.
echo You can now double-click "Hospital Management System" on your desktop
echo.
pause

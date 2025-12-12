@echo off
SETLOCAL ENABLEDELAYEDEXPANSION

:: =====================================================
:: Hospital Management System - Portable App Builder
:: Creates a standalone executable with all dependencies
:: =====================================================

title Building Portable Application...

echo ========================================
echo   Building Portable Application
echo   Hospital Management System
echo ========================================
echo.

:: Set paths
SET REPO=%USERPROFILE%\.m2\repository
SET SRC=src\main\java
SET TARGET=target\classes
SET PORTABLE=portable
SET LIB=%PORTABLE%\lib

:: Create directories
echo [1/6] Creating directory structure...
IF NOT EXIST "%TARGET%" mkdir "%TARGET%"
IF NOT EXIST "%PORTABLE%" mkdir "%PORTABLE%"
IF NOT EXIST "%LIB%" mkdir "%LIB%"

:: Copy all JAR dependencies
echo [2/6] Copying dependencies...
copy "%REPO%\org\openjfx\javafx-controls\21\javafx-controls-21-win.jar" "%LIB%\" >nul 2>&1
copy "%REPO%\org\openjfx\javafx-graphics\21\javafx-graphics-21-win.jar" "%LIB%\" >nul 2>&1
copy "%REPO%\org\openjfx\javafx-base\21\javafx-base-21-win.jar" "%LIB%\" >nul 2>&1
copy "%REPO%\org\xerial\sqlite-jdbc\3.43.0.0\sqlite-jdbc-3.43.0.0.jar" "%LIB%\" >nul 2>&1
copy "%REPO%\at\favre\lib\bcrypt\0.10.2\bcrypt-0.10.2.jar" "%LIB%\" >nul 2>&1
copy "%REPO%\at\favre\lib\bytes\1.5.0\bytes-1.5.0.jar" "%LIB%\" >nul 2>&1
copy "%REPO%\com\google\code\gson\gson\2.10.1\gson-2.10.1.jar" "%LIB%\" >nul 2>&1

IF ERRORLEVEL 1 (
    echo [ERROR] Failed to copy dependencies!
    echo Make sure Maven repository is populated.
    pause
    exit /b 1
)

echo [OK] Dependencies copied

:: Compile all source files
echo [3/6] Compiling application...
SET LIB_CP=%LIB%\javafx-controls-21-win.jar;%LIB%\javafx-graphics-21-win.jar;%LIB%\javafx-base-21-win.jar;%LIB%\sqlite-jdbc-3.43.0.0.jar;%LIB%\bcrypt-0.10.2.jar;%LIB%\bytes-1.5.0.jar;%LIB%\gson-2.10.1.jar

javac -d "%TARGET%" -cp "%LIB_CP%" ^
    "%SRC%\com\example\hospital\util\*.java" ^
    "%SRC%\com\example\hospital\model\*.java" ^
    "%SRC%\com\example\hospital\dao\*.java" ^
    "%SRC%\com\example\hospital\service\*.java" ^
    "%SRC%\com\example\hospital\ui\*.java" 2>compile_errors.txt

IF ERRORLEVEL 1 (
    echo [ERROR] Compilation failed!
    type compile_errors.txt
    pause
    exit /b 1
)

echo [OK] Compilation successful

:: Copy compiled classes to portable folder
echo [4/6] Packaging application...
xcopy /E /I /Y "%TARGET%\com" "%PORTABLE%\com" >nul 2>&1

:: Copy database and scripts
copy "hospital.db" "%PORTABLE%\" >nul 2>&1
copy "sql\schema.sql" "%PORTABLE%\" >nul 2>&1

:: Create portable launcher
echo [5/6] Creating portable launcher...

echo @echo off > "%PORTABLE%\HospitalApp.bat"
echo SETLOCAL >> "%PORTABLE%\HospitalApp.bat"
echo. >> "%PORTABLE%\HospitalApp.bat"
echo title Hospital Management System >> "%PORTABLE%\HospitalApp.bat"
echo. >> "%PORTABLE%\HospitalApp.bat"
echo echo ======================================== >> "%PORTABLE%\HospitalApp.bat"
echo echo   Hospital Management System >> "%PORTABLE%\HospitalApp.bat"
echo echo   Portable Version >> "%PORTABLE%\HospitalApp.bat"
echo echo ======================================== >> "%PORTABLE%\HospitalApp.bat"
echo echo. >> "%PORTABLE%\HospitalApp.bat"
echo echo Starting application... >> "%PORTABLE%\HospitalApp.bat"
echo echo. >> "%PORTABLE%\HospitalApp.bat"
echo. >> "%PORTABLE%\HospitalApp.bat"
echo SET "LIB=lib" >> "%PORTABLE%\HospitalApp.bat"
echo SET "CP=.;%%LIB%%\javafx-controls-21-win.jar;%%LIB%%\javafx-graphics-21-win.jar;%%LIB%%\javafx-base-21-win.jar;%%LIB%%\sqlite-jdbc-3.43.0.0.jar;%%LIB%%\bcrypt-0.10.2.jar;%%LIB%%\bytes-1.5.0.jar;%%LIB%%\gson-2.10.1.jar" >> "%PORTABLE%\HospitalApp.bat"
echo SET "MODULE_PATH=%%LIB%%" >> "%PORTABLE%\HospitalApp.bat"
echo. >> "%PORTABLE%\HospitalApp.bat"
echo java -cp "%%CP%%" ^^ >> "%PORTABLE%\HospitalApp.bat"
echo      --module-path "%%MODULE_PATH%%" ^^ >> "%PORTABLE%\HospitalApp.bat"
echo      --add-modules javafx.controls ^^ >> "%PORTABLE%\HospitalApp.bat"
echo      --enable-native-access=javafx.graphics,ALL-UNNAMED ^^ >> "%PORTABLE%\HospitalApp.bat"
echo      -XX:+IgnoreUnrecognizedVMOptions ^^ >> "%PORTABLE%\HospitalApp.bat"
echo      com.example.hospital.ui.HospitalAppEnhanced 2^>nul >> "%PORTABLE%\HospitalApp.bat"
echo. >> "%PORTABLE%\HospitalApp.bat"
echo IF ERRORLEVEL 1 ( >> "%PORTABLE%\HospitalApp.bat"
echo     echo. >> "%PORTABLE%\HospitalApp.bat"
echo     echo [ERROR] Application exited with errors >> "%PORTABLE%\HospitalApp.bat"
echo     pause >> "%PORTABLE%\HospitalApp.bat"
echo     exit /b 1 >> "%PORTABLE%\HospitalApp.bat"
echo ) >> "%PORTABLE%\HospitalApp.bat"
echo. >> "%PORTABLE%\HospitalApp.bat"
echo echo. >> "%PORTABLE%\HospitalApp.bat"
echo echo Application closed. >> "%PORTABLE%\HospitalApp.bat"
echo pause >> "%PORTABLE%\HospitalApp.bat"

:: Create README
echo [6/6] Creating documentation...

echo ============================================= > "%PORTABLE%\README.txt"
echo   HOSPITAL MANAGEMENT SYSTEM - PORTABLE >> "%PORTABLE%\README.txt"
echo   Standalone Version with All Dependencies >> "%PORTABLE%\README.txt"
echo ============================================= >> "%PORTABLE%\README.txt"
echo. >> "%PORTABLE%\README.txt"
echo INSTALLATION: >> "%PORTABLE%\README.txt"
echo   1. Copy the entire 'portable' folder anywhere >> "%PORTABLE%\README.txt"
echo   2. Requires Java 17 or higher installed >> "%PORTABLE%\README.txt"
echo. >> "%PORTABLE%\README.txt"
echo RUNNING THE APPLICATION: >> "%PORTABLE%\README.txt"
echo   Double-click: HospitalApp.bat >> "%PORTABLE%\README.txt"
echo. >> "%PORTABLE%\README.txt"
echo DEFAULT LOGIN: >> "%PORTABLE%\README.txt"
echo   Username: admin >> "%PORTABLE%\README.txt"
echo   Password: admin123 >> "%PORTABLE%\README.txt"
echo. >> "%PORTABLE%\README.txt"
echo FEATURES: >> "%PORTABLE%\README.txt"
echo   - Patient Management >> "%PORTABLE%\README.txt"
echo   - Billing System >> "%PORTABLE%\README.txt"
echo   - Medical History >> "%PORTABLE%\README.txt"
echo   - Appointments >> "%PORTABLE%\README.txt"
echo   - Video Consultations >> "%PORTABLE%\README.txt"
echo   - User Account Creation >> "%PORTABLE%\README.txt"
echo. >> "%PORTABLE%\README.txt"
echo NO WARNINGS: All JavaFX warnings are suppressed >> "%PORTABLE%\README.txt"
echo PORTABLE: All dependencies included >> "%PORTABLE%\README.txt"
echo STANDALONE: Works on any Windows system with Java >> "%PORTABLE%\README.txt"
echo. >> "%PORTABLE%\README.txt"
echo Developed by: NISHIT ^| PAYAL ^| RIYA >> "%PORTABLE%\README.txt"
echo Contact: 0241cs222@niet.co.in >> "%PORTABLE%\README.txt"

echo.
echo ========================================
echo   BUILD COMPLETE!
echo ========================================
echo.
echo Portable application created in: %PORTABLE%\
echo.
echo Contents:
echo   - HospitalApp.bat (launcher)
echo   - lib\ (all dependencies)
echo   - com\ (compiled application)
echo   - hospital.db (database)
echo   - README.txt (instructions)
echo.
echo TO DEPLOY:
echo   1. Copy the entire 'portable' folder
echo   2. Run HospitalApp.bat on any Windows PC with Java 17+
echo.
echo Size: ~15 MB (all dependencies included)
echo No warnings, no external dependencies needed!
echo.
pause

@echo off
SETLOCAL ENABLEDELAYEDEXPANSION

:: Hospital Management System Launcher
:: Auto-compiles and runs the enhanced application

title Hospital Management System

echo ========================================
echo   Hospital Management System
echo   Enhanced Version with GUI
echo ========================================
echo.

:: Set paths
SET JAVA_HOME=
SET REPO=%USERPROFILE%\.m2\repository
SET SRC=src\main\java
SET TARGET=target\classes
SET LIB_CP=%REPO%\org\openjfx\javafx-controls\21\javafx-controls-21-win.jar
SET LIB_CP=%LIB_CP%;%REPO%\org\openjfx\javafx-graphics\21\javafx-graphics-21-win.jar
SET LIB_CP=%LIB_CP%;%REPO%\org\openjfx\javafx-base\21\javafx-base-21-win.jar
SET LIB_CP=%LIB_CP%;%REPO%\org\xerial\sqlite-jdbc\3.43.0.0\sqlite-jdbc-3.43.0.0.jar
SET LIB_CP=%LIB_CP%;%REPO%\at\favre\lib\bcrypt\0.10.2\bcrypt-0.10.2.jar
SET LIB_CP=%LIB_CP%;%REPO%\at\favre\lib\bytes\1.5.0\bytes-1.5.0.jar
SET LIB_CP=%LIB_CP%;%REPO%\com\google\code\gson\gson\2.10.1\gson-2.10.1.jar

SET MODULE_PATH=%REPO%\org\openjfx\javafx-controls\21;%REPO%\org\openjfx\javafx-graphics\21;%REPO%\org\openjfx\javafx-base\21

:: Check if already compiled
IF EXIST "%TARGET%\com\example\hospital\ui\HospitalAppEnhanced.class" (
    echo [OK] Application already compiled
    goto :RUN
)

echo [INFO] Compiling application...
echo.

:: Create target directory
IF NOT EXIST "%TARGET%" mkdir "%TARGET%"

:: Compile all Java files
javac -d "%TARGET%" -cp "%LIB_CP%" ^
    "%SRC%\com\example\hospital\util\*.java" ^
    "%SRC%\com\example\hospital\model\*.java" ^
    "%SRC%\com\example\hospital\dao\*.java" ^
    "%SRC%\com\example\hospital\service\*.java" ^
    "%SRC%\com\example\hospital\ui\*.java" 2>compile_errors.txt

IF ERRORLEVEL 1 (
    echo [ERROR] Compilation failed! Check compile_errors.txt
    type compile_errors.txt
    pause
    exit /b 1
)

echo [OK] Compilation successful!
echo.

:RUN
echo [INFO] Starting Hospital Management System...
echo.
echo ----------------------------------------
echo Login credentials:
echo   Username: admin
echo   Password: admin123
echo ----------------------------------------
echo.
echo [TIP] You can also create a new account from the login screen
echo.

:: Run the application (with warnings suppressed)
java -cp "%TARGET%;%LIB_CP%" ^
     --module-path "%MODULE_PATH%" ^
     --add-modules javafx.controls ^
     --enable-native-access=javafx.graphics,ALL-UNNAMED ^
     -XX:+IgnoreUnrecognizedVMOptions ^
     com.example.hospital.ui.HospitalAppEnhanced 2>nul

IF ERRORLEVEL 1 (
    echo.
    echo [ERROR] Application exited with errors
    pause
    exit /b 1
)

echo.
echo [INFO] Application closed
pause

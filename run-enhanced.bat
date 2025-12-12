@echo off
echo ========================================
echo Hospital Management System - Enhanced
echo ========================================
echo.
echo Starting application...
echo.

java -cp "target/classes;C:/Users/rajes/.m2/repository/org/openjfx/javafx-controls/21/javafx-controls-21-win.jar;C:/Users/rajes/.m2/repository/org/openjfx/javafx-graphics/21/javafx-graphics-21-win.jar;C:/Users/rajes/.m2/repository/org/openjfx/javafx-base/21/javafx-base-21-win.jar;C:/Users/rajes/.m2/repository/org/xerial/sqlite-jdbc/3.43.0.0/sqlite-jdbc-3.43.0.0.jar;C:/Users/rajes/.m2/repository/at/favre/lib/bcrypt/0.10.2/bcrypt-0.10.2.jar;C:/Users/rajes/.m2/repository/at/favre/lib/bytes/1.5.0/bytes-1.5.0.jar;C:/Users/rajes/.m2/repository/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar" --module-path "C:/Users/rajes/.m2/repository/org/openjfx/javafx-controls/21;C:/Users/rajes/.m2/repository/org/openjfx/javafx-graphics/21;C:/Users/rajes/.m2/repository/org/openjfx/javafx-base/21" --add-modules javafx.controls --enable-native-access=javafx.graphics,ALL-UNNAMED -XX:+IgnoreUnrecognizedVMOptions com.example.hospital.ui.HospitalAppEnhanced 2>nul

pause

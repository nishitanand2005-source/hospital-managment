# Hospital Management System Launcher
# PowerShell version for Windows

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Hospital Management System" -ForegroundColor Cyan
Write-Host "  Enhanced Version with GUI" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Set paths
$repo = "$env:USERPROFILE\.m2\repository"
$src = "src\main\java"
$target = "target\classes"

$libCp = @(
    "$repo\org\openjfx\javafx-controls\21\javafx-controls-21-win.jar",
    "$repo\org\openjfx\javafx-graphics\21\javafx-graphics-21-win.jar",
    "$repo\org\openjfx\javafx-base\21\javafx-base-21-win.jar",
    "$repo\org\xerial\sqlite-jdbc\3.43.0.0\sqlite-jdbc-3.43.0.0.jar",
    "$repo\at\favre\lib\bcrypt\0.10.2\bcrypt-0.10.2.jar",
    "$repo\at\favre\lib\bytes\1.5.0\bytes-1.5.0.jar",
    "$repo\com\google\code\gson\gson\2.10.1\gson-2.10.1.jar"
) -join ";"

$modulePath = "$repo\org\openjfx\javafx-controls\21;$repo\org\openjfx\javafx-graphics\21;$repo\org\openjfx\javafx-base\21"

# Check if already compiled
if (Test-Path "$target\com\example\hospital\ui\HospitalAppEnhanced.class") {
    Write-Host "[OK] Application already compiled" -ForegroundColor Green
} else {
    Write-Host "[INFO] Compiling application..." -ForegroundColor Yellow
    Write-Host ""
    
    # Create target directory
    if (-not (Test-Path $target)) {
        New-Item -ItemType Directory -Path $target -Force | Out-Null
    }
    
    # Compile all Java files
    $sources = @(
        "$src\com\example\hospital\util\*.java",
        "$src\com\example\hospital\model\*.java",
        "$src\com\example\hospital\dao\*.java",
        "$src\com\example\hospital\service\*.java",
        "$src\com\example\hospital\ui\*.java"
    )
    
    javac -d $target -cp $libCp $sources 2> compile_errors.txt
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host "[ERROR] Compilation failed! Check compile_errors.txt" -ForegroundColor Red
        Get-Content compile_errors.txt
        Read-Host "Press Enter to exit"
        exit 1
    }
    
    Write-Host "[OK] Compilation successful!" -ForegroundColor Green
    Write-Host ""
}

Write-Host "[INFO] Starting Hospital Management System..." -ForegroundColor Yellow
Write-Host ""
Write-Host "----------------------------------------" -ForegroundColor Cyan
Write-Host "Login credentials:" -ForegroundColor White
Write-Host "  Username: admin" -ForegroundColor White
Write-Host "  Password: admin123" -ForegroundColor White
Write-Host "----------------------------------------" -ForegroundColor Cyan
Write-Host ""
Write-Host "[TIP] You can also create a new account from the login screen" -ForegroundColor Gray
Write-Host ""

# Run the application
java -cp "$target;$libCp" `
     --module-path $modulePath `
     --add-modules javafx.controls `
     com.example.hospital.ui.HospitalAppEnhanced

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "[ERROR] Application exited with errors" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host ""
Write-Host "[INFO] Application closed" -ForegroundColor Green
Read-Host "Press Enter to exit"

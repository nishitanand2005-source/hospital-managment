# ============================================
#   NPR Hospital Management System
#   PowerShell Launch Script
# ============================================

$Host.UI.RawUI.WindowTitle = "NPR Hospital Management System"

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  NPR Hospital Management System" -ForegroundColor Green
Write-Host "  Version 2.5 - Professional Edition" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "[NPR] Starting application..." -ForegroundColor Green
Write-Host ""

# Check if compiled
if (-Not (Test-Path "target\classes\com\example\hospital\ui\HospitalAppEnhanced.class")) {
    Write-Host "[NPR] Compiling application..." -ForegroundColor Yellow
    & .\build-and-run.bat
} else {
    Write-Host "[NPR] Launching Hospital Management System..." -ForegroundColor Green
    Write-Host ""
    Write-Host "----------------------------------------" -ForegroundColor Cyan
    Write-Host "Login credentials:" -ForegroundColor White
    Write-Host "  Username: admin" -ForegroundColor Yellow
    Write-Host "  Password: admin123" -ForegroundColor Yellow
    Write-Host "----------------------------------------" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "[TIP] NPR - NISHIT, PAYAL, RIYA" -ForegroundColor Magenta
    Write-Host ""
    
    # Run with classpath (compatible with all systems)
    java -cp "portable/lib/*;target/classes" `
         com.example.hospital.ui.HospitalAppEnhanced 2>$null
    
    Write-Host ""
    Write-Host "[NPR] Application closed" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Press any key to exit..." -ForegroundColor Gray
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")

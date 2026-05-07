@echo off
chcp 65001 >nul
title Online Mall - Start Script

echo ========================================
echo      Online Mall Server Start
echo ========================================

:: 1. Start Backend
echo.
echo [1/2] Starting Backend...
set JAR_PATH=backend\target\online-mall-1.0.0.jar

if not exist "%JAR_PATH%" (
    echo [ERROR] JAR file not found!
    echo Please run build_prod.bat first.
    pause
    exit /b
)

:: Start Java in a new window
start "Backend-Spring" java -jar "%JAR_PATH%" --spring.profiles.active=prod --spring.datasource.username=root --spring.datasource.password=3798690

:: 2. Start Nginx
echo.
echo [2/2] Starting Nginx...
echo Attempting to find Nginx...

:: Try standard path C:\nginx
if exist "C:\nginx\nginx.exe" (
    cd /d "C:\nginx"
    start nginx.exe
    echo [OK] Nginx started from C:\nginx
    goto :files_check
)

:: Try PATH
where nginx >nul 2>nul
if %errorlevel% equ 0 (
    start nginx
    echo [OK] Nginx started from PATH
    goto :files_check
)

:: If not found
echo [WARNING] Could not find Nginx automatically.
echo Please manually go to your Nginx folder (e.g., C:\nginx) and run nginx.exe.

:files_check
echo.
echo ========================================
echo Done! 
echo 1. Check the new Java window for logs.
echo 2. Visit http://localhost
echo ========================================
pause

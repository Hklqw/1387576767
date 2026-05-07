@echo off
chcp 65001 >nul
title 在线商城 - 生产环境构建脚本

echo ========================================
echo         在线商城 - 构建脚本
echo ========================================
echo.

:: 1. Backend Build
echo [1/2] 正在构建后端 (Spring Boot)...
cd backend
call mvn clean package -DskipTests
if %errorlevel% neq 0 (
    echo [错误] 后端构建失败！
    pause
    exit /b %errorlevel%
)
cd ..
echo [成功] 后端构建完成 (JAR 已生成在 backend/target)

:: 2. Frontend Build
echo.
echo [2/2] 正在构建前端 (Vue 3)...
cd frontend
call npm install
call npm run build
if %errorlevel% neq 0 (
    echo [错误] 前端构建失败！
    pause
    exit /b %errorlevel%
)
cd ..
echo [成功] 前端构建完成 (静态文件已生成在 frontend/dist)

echo.
echo ========================================
echo       构建全部完成！
echo ========================================
echo 你现在可以将以下内容部署到服务器：
echo  1. backend\target\*.jar
echo  2. frontend\dist 文件夹
echo  3. nginx_win.conf
echo.
pause

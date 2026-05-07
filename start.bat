@echo off
chcp 65001 >nul
title 在线商城 - 一键启动

echo ========================================
echo         在线商城 - 一键启动脚本
echo ========================================
echo.

:: 设置 Java 17 环境
set JAVA_HOME=E:\java17
set PATH=%JAVA_HOME%\bin;%PATH%

echo [1/2] 启动后端服务...
cd /d "e:\vue and spring\online-mall\backend"
start "后端服务 - Spring Boot" cmd /k "mvn spring-boot:run"

echo [2/2] 启动前端服务...
timeout /t 5 /nobreak >nul
cd /d "e:\vue and spring\online-mall\frontend"
start "前端服务 - Vue 3" cmd /k "npm run dev"

echo.
echo ========================================
echo 启动完成！
echo.
echo 前端地址: http://localhost:9091
echo 后端地址: http://localhost:9090
echo API文档:  http://localhost:9090/swagger-ui.html
echo.
echo 登录账号:
echo   管理员: admin / admin123
echo   用户:   user / user123
echo ========================================
echo.
echo 按任意键打开浏览器...
pause >nul

start http://localhost:9091

@echo off
chcp 65001 >nul
title 停止在线商城服务

echo 正在停止服务...

:: 停止占用 8080 端口的进程 (后端)
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8080 ^| findstr LISTENING') do (
    taskkill /PID %%a /F >nul 2>&1
)

:: 停止占用 3000 端口的进程 (前端)
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :3000 ^| findstr LISTENING') do (
    taskkill /PID %%a /F >nul 2>&1
)

echo 服务已停止！
pause

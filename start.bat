@echo off
echo 正在启动文档服务器管理系统前端...
echo.

echo 检查Node.js是否安装...
node --version >nul 2>&1
if errorlevel 1 (
    echo 错误: 未检测到Node.js，请先安装Node.js
    echo 下载地址: https://nodejs.org/
    pause
    exit /b 1
)

echo 检查npm是否可用...
npm --version >nul 2>&1
if errorlevel 1 (
    echo 错误: npm不可用，请检查Node.js安装
    pause
    exit /b 1
)

echo 安装依赖包...
npm install

if errorlevel 1 (
    echo 错误: 依赖安装失败
    pause
    exit /b 1
)

echo 启动开发服务器...
npm run dev

pause

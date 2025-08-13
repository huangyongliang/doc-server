#!/bin/bash

echo "正在启动文档服务器管理系统前端..."
echo

echo "检查Node.js是否安装..."
if ! command -v node &> /dev/null; then
    echo "错误: 未检测到Node.js，请先安装Node.js"
    echo "下载地址: https://nodejs.org/"
    exit 1
fi

echo "检查npm是否可用..."
if ! command -v npm &> /dev/null; then
    echo "错误: npm不可用，请检查Node.js安装"
    exit 1
fi

echo "安装依赖包..."
npm install

if [ $? -ne 0 ]; then
    echo "错误: 依赖安装失败"
    exit 1
fi

echo "启动开发服务器..."
npm run dev

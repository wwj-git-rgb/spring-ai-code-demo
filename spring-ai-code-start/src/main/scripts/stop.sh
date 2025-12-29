#!/bin/bash

# Spring AI Code 停止脚本
# 作者: AI Assistant
# 日期: 2025-01-27

# 设置脚本错误时退出
set -e

# 默认配置
PID_FILE="spring-ai-code.pid"

# 检查PID文件是否存在
if [ ! -f "$PID_FILE" ]; then
    echo "PID文件不存在: $PID_FILE"
    echo "应用可能没有运行"
    exit 1
fi

# 读取PID
PID=$(cat "$PID_FILE")

# 检查进程是否存在
if ! ps -p "$PID" > /dev/null 2>&1; then
    echo "进程不存在 (PID: $PID)"
    echo "清理PID文件"
    rm -f "$PID_FILE"
    exit 1
fi

echo "正在停止Spring AI Code应用 (PID: $PID)..."

# 发送TERM信号
kill -TERM "$PID"

# 等待进程结束
for i in {1..30}; do
    if ! ps -p "$PID" > /dev/null 2>&1; then
        echo "应用已成功停止"
        rm -f "$PID_FILE"
        exit 0
    fi
    echo "等待应用停止... ($i/30)"
    sleep 1
done

# 如果TERM信号无效，使用KILL信号
echo "TERM信号无效，使用KILL信号强制停止"
kill -KILL "$PID"

# 等待进程结束
sleep 2

if ! ps -p "$PID" > /dev/null 2>&1; then
    echo "应用已强制停止"
    rm -f "$PID_FILE"
    exit 0
else
    echo "无法停止应用 (PID: $PID)"
    exit 1
fi

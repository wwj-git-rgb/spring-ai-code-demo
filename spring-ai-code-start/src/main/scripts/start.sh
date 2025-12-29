#!/bin/bash

# Spring AI Code 启动脚本
# 作者: AI Assistant
# 日期: 2025-01-27

# 设置脚本错误时退出
set -e

# 获取脚本所在目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$(dirname "$SCRIPT_DIR")")"

# 默认配置
JAR_FILE="spring-ai-code-start-*.jar"
CONFIG_DIR="config"
LOG_DIR="logs"
PID_FILE="spring-ai-code.pid"
JAVA_OPTS="-Xms512M -Xmx2G -Dspring.profiles.active=prod"

# 创建必要的目录
mkdir -p "$LOG_DIR"

# 查找jar文件
JAR_PATH=$(find "$PROJECT_DIR" -name "$JAR_FILE" -type f | head -1)

if [ -z "$JAR_PATH" ]; then
    echo "错误: 找不到jar文件 $JAR_FILE"
    echo "请确保已经执行了 mvn clean package"
    exit 1
fi

echo "找到jar文件: $JAR_PATH"

# 检查是否已经运行
if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE")
    if ps -p "$PID" > /dev/null 2>&1; then
        echo "应用已经在运行 (PID: $PID)"
        exit 1
    else
        echo "清理过期的PID文件"
        rm -f "$PID_FILE"
    fi
fi

# 启动应用
echo "启动Spring AI Code应用..."
echo "JAR文件: $JAR_PATH"
echo "配置目录: $CONFIG_DIR"
echo "日志目录: $LOG_DIR"
echo "Java选项: $JAVA_OPTS"

nohup java $JAVA_OPTS \
    -Dspring.config.location=classpath:/,file:./$CONFIG_DIR/ \
    -Dlogging.file.name=$LOG_DIR/spring-ai-code.log \
    -jar "$JAR_PATH" \
    > "$LOG_DIR/startup.log" 2>&1 &

# 保存PID
echo $! > "$PID_FILE"

echo "应用启动成功，PID: $(cat $PID_FILE)"
echo "日志文件: $LOG_DIR/spring-ai-code.log"
echo "启动日志: $LOG_DIR/startup.log"

# 等待应用启动
sleep 3

# 检查应用是否成功启动
if ps -p "$(cat $PID_FILE)" > /dev/null 2>&1; then
    echo "应用启动成功！"
    echo "可以通过以下命令查看日志:"
    echo "  tail -f $LOG_DIR/spring-ai-code.log"
    echo "  tail -f $LOG_DIR/startup.log"
else
    echo "应用启动失败，请检查日志文件"
    exit 1
fi

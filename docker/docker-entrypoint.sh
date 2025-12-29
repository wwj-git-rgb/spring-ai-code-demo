#!/bin/sh

# Spring AI Code Docker 启动脚本
# 基于ailpha项目启动脚本优化，保持ailpha模式

# 设置基础路径（保持ailpha路径结构）
basepath="/usr/hdp/20231103/springai"

# 查找jar文件（保持ailpha模式）
jar_file=""
for i in "$basepath"/dbapp/*.jar; do
    [ -e "$i" ] || continue
    jar_file="$i"
done

echo "$jar_file"
echo "$basepath"

# 设置Java环境变量（保持ailpha配置）
setting_java_env() {
  JAVA_OPTS="-Xms1G -Xmx3G -Djava.awt.headless=true "
}

setting_java_env
cd "$basepath" && nohup java $JAVA_OPTS -jar "$jar_file" &

# 获取进程ID（适配spring-ai-code）
pid=$!

echo "$pid" > /var/run/springai.pid

tail -f /dev/null

tail -f $basepath/logs/console.log

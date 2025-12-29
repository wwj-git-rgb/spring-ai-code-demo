#!/bin/bash

# Spring AI Code 优化构建脚本
# 作者: AI Assistant
# 日期: 2025-01-27

# 设置脚本错误时退出
set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 获取参数
backCommitId=${PIPELINE_GIT_COMMIT_ID:-"unknown"}
tagName=${tag_version:-"v1.0.0"}

log_info "开始构建Spring AI Code项目"
log_info "Commit ID: $backCommitId"
log_info "Tag Version: $tagName"

# 检查必要文件
log_info "检查项目文件..."
if [ ! -f "pom.xml" ]; then
    log_error "找不到根目录的pom.xml文件"
    exit 1
fi

if [ ! -f "spring-ai-code-start/pom.xml" ]; then
    log_error "找不到spring-ai-code-start/pom.xml文件"
    exit 1
fi

log_info "项目文件检查通过"

# 检查模块依赖关系
log_info "检查模块依赖关系..."
if [ ! -d "spring-ai-code-common" ]; then
    log_error "找不到spring-ai-code-common模块"
    exit 1
fi

if [ ! -d "spring-ai-code-model" ]; then
    log_error "找不到spring-ai-code-model模块"
    exit 1
fi

if [ ! -d "spring-ai-code-mcp-ailpha" ]; then
    log_error "找不到spring-ai-code-mcp-ailpha模块"
    exit 1
fi

log_info "模块依赖关系检查通过"

# 清理之前的构建
log_info "清理之前的构建..."
mvn clean -q

# 执行Maven构建
log_info "执行Maven构建..."
mvn clean package \
    -Dmaven.test.skip=true \
    -Drat.skip=true \
    -DbackCommitId="$backCommitId" \
    -Dtag="$tagName" \
    -T 8 \
    -f pom.xml

# 检查构建结果
if [ $? -ne 0 ]; then
    log_error "Maven构建失败"
    exit 1
fi

log_info "Maven构建成功"

# 检查生成的jar文件
log_info "检查生成的jar文件..."
JAR_FILE=$(find spring-ai-code-start/target -name "spring-ai-code-start-*.jar" -type f | head -1)

if [ -z "$JAR_FILE" ]; then
    log_error "找不到生成的jar文件"
    log_error "请检查Spring Boot Maven插件配置"
    exit 1
fi

log_info "找到jar文件: $JAR_FILE"

# 检查生成的tar.gz文件
log_info "检查生成的tar.gz文件..."
TAR_FILE=$(find spring-ai-code-start/target -name "spring-ai-code-*.tar.gz" -type f | head -1)

if [ -z "$TAR_FILE" ]; then
    log_warn "找不到生成的tar.gz文件"
    log_warn "请检查Maven Assembly插件配置"
    
    # 尝试手动创建tar.gz文件
    log_info "尝试手动创建tar.gz文件..."
    cd spring-ai-code-start/target
    tar -czf "spring-ai-code-${tagName}.tar.gz" spring-ai-code-start-*.jar
    cd ../..
    
    TAR_FILE="spring-ai-code-start/target/spring-ai-code-${tagName}.tar.gz"
fi

if [ -f "$TAR_FILE" ]; then
    log_info "找到tar.gz文件: $TAR_FILE"
else
    log_error "无法创建tar.gz文件"
    exit 1
fi

# 移动文件到根目录
log_info "移动文件到根目录..."
cp "$TAR_FILE" "${tagName}.tar.gz"

if [ -f "${tagName}.tar.gz" ]; then
    log_info "文件移动成功: ${tagName}.tar.gz"
    
    # 显示文件信息
    log_info "文件信息:"
    ls -lh "${tagName}.tar.gz"
    
    # 验证文件内容
    log_info "验证tar.gz文件内容..."
    tar -tzf "${tagName}.tar.gz" | head -10
    
    log_info "构建完成！"
    log_info "生成的文件: ${tagName}.tar.gz"
else
    log_error "文件移动失败"
    exit 1
fi

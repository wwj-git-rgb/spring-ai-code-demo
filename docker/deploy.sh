#!/bin/bash

# Spring AI Code Docker 一键部署脚本
# 基于ailpha项目部署模式优化，保持ailpha部署习惯

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查Docker环境
check_docker() {
    log_info "检查Docker环境..."
    
    # 检查Docker命令是否存在
    if ! command -v docker &> /dev/null; then
        log_error "Docker未安装，请先安装Docker"
        log_info "安装指南："
        log_info "  macOS: 下载并安装Docker Desktop for Mac"
        log_info "  Linux: sudo apt-get install docker.io"
        log_info "  Windows: 下载并安装Docker Desktop for Windows"
        exit 1
    fi
    
    # 检查Docker Compose命令是否存在
    if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
        log_error "Docker Compose未安装，请先安装Docker Compose"
        log_info "安装指南："
        log_info "  Linux: sudo apt-get install docker-compose"
        log_info "  或使用: docker compose (Docker 20.10+)"
        exit 1
    fi
    
    # 检查Docker服务状态
    if ! docker info &> /dev/null; then
        log_error "Docker服务未启动，请先启动Docker服务"
        log_info "启动指南："
        log_info "  macOS: 启动Docker Desktop应用"
        log_info "  Linux: sudo systemctl start docker"
        exit 1
    fi
    
    # 检查Docker版本
    local docker_version=$(docker --version | cut -d' ' -f3 | cut -d',' -f1)
    log_info "Docker版本: $docker_version"
    
    # 检查Docker Compose版本
    if command -v docker-compose &> /dev/null; then
        local compose_version=$(docker-compose --version | cut -d' ' -f3 | cut -d',' -f1)
        log_info "Docker Compose版本: $compose_version"
    else
        local compose_version=$(docker compose version --short)
        log_info "Docker Compose版本: $compose_version"
    fi
    
    log_success "Docker环境检查通过"
}

# 检查环境配置文件
check_env_config() {
    log_info "检查环境配置文件..."
    
    if [ ! -f "midware.env" ]; then
        log_warning "midware.env文件不存在，从env.example复制..."
        if [ -f "env.example" ]; then
            cp env.example midware.env
            log_success "已创建midware.env配置文件"
        else
            log_error "env.example文件不存在，无法创建配置文件"
            exit 1
        fi
    fi
    
    log_success "环境配置文件检查通过"
}

# 检查Docker网络
check_network() {
    log_info "检查Docker网络配置..."
    
    # 检查cilium网络是否存在
    if docker network ls 2>/dev/null | grep cilium-net &> /dev/null; then
        log_info "发现cilium-net网络，检查网络状态..."
        docker network inspect cilium-net &> /dev/null && {
            log_success "cilium-net网络状态正常"
        } || {
            log_warning "cilium-net网络存在但状态异常"
        }
    else
        log_warning "cilium-net网络不存在！这可能导致端口映射失效"
        log_info "建议使用以下方案之一："
        log_info "1. 创建cilium网络: docker network create --driver bridge cilium-net"
        log_info "2. 使用host网络模式（推荐）"
        log_info "3. 使用bridge网络"
    fi
    
    # 检查spring-ai-code-net网络
    if docker network ls 2>/dev/null | grep spring-ai-code-net &> /dev/null; then
        log_info "spring-ai-code-net网络已存在"
    else
        log_info "spring-ai-code-net网络不存在，将在启动时创建"
    fi
    
    # 检查当前网络配置
    log_info "当前网络配置检查："
    if grep -q "network_mode: host" docker-compose.yml; then
        log_warning "检测到host网络模式配置"
        log_info "host网络模式下端口映射会被忽略，应用将直接使用宿主机网络"
        log_info "访问方式：http://localhost:8081（应用端口）"
    elif grep -q "networks:" docker-compose.yml && ! grep -q "# networks:" docker-compose.yml; then
        log_info "检测到bridge网络模式配置"
        log_info "端口映射：28081:8081"
        log_info "访问方式：http://localhost:28081"
    else
        log_warning "网络配置可能有问题，请检查docker-compose.yml"
    fi
}

# 修复cilium网络问题
fix_cilium_network() {
    log_info "尝试修复cilium网络问题..."
    
    # 检查cilium网络是否存在
    if ! docker network ls 2>/dev/null | grep cilium-net &> /dev/null; then
        log_warning "cilium-net网络不存在，尝试创建..."
        
        # 尝试使用bridge驱动创建cilium-net网络
        if docker network create --driver bridge cilium-net 2>/dev/null; then
            log_success "成功创建cilium-net网络（使用bridge驱动）"
        else
            log_error "无法创建cilium-net网络"
            log_info "建议修改docker-compose.yml使用host网络模式或bridge网络"
            return 1
        fi
    else
        log_info "cilium-net网络已存在"
    fi
    
    return 0
}

# 检查端口占用
check_port() {
    log_info "检查端口占用情况..."
    
    local port=28081
    
    # 检查端口是否被占用
    if command -v netstat &> /dev/null; then
        if netstat -tlnp 2>/dev/null | grep ":$port " &> /dev/null; then
            log_warning "端口 $port 已被占用"
            netstat -tlnp 2>/dev/null | grep ":$port "
            log_info "请检查是否有其他服务在使用此端口，或修改docker-compose.yml中的端口映射"
        else
            log_success "端口 $port 可用"
        fi
    elif command -v lsof &> /dev/null; then
        if lsof -i :$port &> /dev/null; then
            log_warning "端口 $port 已被占用"
            lsof -i :$port
            log_info "请检查是否有其他服务在使用此端口，或修改docker-compose.yml中的端口映射"
        else
            log_success "端口 $port 可用"
        fi
    else
        log_warning "无法检查端口占用情况（netstat和lsof命令不可用）"
    fi
}

# 检查必要的目录
check_directories() {
    log_info "检查必要的目录..."
    
    # 检查ailpha标准目录
    local required_dirs=(
        "/data/share_data/config"
        "/data/share_data/license"
        "/data/share_data/system"
        "/data/1-spring-ai-code-server-1/logs"
    )
    
    for dir in "${required_dirs[@]}"; do
        if [ ! -d "$dir" ]; then
            log_warning "目录 $dir 不存在，尝试创建..."
            sudo mkdir -p "$dir" 2>/dev/null || {
                log_warning "无法创建目录 $dir，请手动创建或检查权限"
            }
        fi
    done
    
    log_success "目录检查完成"
}

# 构建Docker镜像
build_image() {
    log_info "构建Docker镜像..."
    
    # 检查是否有jar文件
    if [ ! -f "../spring-ai-code-start/target/spring-ai-code-start-*.jar" ]; then
        log_warning "未找到jar文件，尝试构建项目..."
        cd ..
        mvn clean package -DskipTests -Drat.skip=true
        cd docker
    fi
    
    # 构建镜像
    docker build -f Dockerfile -t ailpha-registry:5000/spring-ai-code:V1.2.1 ..
    
    log_success "Docker镜像构建完成"
}

# 启动服务
start_service() {
    log_info "启动Spring AI Code服务..."
    
    # 停止现有服务
    docker-compose down 2>/dev/null || true
    
    # 启动服务
    docker-compose up -d
    
    log_success "服务启动完成"
}

# 网络连通性测试
test_network() {
    log_info "测试网络连通性..."
    
    local port=28081
    
    # 测试本地端口连通性
    if command -v telnet &> /dev/null; then
        log_info "使用telnet测试端口连通性..."
        timeout 5 telnet localhost $port &> /dev/null && {
            log_success "端口 $port 连通性测试通过"
        } || {
            log_warning "端口 $port 连通性测试失败"
        }
    elif command -v nc &> /dev/null; then
        log_info "使用nc测试端口连通性..."
        timeout 5 nc -z localhost $port &> /dev/null && {
            log_success "端口 $port 连通性测试通过"
        } || {
            log_warning "端口 $port 连通性测试失败"
        }
    else
        log_warning "无法进行网络连通性测试（telnet和nc命令不可用）"
    fi
    
    # 测试HTTP连接
    if command -v curl &> /dev/null; then
        log_info "测试HTTP连接..."
        timeout 10 curl -s -o /dev/null -w "%{http_code}" http://localhost:$port/actuator/health &> /dev/null && {
            log_success "HTTP连接测试通过"
        } || {
            log_warning "HTTP连接测试失败"
        }
    else
        log_warning "无法进行HTTP连接测试（curl命令不可用）"
    fi
}

# 健康检查
health_check() {
    log_info "执行健康检查..."
    
    local max_attempts=30
    local attempt=1
    
    while [ $attempt -le $max_attempts ]; do
        log_info "健康检查尝试 $attempt/$max_attempts..."
        
        # 先测试网络连通性
        if command -v curl &> /dev/null; then
            if curl -f http://localhost:28081/actuator/health &> /dev/null; then
                log_success "服务健康检查通过"
                return 0
            fi
        else
            log_warning "curl命令不可用，跳过HTTP健康检查"
            break
        fi
        
        sleep 5
        ((attempt++))
    done
    
    log_error "健康检查失败，服务可能未正常启动"
    log_info "请检查以下内容："
    log_info "1. 容器是否成功启动：docker-compose ps"
    log_info "2. 容器日志：docker-compose logs spring-ai-code-server"
    log_info "3. 端口映射：docker-compose port spring-ai-code-server 8081"
    return 1
}

# 显示服务状态
show_status() {
    log_info "显示服务状态..."
    
    echo ""
    echo "=== Docker容器状态 ==="
    docker-compose ps
    
    echo ""
    echo "=== 服务访问信息 ==="
    echo "健康检查: http://localhost:28081/actuator/health"
    echo "应用信息: http://localhost:28081/actuator/info"
    echo "MCP SSE端点: http://localhost:28081/open/api/mcp/sse"
    
    echo ""
    echo "=== 日志查看命令 ==="
    echo "实时日志: docker-compose logs -f spring-ai-code-server"
    echo "最近日志: docker-compose logs --tail=100 spring-ai-code-server"
}

# 主函数
main() {
    echo "=========================================="
    echo "Spring AI Code Docker 一键部署脚本"
    echo "基于ailpha项目部署模式优化"
    echo "=========================================="
    echo ""
    
    # 检查当前目录
    if [ ! -f "docker-compose.yml" ]; then
        log_error "请在docker目录中运行此脚本"
        exit 1
    fi
    
    # 执行部署步骤
    check_docker
    check_env_config
    check_network
    check_port
    check_directories
    build_image
    start_service
    
    # 健康检查
    if health_check; then
        test_network
        show_status
        log_success "Spring AI Code服务部署成功！"
    else
        log_error "服务部署失败，请检查日志"
        echo ""
        echo "=== 故障排除指南 ==="
        echo "1. 检查Docker环境："
        echo "   docker --version"
        echo "   docker info"
        echo ""
        echo "2. 检查容器状态："
        echo "   docker-compose ps"
        echo "   docker-compose logs spring-ai-code-server"
        echo ""
        echo "3. 检查端口占用："
        echo "   netstat -tlnp | grep 28081"
        echo "   lsof -i :28081"
        echo ""
        echo "4. 检查网络连通性："
        echo "   telnet localhost 28081"
        echo "   curl http://localhost:28081/actuator/health"
        echo ""
        echo "5. 重新部署："
        echo "   docker-compose down"
        echo "   docker-compose up --build -d"
        echo ""
        echo "6. 查看详细分析文档："
        echo "   cat 28081端口访问问题分析.md"
        exit 1
    fi
}

# 脚本入口
if [[ "${BASH_SOURCE[0]}" == "${0}" ]]; then
    main "$@"
fi

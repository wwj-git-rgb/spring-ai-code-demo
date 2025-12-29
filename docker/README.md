# Spring AI Code Docker 部署指南

基于ailpha项目Docker配置优化，为spring-ai-code项目提供完整的Docker化解决方案，保持与ailpha项目的路径结构和启动方式兼容。

## 📋 目录

- [快速开始](#快速开始)
- [项目结构](#项目结构)
- [环境配置](#环境配置)
- [构建和部署](#构建和部署)
- [监控和日志](#监控和日志)
- [故障排除](#故障排除)
- [最佳实践](#最佳实践)

## 🚀 快速开始

### 前置要求

- Docker 20.10+
- Docker Compose 2.0+
- 至少2GB可用内存

### 一键启动

```bash
# 进入docker目录
cd docker

# 使用一键部署脚本（推荐）
./deploy.sh

# 或者手动启动
# 复制环境配置文件（保持ailpha模式）
cp env.example midware.env

# 启动服务
docker-compose up -d

# 查看日志
docker-compose logs -f spring-ai-code-server
```

### 验证部署

```bash
# 检查服务状态（现在支持actuator健康检查）
curl http://localhost:8081/actuator/health

# 检查应用信息
curl http://localhost:8081/actuator/info

# 检查MCP端点
curl http://localhost:8081/open/api/mcp/sse
```

## 📁 项目结构

```
docker/
├── Dockerfile              # 基于ailpha结构的单阶段构建
├── docker-compose.yml      # 保持ailpha的配置模式
├── docker-entrypoint.sh    # 基于ailpha启动脚本优化
├── midware.env            # 保持ailpha的环境变量模式
├── env.example            # 环境变量配置示例
├── deploy.sh              # 一键部署脚本
├── .dockerignore           # 适配新的构建需求
└── README.md              # 本文档
```

## ⚙️ 环境配置

### 基础环境变量

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| `ENVIRONMENT` | development | 运行环境 |
| `SPRING_PROFILES_ACTIVE` | docker | Spring配置文件 |
| `SERVER_PORT` | 8081 | 服务端口 |
| `JAVA_OPTS` | -Xms512M -Xmx2G | JVM参数 |

### MCP服务器配置

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| `MCP_SERVER_NAME` | mcp-code-server | MCP服务器名称 |
| `MCP_SERVER_VERSION` | 1.0.0 | MCP服务器版本 |
| `MCP_STDIO_ENABLED` | false | 是否启用STDIO |
| `MCP_SSE_ENDPOINT` | /open/api/mcp/sse | SSE端点 |

### 自定义配置

1. 复制环境配置文件：
   ```bash
   cp env.example .env
   ```

2. 编辑配置文件：
   ```bash
   vim .env
   ```

3. 重启服务：
   ```bash
   docker-compose restart
   ```

## 🔨 构建和部署

### 本地构建

```bash
# 先在宿主机打包（生成 spring-ai-code-start/target 下的可执行 jar）
mvn clean package -pl spring-ai-code-start -am -DskipTests -Drat.skip=true

# 构建镜像
docker build -f docker/Dockerfile -t spring-ai-code:latest .

# 运行容器
docker run -d \
  --name spring-ai-code-server \
  -p 8081:8081 \
  -v $(pwd)/logs:/usr/hdp/20231103/springai/logs \
  spring-ai-code:latest
```

### Docker Compose部署

```bash
# 开发环境
docker-compose up -d

# 生产环境
docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d

# 停止服务
docker-compose down

# 重新构建并启动
docker-compose up --build -d
```

### 生产环境优化

1. **资源限制**：
   ```yaml
   deploy:
     resources:
       limits:
         memory: 4G
         cpus: '2.0'
   ```

2. **健康检查**：
   ```yaml
   healthcheck:
     test: ["CMD", "curl", "-f", "http://localhost:8081/actuator/health"]
     interval: 30s
     timeout: 10s
     retries: 3
   ```

3. **日志管理**：
   ```yaml
   logging:
     driver: "json-file"
     options:
       max-size: "10m"
       max-file: "3"
   ```

## 📊 监控和日志

### 健康检查

```bash
# 检查容器健康状态
docker ps

# 查看健康检查详情
docker inspect spring-ai-code-server | grep -A 10 Health
```

### 日志查看

```bash
# 实时查看日志
docker-compose logs -f spring-ai-code-server

# 查看最近100行日志
docker-compose logs --tail=100 spring-ai-code-server

# 查看特定时间段的日志
docker-compose logs --since="2024-01-01T00:00:00" spring-ai-code-server
```

### 性能监控

```bash
# 查看资源使用情况
docker stats spring-ai-code-server

# 查看容器详细信息
docker inspect spring-ai-code-server
```

## 🔧 故障排除

### 常见问题

1. **容器启动失败**
   ```bash
   # 查看详细错误信息
   docker-compose logs spring-ai-code-server
   
   # 检查端口占用
   netstat -tlnp | grep 8081
   ```

2. **内存不足**
   ```bash
   # 调整JVM参数
   echo "JAVA_OPTS=-Xms256M -Xmx1G" >> .env
   docker-compose restart
   ```

3. **网络连接问题**
   ```bash
   # 检查网络配置
   docker network ls
   docker network inspect spring-ai-network
   ```

### 调试模式

```bash
# 进入容器调试
docker exec -it spring-ai-code-server bash

# 查看Java进程
docker exec spring-ai-code-server ps aux | grep java

# 查看JVM参数
docker exec spring-ai-code-server jps -v
```

## 🎯 最佳实践

### 安全建议

1. **使用非root用户**：容器内已配置spring-ai用户
2. **最小权限原则**：只挂载必要的目录
3. **定期更新镜像**：使用最新版本的基础镜像
4. **敏感信息管理**：使用Docker secrets或环境变量

### 性能优化

1. **多阶段构建**：减少最终镜像大小
2. **缓存优化**：合理使用Docker缓存层
3. **资源限制**：设置合理的内存和CPU限制
4. **日志轮转**：避免日志文件过大

### 运维建议

1. **监控告警**：配置健康检查和监控
2. **备份策略**：定期备份配置和数据
3. **版本管理**：使用标签管理镜像版本
4. **文档维护**：保持文档更新

## 📞 支持

如有问题，请参考：

- [Spring Boot Docker指南](https://spring.io/guides/gs/spring-boot-docker/)
- [Docker官方文档](https://docs.docker.com/)
- [项目README](../README.md)

---

**注意**：本Docker配置基于原有ailpha项目优化，保持了相似的部署模式和运维习惯，同时适配了spring-ai-code项目的特定需求。

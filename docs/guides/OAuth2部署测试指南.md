# OAuth2部署测试指南

## 概述

本指南提供Spring AI Code项目中OAuth2混合认证架构的完整部署和测试流程。

## 1. 环境准备

### 1.1 系统要求

- **Java**: JDK 17+
- **Maven**: 3.6+
- **Docker**: 20.10+ (可选)
- **GitLab**: 13.0+ 实例

### 1.2 依赖检查

```bash
# 检查Java版本
java -version

# 检查Maven版本
mvn -version

# 检查Docker版本 (可选)
docker --version
```

## 2. GitLab应用注册

### 2.1 创建GitLab应用

1. **登录GitLab**
   ```
   URL: https://your-gitlab-instance.com
   ```

2. **进入应用管理**
   ```
   用户头像 → Settings → Applications
   ```

3. **创建新应用**
   ```
   Name: Spring AI MCP Server
   Redirect URI: http://localhost:8080/oauth2/callback/gitlab
   Scopes: read_user, read_api
   ```

4. **记录应用信息**
   ```
   Application ID: your_client_id
   Secret: your_client_secret
   ```

### 2.2 企业GitLab配置

```yaml
# 企业GitLab配置
gitlab:
  oauth2:
    server-url: https://your-enterprise-gitlab.com
    client-id: your_enterprise_client_id
    client-secret: your_enterprise_client_secret
    redirect-uri: https://your-domain.com/oauth2/callback/gitlab
```

## 3. 本地开发环境

### 3.1 环境变量配置

```bash
# GitLab OAuth2配置
export GITLAB_SERVER_URL=https://gitlab.com
export GITLAB_CLIENT_ID=your_client_id
export GITLAB_CLIENT_SECRET=your_client_secret
export GITLAB_REDIRECT_URI=http://localhost:8080/oauth2/callback/gitlab

# MCP服务器配置
export MCP_SERVER_HOST=0.0.0.0
export MCP_SERVER_PORT=8080
export MCP_PROXY_SERVER_URL=http://localhost:8080

# JWT配置
export JWT_SECRET_KEY=your-jwt-secret-key
export JWT_ACCESS_TOKEN_VALIDITY=3600
export JWT_REFRESH_TOKEN_VALIDITY=604800
```

### 3.2 应用配置

```yaml
# application-dev.yml
spring:
  profiles:
    active: dev
  
  security:
    oauth2:
      authorization-server:
        client:
          gitlab-client:
            registration:
              client-id: ${GITLAB_CLIENT_ID}
              client-secret: ${GITLAB_CLIENT_SECRET}
              redirect-uris: ${GITLAB_REDIRECT_URI}

gitlab:
  oauth2:
    server-url: ${GITLAB_SERVER_URL}
    client-id: ${GITLAB_CLIENT_ID}
    client-secret: ${GITLAB_CLIENT_SECRET}
    redirect-uri: ${GITLAB_REDIRECT_URI}

logging:
  level:
    com.wwj.mcp.server: DEBUG
    org.springframework.security.oauth2: DEBUG
```

### 3.3 启动应用

```bash
# 编译项目
mvn clean compile

# 运行测试
mvn test

# 启动应用
mvn spring-boot:run

# 或使用IDE启动
# 运行 SpringAiCodeMcpApplication.java
```

## 4. Docker部署

### 4.1 Dockerfile

```dockerfile
FROM openjdk:17-jdk-slim

WORKDIR /app

# 复制jar文件
COPY target/spring-ai-code-mcp-oauth2-*.jar app.jar

# 暴露端口
EXPOSE 8080

# 设置环境变量
ENV JAVA_OPTS="-Xmx512m -Xms256m"
ENV SPRING_PROFILES_ACTIVE=prod

# 启动应用
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

### 4.2 Docker Compose

```yaml
version: '3.8'

services:
  mcp-oauth2-server:
    build: .
    ports:
      - "8080:8080"
    environment:
      - GITLAB_SERVER_URL=${GITLAB_SERVER_URL}
      - GITLAB_CLIENT_ID=${GITLAB_CLIENT_ID}
      - GITLAB_CLIENT_SECRET=${GITLAB_CLIENT_SECRET}
      - GITLAB_REDIRECT_URI=${GITLAB_REDIRECT_URI}
      - SPRING_PROFILES_ACTIVE=prod
    volumes:
      - ./logs:/app/logs
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
```

### 4.3 构建和部署

```bash
# 构建Docker镜像
docker build -t spring-ai-code-mcp-oauth2:latest .

# 运行Docker容器
docker run -d \
  --name mcp-oauth2-server \
  -p 8080:8080 \
  -e GITLAB_SERVER_URL=https://gitlab.com \
  -e GITLAB_CLIENT_ID=your_client_id \
  -e GITLAB_CLIENT_SECRET=your_client_secret \
  -e GITLAB_REDIRECT_URI=http://localhost:8080/oauth2/callback/gitlab \
  spring-ai-code-mcp-oauth2:latest

# 使用Docker Compose
docker-compose up -d
```

## 5. 测试验证

### 5.1 OAuth2授权流程测试

#### 5.1.1 获取授权URL

```bash
curl -X GET "http://localhost:8080/api/v1.0/oauth2/authorize" \
  -G \
  -d "client_id=gitlab-client" \
  -d "response_type=code" \
  -d "redirect_uri=http://localhost:8080/oauth2/callback/gitlab" \
  -d "scope=read_user" \
  -d "state=test-state"
```

**预期响应**:
```json
{
  "authorization_url": "/oauth2/authorize?client_id=gitlab-client&response_type=code&redirect_uri=http://localhost:8080/oauth2/callback/gitlab&scope=read_user&state=test-state"
}
```

#### 5.1.2 获取客户端凭据令牌

```bash
curl -X POST "http://localhost:8080/oauth2/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -H "Authorization: Basic bWNwLWNsaWVudDptY3Atc2VjcmV0" \
  -d "grant_type=client_credentials" \
  -d "scope=mcp:read"
```

**预期响应**:
```json
{
  "access_token": "mcp_1234567890",
  "token_type": "Bearer",
  "expires_in": 3600,
  "scope": "mcp:read"
}
```

### 5.2 GitLab集成测试

#### 5.2.1 获取GitLab用户信息

```bash
curl -X GET "http://localhost:8080/api/v1.0/gitlab/user" \
  -H "Authorization: Bearer your_access_token"
```

**预期响应**:
```json
{
  "id": 1,
  "username": "testuser",
  "name": "Test User",
  "email": "test@example.com",
  "avatar_url": "https://gitlab.com/uploads/-/system/user/avatar/1/avatar.png",
  "profile_url": "https://gitlab.com/testuser"
}
```

#### 5.2.2 获取GitLab项目列表

```bash
curl -X GET "http://localhost:8080/api/v1.0/gitlab/projects" \
  -H "Authorization: Bearer your_access_token"
```

**预期响应**:
```json
[
  {
    "id": 1,
    "name": "test-project",
    "description": "Test project description",
    "web_url": "https://gitlab.com/testuser/test-project",
    "visibility": "private",
    "created_at": "2024-01-01T00:00:00.000Z"
  }
]
```

### 5.3 MCP工具测试

#### 5.3.1 使用MCP Inspector

1. **安装MCP Inspector**
   ```bash
   npm install -g @modelcontextprotocol/inspector
   ```

2. **启动MCP Inspector**
   ```bash
   npx @modelcontextprotocol/inspector@0.6.0
   ```

3. **配置连接**
   ```
   Server URL: http://localhost:8080/api/v1.0/mcp/sse
   Authorization: Bearer your_access_token
   ```

4. **测试工具调用**
   ```json
   {
     "method": "tools/call",
     "params": {
       "name": "getUserProfile",
       "arguments": {}
     }
   }
   ```

### 5.4 健康检查测试

```bash
# 检查应用健康状态
curl -X GET "http://localhost:8080/actuator/health"

# 检查OAuth2服务状态
curl -X GET "http://localhost:8080/actuator/health/oauth2"

# 检查指标
curl -X GET "http://localhost:8080/actuator/metrics"
```

## 6. 性能测试

### 6.1 负载测试

```bash
# 使用Apache Bench进行负载测试
ab -n 1000 -c 10 "http://localhost:8080/api/v1.0/gitlab/user"

# 使用wrk进行性能测试
wrk -t12 -c400 -d30s "http://localhost:8080/api/v1.0/gitlab/user"
```

### 6.2 压力测试

```bash
# 使用JMeter进行压力测试
jmeter -n -t oauth2-test.jmx -l results.jtl

# 使用Artillery进行压力测试
artillery run oauth2-load-test.yml
```

## 7. 监控和日志

### 7.1 应用监控

```bash
# 查看应用日志
docker logs mcp-oauth2-server

# 查看实时日志
docker logs -f mcp-oauth2-server

# 查看健康检查状态
curl -X GET "http://localhost:8080/actuator/health"
```

### 7.2 指标监控

```bash
# 查看OAuth2指标
curl -X GET "http://localhost:8080/actuator/metrics/oauth2.authorization.requests"

# 查看JVM指标
curl -X GET "http://localhost:8080/actuator/metrics/jvm.memory.used"

# 查看HTTP指标
curl -X GET "http://localhost:8080/actuator/metrics/http.server.requests"
```

## 8. 故障排除

### 8.1 常见问题

#### 8.1.1 应用启动失败

**问题**: 应用无法启动
**解决方案**:
```bash
# 检查端口占用
netstat -tulpn | grep 8080

# 检查Java版本
java -version

# 检查配置文件
cat application.yml
```

#### 8.1.2 OAuth2认证失败

**问题**: OAuth2认证失败
**解决方案**:
```bash
# 检查GitLab应用配置
# 确认client_id和client_secret正确
# 检查重定向URI匹配

# 查看详细日志
tail -f logs/mcp-oauth2-server.log
```

#### 8.1.3 GitLab API调用失败

**问题**: GitLab API调用失败
**解决方案**:
```bash
# 检查访问令牌有效性
curl -X GET "https://gitlab.com/api/v4/user" \
  -H "Authorization: Bearer your_access_token"

# 检查网络连接
ping gitlab.com

# 检查防火墙设置
```

### 8.2 调试配置

```yaml
# 启用调试日志
logging:
  level:
    com.wwj.mcp.server: DEBUG
    org.springframework.security.oauth2: TRACE
    org.springframework.security: DEBUG
    org.springframework.web.client: DEBUG
```

### 8.3 性能调优

```yaml
# JVM调优
JAVA_OPTS="-Xmx1024m -Xms512m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"

# 连接池调优
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
```

## 9. 生产环境部署

### 9.1 生产环境配置

```yaml
# application-prod.yml
spring:
  profiles:
    active: prod
  
  security:
    oauth2:
      authorization-server:
        client:
          gitlab-client:
            registration:
              client-secret: ${GITLAB_CLIENT_SECRET_ENCRYPTED}
              client-authentication-methods: client_secret_post
              authorization-grant-types: authorization_code
              redirect-uris: ${GITLAB_REDIRECT_URI}
              scopes: read_user,read_api

# 生产环境日志配置
logging:
  level:
    com.wwj.mcp.server: INFO
    org.springframework.security.oauth2: WARN
  file:
    name: /var/log/mcp-oauth2-server.log
  pattern:
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
```

### 9.2 安全配置

```bash
# 使用强密钥
export JWT_SECRET_KEY=$(openssl rand -base64 64)

# 加密客户端密钥
export GITLAB_CLIENT_SECRET_ENCRYPTED=$(echo "your_secret" | openssl enc -aes-256-cbc -base64)

# 设置安全头
export SECURITY_HEADERS_ENABLED=true
```

### 9.3 高可用部署

```yaml
# docker-compose.prod.yml
version: '3.8'

services:
  mcp-oauth2-server-1:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
    volumes:
      - ./logs:/app/logs
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3

  mcp-oauth2-server-2:
    build: .
    ports:
      - "8081:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
    volumes:
      - ./logs:/app/logs
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3

  nginx:
    image: nginx:alpine
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf
      - ./ssl:/etc/nginx/ssl
    depends_on:
      - mcp-oauth2-server-1
      - mcp-oauth2-server-2
```

## 10. 总结

本部署测试指南提供了：

- **完整的环境准备**: 系统要求和依赖检查
- **GitLab应用注册**: 详细的注册流程
- **本地开发环境**: 环境变量和配置
- **Docker部署**: 容器化部署方案
- **测试验证**: 完整的测试流程
- **性能测试**: 负载和压力测试
- **监控日志**: 应用监控和指标
- **故障排除**: 常见问题和解决方案
- **生产部署**: 生产环境配置和安全
- **高可用部署**: 高可用架构设计

该指南为Spring AI Code项目的OAuth2混合认证架构提供了完整的部署和测试解决方案。

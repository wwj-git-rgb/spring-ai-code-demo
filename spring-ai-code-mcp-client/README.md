# Spring AI MCP客户端

## 项目概述

本项目是基于Spring AI框架实现的MCP（Model Context Protocol）客户端，严格按照Spring AI官方示例模板实现，支持SSE连接和工具调用功能。

## 功能特性

### 核心功能
- **SSE连接**: 支持Server-Sent Events长连接
- **工具调用**: 通过ChatClient调用MCP工具
- **配置管理**: 支持多环境配置
- **测试框架**: 完整的测试套件

### 技术栈
- Spring Boot 3.4.x
- Spring AI 1.1.0-SNAPSHOT
- JDK 17
- MCP WebFlux客户端

## 快速开始

### 1. 环境要求
- JDK 17+
- Maven 3.6+
- Spring Boot 3.4.x
- Spring AI 1.1.0-SNAPSHOT

### 2. 配置设置

#### 2.1 环境变量配置
```bash
export ANTHROPIC_API_KEY=your-anthropic-api-key
```

#### 2.2 MCP服务器配置
编辑 `src/main/resources/mcp-servers-config.json`：

```json
{
  "mcpServers": {
    "wwj-mcp": {
      "name": "wwj-mcp",
      "type": "sse",
      "description": "wwj MCP服务器",
      "isActive": true,
      "baseUrl": "http://localhost:8081/open/api/mcp/sse",
      "headers": {
        "apiKey": "a76946023893b9ee989b3889d791b2b3",
        "baseUrl": "https://10.50.2.172"
      }
    }
  }
}
```

### 3. 运行应用

#### 方式一：直接运行
```bash
mvn spring-boot:run
```

#### 方式二：使用测试配置
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=test
```

### 4. 测试输出示例

```
=== Spring AI MCP客户端测试开始 ===

>>> 问题: 测试MCP工具调用功能
>>> 助手回复: [AI助手的回复内容]

=== Spring AI MCP客户端测试完成 ===
```

## 配置说明

### 应用配置 (application.yml)
```yaml
spring:
  application:
    name: mcp-code-client
  main:
    web-application-type: none
  ai:
    anthropic:
      api-key: ${ANTHROPIC_API_KEY:your-anthropic-api-key}
    mcp:
      client:
        sse:
          servers-configuration: classpath:/mcp-servers-config.json

ai.user.input=测试MCP工具调用功能
```

### MCP服务器配置 (mcp-servers-config.json)
- **name**: 服务器名称
- **type**: 连接类型（sse）
- **baseUrl**: MCP服务器SSE端点
- **headers**: 请求头配置（API Key等）

## 项目结构

```
spring-ai-code-mcp-client/
├── src/main/java/com/wwj/code/mcp/
│   └── SpringAiCodeClientApplication.java    # 主启动类
├── src/main/resources/
│   ├── application.yml                       # 主配置文件
│   ├── application-test.yml                  # 测试配置文件
│   └── mcp-servers-config.json              # MCP服务器配置
└── pom.xml                                   # Maven配置
```

## 开发说明

### 基于Spring AI示例模板
本项目严格按照Spring AI官方MCP客户端示例模板实现：
- 使用`spring-ai-starter-mcp-client-webflux`依赖
- 采用`ChatClient.Builder`和`ToolCallbackProvider`
- 支持SSE连接方式
- 遵循官方配置模式

### 核心组件
- **SpringAiCodeClientApplication**: 主启动类，包含CommandLineRunner
- **ChatClient**: Spring AI聊天客户端
- **ToolCallbackProvider**: 工具回调提供者
- **MCP配置**: JSON格式的服务器配置

## 故障排除

### 常见问题

1. **连接失败**
   - 检查MCP服务器是否运行在指定端口
   - 验证API Key是否正确
   - 确认网络连接是否正常

2. **工具调用失败**
   - 检查MCP服务器配置是否正确
   - 验证工具是否可用
   - 查看日志获取详细错误信息

3. **环境变量问题**
   - 确保设置了ANTHROPIC_API_KEY环境变量
   - 检查配置文件中的默认值

### 日志配置
```yaml
logging:
  level:
    com.wwj.code.mcp: DEBUG
    org.springframework.ai: INFO
    io.modelcontextprotocol: DEBUG
```

## 许可证

本项目采用Apache License 2.0许可证。

## 联系方式

如有问题或建议，请联系项目维护者。

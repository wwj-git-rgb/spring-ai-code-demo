# Spring AI Code MCP Module

## 模块概述

Spring AI Code MCP Module 是项目的MCP（Model Context Protocol）协议核心模块，提供完整的MCP服务器功能。该模块支持WebMVC和SSE传输模式，提供资源、提示词、自动完成等功能。

## 功能特性

- **MCP协议支持**: 完整的MCP协议实现
- **多种传输模式**: 支持WebMVC、SSE、STDIO传输
- **资源管理**: 提供资源访问和管理功能
- **提示词系统**: 支持动态提示词生成
- **自动完成**: 提供智能自动完成功能
- **工具集成**: 集成Spring AI工具系统

## 技术栈

- **Spring AI**: 1.1.0-SNAPSHOT
- **Spring Boot**: 3.4.1
- **Java**: 17
- **MCP协议**: Model Context Protocol
- **WebMVC**: Spring Web MVC

## 模块结构

```
spring-ai-code-mcp/
├── src/main/java/com/wwj/code/mcp/
│   ├── config/                        # 配置类
│   │   ├── McpConfig.java            # MCP配置
│   │   └── server/                   # 服务器配置
│   ├── server/                        # 服务器组件
│   │   ├── resource/                  # 资源提供者
│   │   │   └── user/                  # 用户资源
│   │   ├── prompt/                    # 提示词提供者
│   │   │   └── common/                # 通用提示词
│   │   ├── completion/                # 自动完成提供者
│   │   │   └── common/                # 通用自动完成
│   │   └── application/               # 应用层
│   └── service/                       # 服务层
│       ├── tool/                      # 工具服务
│       ├── common/                    # 通用服务
│       └── filter/                    # 过滤器服务
├── src/test/java/com/wwj/code/mcp/    # 测试代码
├── pom.xml                           # Maven配置
└── README.md                         # 模块说明
```

## 核心组件

### McpConfig
MCP配置类，负责：
- 扫描mcp模块的所有包
- 注册MCP组件
- 配置服务器参数

### 资源提供者 (Resource Providers)
提供各种资源的访问：
- **UserProfileResourceProvider**: 用户配置文件资源
- **文件资源**: 文件系统资源访问
- **网络资源**: 网络资源访问

### 提示词提供者 (Prompt Providers)
提供动态提示词：
- **PromptProvider**: 通用提示词
- **模板提示词**: 基于模板的提示词
- **上下文提示词**: 上下文相关提示词

### 自动完成提供者 (Completion Providers)
提供智能自动完成：
- **CompletionProvider**: 通用自动完成
- **代码自动完成**: 代码相关自动完成
- **命令自动完成**: 命令相关自动完成

### 工具服务 (Tool Services)
集成Spring AI工具：
- **McpToolService**: MCP工具服务
- **工具注册**: 动态工具注册
- **工具执行**: 工具调用执行

## 依赖关系

### 内部依赖
- `spring-ai-code-common`: 通用组件模块
- `spring-ai-code-model`: 数据模型模块
- `spring-ai-code-mcp-ailpha`: AiLPHA业务模块

### 外部依赖
- `spring-ai-starter-mcp-server-webmvc`: Spring AI MCP服务器
- `spring-boot-starter-validation`: 数据验证
- `lombok`: 代码简化

## 使用方式

### 在其他模块中使用
```xml
<dependency>
    <groupId>com.wwj.code</groupId>
    <artifactId>spring-ai-code-mcp</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 配置扫描
```java
@ComponentScan(basePackages = {
    "com.wwj.code.mcp.*"    // 扫描mcp模块的所有包
})
```

## MCP协议功能

### 资源访问
```java
// 访问用户配置文件资源
@McpResource("user://profile/{userId}")
public UserProfile getUserProfile(String userId) {
    // 实现资源访问逻辑
    return userProfileService.getProfile(userId);
}
```

### 提示词生成
```java
// 生成动态提示词
@McpPrompt("analyze_code")
public String generateCodeAnalysisPrompt(String language, String code) {
    return String.format("请分析以下%s代码：\n%s", language, code);
}
```

### 自动完成
```java
// 提供自动完成建议
@McpComplete("file_path")
public List<String> completeFilePath(String partialPath) {
    // 实现文件路径自动完成
    return fileService.suggestPaths(partialPath);
}
```

## 传输模式

### WebMVC模式
- **端点**: `/api/v1.0/mcp/*`
- **协议**: HTTP/HTTPS
- **特点**: 标准REST API

### SSE模式
- **端点**: `/api/v1.0/mcp/sse`
- **协议**: Server-Sent Events
- **特点**: 实时流式传输

### STDIO模式
- **协议**: 标准输入输出
- **特点**: 命令行工具集成

## 开发指南

### 添加新的资源提供者
1. 在`server/resource`包下创建提供者类
2. 使用`@McpResource`注解定义资源URI
3. 实现资源访问逻辑
4. 添加错误处理

### 添加新的提示词提供者
1. 在`server/prompt`包下创建提供者类
2. 使用`@McpPrompt`注解定义提示词
3. 实现提示词生成逻辑
4. 支持参数化提示词

### 添加新的自动完成提供者
1. 在`server/completion`包下创建提供者类
2. 使用`@McpComplete`注解定义自动完成
3. 实现自动完成逻辑
4. 提供智能建议

### 添加新的工具
1. 在`service/tool`包下创建工具类
2. 使用`@Tool`注解定义工具
3. 实现工具执行逻辑
4. 添加参数验证

## 配置说明

### MCP服务器配置
```yaml
spring:
  ai:
    mcp:
      server:
        port: 8080
        context-path: /api/v1.0/mcp
        sse-enabled: true
        stdio-enabled: false
```

### 资源配置
```yaml
mcp:
  resources:
    user-profile:
      enabled: true
      cache-enabled: true
    file-system:
      enabled: true
      root-path: /data
```

### 提示词配置
```yaml
mcp:
  prompts:
    templates:
      enabled: true
      cache-enabled: true
    context:
      enabled: true
      max-history: 10
```

## 注意事项

1. **协议兼容性**: 确保MCP协议版本兼容性
2. **性能优化**: 资源访问和提示词生成要考虑性能
3. **错误处理**: 提供统一的错误处理机制
4. **安全性**: 资源访问需要权限控制
5. **可扩展性**: 设计要考虑功能扩展

## 版本信息

- **当前版本**: 1.0.0
- **Java版本**: 17
- **Spring Boot版本**: 3.4.1
- **Spring AI版本**: 1.1.0-SNAPSHOT
- **MCP协议版本**: 最新版本

## 相关文档

- [项目整体说明](../README.md)
- [技术架构文档](../docs/architecture/技术架构.md)
- [文档中心](../docs/README.md)

## 模块信息

- 名称: spring-ai-code-mcp
- 版本: 1.0.0
- Java: 17
- Spring Boot: 3.4.1
- Spring AI: 1.1.0-SNAPSHOT
- 关键依赖: spring-ai-starter-mcp-server-webmvc, spring-boot-starter-validation, lombok
- 职责: MCP核心协议实现与资源/提示词/自动完成/工具服务

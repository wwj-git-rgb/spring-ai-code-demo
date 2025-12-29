# Spring AI Code Common Module

## 模块概述

Spring AI Code Common Module 是项目的通用组件模块，提供跨模块共享的通用功能。该模块包含配置管理、拦截器、上下文、工具类等基础组件。

## 功能特性

- **配置管理**: 提供通用配置类和API Key管理
- **拦截器**: 提供HTTP请求拦截和API Key验证
- **上下文**: 提供应用上下文管理
- **工具类**: 提供MCP相关的通用工具方法
- **提供者**: 提供API Key提供者接口和实现

## 技术栈

- **Spring Boot**: 3.4.1
- **Spring AI**: 1.1.0-SNAPSHOT
- **Java**: 17
- **Lombok**: 代码简化

## 模块结构

```
spring-ai-code-common/
├── src/main/java/com/wwj/code/common/
│   ├── config/                        # 配置类
│   │   ├── CommonConfig.java         # 通用配置
│   │   └── ApiKeyConfiguration.java  # API Key配置
│   ├── interceptor/                   # 拦截器
│   │   └── ApiKeyRequestInterceptor.java
│   ├── context/                       # 上下文
│   ├── provider/                      # 提供者
│   │   ├── ApiKeyProvider.java       # API Key提供者接口
│   │   └── ContextApiKeyProvider.java # 上下文API Key提供者
│   └── McpUtils.java                  # MCP工具类
├── pom.xml                           # Maven配置
└── README.md                         # 模块说明
```

## 核心组件

### CommonConfig
通用配置类，负责：
- 扫描common模块的所有包
- 注册通用组件
- 提供基础配置

### ApiKeyConfiguration
API Key配置类，负责：
- API Key验证配置
- 安全策略配置
- 认证管理

### ApiKeyRequestInterceptor
API Key请求拦截器，负责：
- 请求拦截和验证
- API Key检查
- 安全控制

### McpUtils
MCP工具类，提供：
- MCP相关的通用方法
- 工具函数
- 辅助功能

## 依赖关系

### 内部依赖
- 无内部模块依赖

### 外部依赖
- `spring-boot-starter`: Spring Boot基础依赖
- `spring-ai-starter-mcp-server-webmvc`: Spring AI MCP服务器
- `lombok`: 代码简化工具

## 使用方式

### 在其他模块中使用
```xml
<dependency>
    <groupId>com.wwj.code</groupId>
    <artifactId>spring-ai-code-common</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 配置扫描
```java
@ComponentScan(basePackages = {
    "com.wwj.code.common.*"    // 扫描common模块的所有包
})
```

## 核心功能

### API Key管理
```java
// 获取API Key提供者
@Autowired
private ApiKeyProvider apiKeyProvider;

// 验证API Key
String apiKey = apiKeyProvider.getApiKey();
if (apiKeyProvider.isValid(apiKey)) {
    // 处理有效请求
}
```

### 请求拦截
```java
// 拦截器自动处理API Key验证
// 无需手动调用，框架自动拦截
```

### MCP工具使用
```java
// 使用MCP工具类
String result = McpUtils.formatResponse(data);
```

## 配置说明

### 通用配置
- **包扫描**: 自动扫描common模块的所有包
- **组件注册**: 自动注册所有@Component、@Service等注解的类

### API Key配置
- **验证策略**: 支持多种验证策略
- **安全控制**: 提供安全控制机制
- **错误处理**: 统一的错误处理机制

## 开发指南

### 添加新配置
1. 在`config`包下创建配置类
2. 使用`@Configuration`注解
3. 配置会被自动扫描

### 添加新拦截器
1. 在`interceptor`包下创建拦截器
2. 实现`HandlerInterceptor`接口
3. 在配置类中注册拦截器

### 添加新工具类
1. 在根包下创建工具类
2. 使用静态方法或@Component注解
3. 提供清晰的文档说明

## 注意事项

1. **模块独立性**: 该模块不依赖其他业务模块
2. **通用性**: 提供的功能应该是通用的，不包含业务逻辑
3. **性能**: 工具类和方法应该考虑性能影响
4. **安全性**: API Key管理涉及安全，需要谨慎处理

## 版本信息

- **当前版本**: 1.0.0
- **Java版本**: 17
- **Spring Boot版本**: 3.4.1
- **Spring AI版本**: 1.1.0-SNAPSHOT

## 相关文档

- [项目整体说明](../README.md)
- [技术架构文档](../docs/architecture/技术架构.md)
- [文档中心](../docs/README.md)

## 模块信息

- 名称: spring-ai-code-common
- 版本: 1.0.0
- Java: 17
- Spring Boot: 3.4.1
- Spring AI: 1.1.0-SNAPSHOT
- 关键依赖: spring-boot-starter, spring-ai-starter-mcp-server-webmvc, lombok
- 职责: 通用配置、拦截器、上下文、工具类与API Key管理

# Spring AI Code Start Module

## 模块概述

Spring AI Code Start Module 是项目的启动模块，包含主应用类和启动配置。该模块负责整个应用的启动和基础配置管理。

## 功能特性

- **主应用启动**: 提供Spring Boot主应用类
- **配置管理**: 统一管理各模块的配置扫描
- **Servlet组件扫描**: 精确扫描Servlet组件，提升启动性能
- **缓存支持**: 启用Spring缓存功能
- **监听器支持**: 提供应用启动监听器

## 技术栈

- **Spring Boot**: 3.4.1
- **Java**: 17
- **Spring AI**: 1.1.0-SNAPSHOT
- **Maven**: 多模块构建

## 模块结构

```
spring-ai-code-start/
├── src/main/java/com/wwj/code/start/
│   ├── SpringAiCodeApplication.java    # 主应用类
│   ├── config/                        # 配置类
│   └── filter/                        # 过滤器
├── src/main/resources/                # 配置文件
├── pom.xml                           # Maven配置
└── README.md                         # 模块说明
```

## 核心组件

### SpringAiCodeApplication
主应用类，负责：
- Spring Boot应用启动
- 组件扫描配置
- Servlet组件扫描
- 缓存功能启用

### 配置优化
- **ComponentScan**: 扫描所有模块的config包
- **ServletComponentScan**: 精确扫描Servlet组件
- **EnableCaching**: 启用缓存功能

## 依赖关系

### 内部依赖
- `spring-ai-code-common`: 通用组件模块
- `spring-ai-code-mcp`: MCP协议模块
- `spring-ai-code-mcp-ailpha`: AiLPHA业务模块

### 外部依赖
- `spring-ai-starter-mcp-server-webmvc`: Spring AI MCP服务器

## 启动方式

### 开发环境启动
```bash
mvn spring-boot:run -pl spring-ai-code-start
```

### 生产环境启动
```bash
java -jar spring-ai-code-start/target/spring-ai-code-start-1.0.0.jar
```

## 配置说明

### 应用配置
- **主类**: `com.wwj.code.start.SpringAiCodeApplication`
- **端口**: 默认8080
- **上下文路径**: 默认/

### 组件扫描配置
```java
@ComponentScan(basePackages = {
    "com.wwj.code.*.config"    // 扫描所有模块的config包
})
```

### Servlet组件扫描
```java
@ServletComponentScan(basePackages = {
    "com.wwj.code.mcp.service.filter"  // 精确扫描过滤器
})
```

## 开发指南

### 添加新配置
1. 在对应模块创建配置类
2. 确保配置类在config包下
3. 主应用类会自动扫描

### 添加Servlet组件
1. 在`com.wwj.code.mcp.service.filter`包下创建组件
2. 使用`@WebFilter`、`@WebServlet`或`@WebListener`注解
3. 组件会被自动扫描和注册

## 注意事项

1. **模块依赖**: 启动模块依赖其他所有业务模块
2. **配置扫描**: 采用分层配置架构，避免重复扫描
3. **性能优化**: Servlet组件扫描已优化，只扫描必要的包
4. **缓存支持**: 已启用Spring缓存功能，支持缓存注解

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

- 名称: spring-ai-code-start
- 版本: 1.0.0
- Java: 17
- Spring Boot: 3.4.1
- Spring AI: 1.1.0-SNAPSHOT
- 关键依赖: spring-ai-starter-mcp-server-webmvc
- 职责: 应用启动、组件扫描与优化、缓存与Servlet扫描配置

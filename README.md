# Spring AI Code

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://openjdk.java.net/projects/jdk/17/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-green.svg)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-1.1.0--SNAPSHOT-blue.svg)](https://spring.io/projects/spring-ai)
[![Maven](https://img.shields.io/badge/Maven-3.6+-red.svg)](https://maven.apache.org/)

## 📖 项目简介

Spring AI Code 是一个基于Spring Boot和Spring AI的企业级MCP（Model Context Protocol）协议服务器项目。该项目采用多模块架构设计，提供完整的MCP协议支持，包括资源管理、提示词生成、自动完成、工具集成等功能。

## ✨ 核心特性

### 🚀 技术特性
- **多模块架构**: 7个核心模块，职责分离清晰
- **强类型设计**: 100%避免Map使用，采用强类型DTO和VO
- **DataResponse统一响应**: 所有API返回强类型DataResponse<T>，确保类型安全
- **设计模式架构**: 策略模式、单例模式、门面模式完美集成
- **分层架构**: MVC+DDD架构，代码组织规范
- **配置优化**: 精确的组件扫描，提升启动性能

### 🔧 功能特性
- **MCP协议支持**: 完整的MCP协议实现
- **多种传输模式**: 支持WebMVC、SSE、STDIO传输
- **工具集成**: 集成Spring AI工具系统
- **业务集成**: AiLPHA大数据智能安全平台集成
- **统一响应格式**: DataResponse<T>强类型响应，支持成功/错误状态统一处理

### 🛡️ 安全特性
- **API Key管理**: 动态API Key传递和验证
- **OAuth2支持**: 企业级认证支持
- **权限控制**: 细粒度的权限管理
- **安全审计**: 完整的操作日志记录

## 🏗️ 项目架构

```
spring-ai-code/
├── spring-ai-code-start/              # 🚀 启动模块
├── spring-ai-code-common/             # 🔧 通用组件模块
├── spring-ai-code-model/              # 📊 数据模型模块
├── spring-ai-code-mcp/                # 🌐 MCP协议核心模块
├── spring-ai-code-mcp-ailpha/         # 🛡️ AiLPHA业务模块
├── spring-ai-code-web/                # 🌍 Web模块（待开发）
└── spring-ai-code-ai/                 # 🤖 AI模块（待开发）
```

## 🛠️ 技术栈

- **Java**: 17
- **Spring Boot**: 3.5.5
- **Spring AI**: 1.1.0-SNAPSHOT
- **Maven**: 多模块构建
- **Hutool**: 5.8.24 (工具库)
- **Lombok**: 代码简化

## 🚀 快速开始

### 环境要求

- **JDK**: 17+
- **Maven**: 3.6+
- **Spring Boot**: 3.5.5
- **Spring AI**: 1.1.0-SNAPSHOT

### 构建项目

```bash
# 克隆项目
git clone <repository-url>
cd spring-ai-code

# 编译项目
mvn clean compile

# 运行项目
mvn spring-boot:run -pl spring-ai-code-start
```

### 配置说明

```yaml
# application.yml
spring:
  ai:
    mcp:
      server:
        enabled: true
        transport: WEBMVC
        sse-enabled: true

# AiLPHA配置
ailpha:
  api:
    base-url: https://your-ailpha-server.com
    api-key: your-api-key
    timeout: 30000
```

## 📚 模块说明

### 🚀 spring-ai-code-start
启动模块，包含主应用类和配置管理
- 主应用启动
- 配置扫描管理
- Servlet组件扫描

### 🔧 spring-ai-code-common
通用组件模块，提供跨模块共享的通用功能
- 配置管理
- 拦截器
- 工具类
- API Key管理
- **设计模式实现**: 策略模式、单例模式、门面模式

### 📊 spring-ai-code-model
数据模型模块，提供统一的数据模型定义
- DTO (数据传输对象)
- Entity (实体类)
- VO (值对象)
- Enum (枚举类)
- **强类型设计**: 100%避免Map使用

### 🌐 spring-ai-code-mcp
MCP协议核心模块，提供完整的MCP协议实现
- 资源提供者
- 提示词提供者
- 自动完成提供者
- 工具服务

### 🛡️ spring-ai-code-mcp-ailpha
AiLPHA业务模块，提供AiLPHA平台业务集成
- 探针管理
- 资产管理
- 威胁情报
- 安全联动

### 🌍 spring-ai-code-web
Web模块，提供Web界面支持（待开发）
- Web管理界面
- 静态资源管理
- 模板引擎支持

### 🤖 spring-ai-code-ai
AI模块，提供AI功能集成（待开发）
- AI模型集成
- 智能对话
- 知识库管理

## 📖 详细文档

- [文档中心](docs/README.md) - 完整的文档目录和导航
- [项目概述](docs/项目概述.md) - 项目概述和核心特性
- [技术架构](docs/architecture/技术架构.md) - 详细的技术架构设计
- [设计模式架构](docs/architecture/设计模式架构.md) - 设计模式实现和最佳实践
- [使用指南](docs/guides/) - 工具与请求数据获取指南

## 🔧 开发指南

### 代码规范
- **语言**: 中文注释和日志
- **命名**: 驼峰命名法
- **文档**: 完整的JavaDoc
- **测试**: 单元测试和集成测试

### 设计原则
- **无Map策略**: 100%避免Map使用，采用强类型设计
- **DataResponse原则**: 所有API返回DataResponse<T>，确保类型安全和统一错误处理
- **设计模式**: 策略模式、单例模式、门面模式完美集成
- **分层架构**: 清晰的层次结构
- **模块化**: 职责分离，模块独立

## 🚀 部署说明

### Docker部署
```bash
# 构建镜像
docker build -t spring-ai-code:1.0.0 .

# 运行容器
docker run -d -p 8080:8080 --name spring-ai-code spring-ai-code:1.0.0
```

### 生产环境配置
```yaml
# application-prod.yml
server:
  port: 8080
  compression:
    enabled: true

spring:
  profiles:
    active: prod

logging:
  level:
    com.wwj.code: INFO
    org.springframework.ai: WARN
```

## 📊 监控和维护

### 健康检查
- **端点**: `/health`
- **状态**: 应用状态、依赖状态
- **指标**: 性能指标、业务指标

### 日志管理
- **日志级别**: DEBUG、INFO、WARN、ERROR
- **日志格式**: 结构化日志
- **日志存储**: 文件存储、集中存储

## 🤝 贡献指南

### 开发流程
1. **Fork项目**: 从主仓库Fork
2. **创建分支**: 创建功能分支
3. **开发功能**: 按照规范开发
4. **提交代码**: 提交Pull Request
5. **代码审查**: 通过审查后合并

### 代码规范
- 遵循项目编码规范
- 添加完整的测试用例
- 更新相关文档
- 确保代码质量

## 📄 许可证

本项目采用 [Apache License 2.0](LICENSE) 许可证。

## 📞 联系方式

- **项目维护者**: wwj
- **邮箱**: [联系邮箱]
- **项目地址**: [项目仓库地址]

## 🎯 版本历史

### v1.0.0 (当前版本)
- ✅ 多模块架构设计
- ✅ MCP协议完整实现
- ✅ AiLPHA平台集成
- ✅ 强类型设计
- ✅ DataResponse统一响应改造完成
- ✅ 配置优化
- ✅ 文档完善

### 未来计划
- 🔄 Web管理界面开发
- 🔄 AI功能集成
- 🔄 性能优化
- 🔄 安全增强

## 📚 相关文档

- [文档中心](docs/README.md) - 完整的文档目录和导航
- [项目概述](docs/项目概述.md) - 项目整体介绍和核心特性
- [技术架构](docs/architecture/技术架构.md) - 详细的技术架构设计
- [设计模式架构](docs/architecture/设计模式架构.md) - 设计模式实现和最佳实践
- [使用指南](docs/guides/) - 工具与请求数据获取指南

---

⭐ 如果这个项目对您有帮助，请给我们一个星标！

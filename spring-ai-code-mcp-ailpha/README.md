# Spring AI Code AiLPHA MCP Module

## 模块概述

Spring AI Code AiLPHA MCP Module 是项目的AiLPHA大数据智能安全平台MCP模块，提供完整的MCP协议支持，包括探针管理、资产管理、威胁情报、安全联动等业务功能。

## 功能特性

- **探针管理**: 探针注册、配置、监控、事件记录、连通性测试
- **资产管理**: 资产查询、添加、组织架构、安全域管理、安全设备管理
- **威胁情报**: 情报源管理、情报数据查询、威胁分析、IOC分析
- **安全分析**: 风险资产查询、安全漏洞查询、Sherlock IP分析
- **安全联动**: IP阻断、联动策略、访问IP、阻断IP操作
- **数据管理**: 数据查询、数据导出功能
- **工单管理**: 工单查询、分配、处理、拒绝功能
- **MCP协议**: 完整的MCP协议实现，支持资源、提示词、自动完成

## 技术栈

- **Spring AI**: 1.1.0-SNAPSHOT
- **Spring Boot**: 3.4.1
- **Java**: 17
- **Hutool**: 5.8.24 (工具库)
- **MCP协议**: Model Context Protocol

## 模块结构

```
spring-ai-code-mcp-ailpha/
├── src/main/java/com/wwj/code/ailpha/
│   ├── mcp/                           # MCP协议层
│   │   ├── resource/                  # 资源提供者
│   │   │   ├── agent/                 # 探针资源
│   │   │   ├── asset/                 # 资产资源
│   │   │   ├── intelligence/          # 情报资源
│   │   │   └── security/              # 安全资源
│   │   ├── prompt/                    # 提示词提供者
│   │   │   ├── agent/                 # 探针提示词
│   │   │   ├── asset/                 # 资产提示词
│   │   │   ├── intelligence/          # 情报提示词
│   │   │   └── security/              # 安全提示词
│   │   ├── completion/                # 自动完成提供者
│   │   │   ├── agent/                 # 探针自动完成
│   │   │   ├── asset/                 # 资产自动完成
│   │   │   └── intelligence/          # 情报自动完成
│   │   ├── config/                    # MCP配置
│   │   ├── model/                     # MCP模型
│   │   └── util/                      # MCP工具
│   ├── service/                       # 服务层
│   │   ├── agent/                     # 探针服务
│   │   ├── asset/                     # 资产服务
│   │   ├── intelligence/              # 情报服务
│   │   ├── security/                  # 安全服务
│   │   ├── data/                      # 数据服务
│   │   ├── order/                     # 工单服务
│   │   ├── linkage/                   # 联动服务
│   │   └── impl/                      # 服务实现
│   ├── client/                        # 客户端
│   │   └── AiLPHAHttpClient.java      # HTTP客户端
│   ├── util/                          # 工具类
│   ├── model/                         # 数据模型
│   │   ├── dto/                       # 数据传输对象
│   │   ├── vo/                        # 值对象
│   │   └── enums/                     # 业务枚举
│   └── config/                        # 配置类
├── pom.xml                           # Maven配置
└── README.md                         # 模块说明
```

## 核心组件

### AiLPHAMcpConfig
AiLPHA MCP配置类，负责：
- 扫描ailpha模块的所有包
- 注册MCP组件
- 配置URI映射规则

### 资源提供者 (Resource Providers)

#### AgentResourceProvider
探针资源管理：
- 探针注册和配置
- 探针状态监控
- 探针事件记录
- 探针版本管理

#### AssetResourceProvider
资产资源管理：
- 资产查询和添加
- 组织架构管理
- 安全域管理
- 资产重要性评估

#### IntelligenceResourceProvider
威胁情报资源：
- 情报源管理
- 情报数据查询
- IOC分析
- 威胁类型分类

#### SecurityResourceProvider
安全联动资源：
- IP阻断管理
- 联动策略配置
- 解禁操作
- 安全事件处理

#### DataResourceProvider
数据管理资源：
- 数据查询
- 数据导出
- 数据统计

#### OrderResourceProvider
工单管理资源：
- 工单查询
- 工单分配
- 工单处理
- 工单拒绝

#### LinkageResourceProvider
联动策略资源：
- 联动策略查询
- 联动策略配置
- IP访问管理
- IP阻断管理

### 提示词提供者 (Prompt Providers)

#### AgentPromptProvider
探针相关提示词：
- 探针注册提示词
- 探针配置提示词
- 探针监控提示词

#### AssetPromptProvider
资产管理提示词：
- 资产查询提示词
- 组织架构提示词
- 安全域提示词

#### IntelligencePromptProvider
威胁情报提示词：
- 情报查询提示词
- IOC分析提示词
- 威胁评估提示词

#### SecurityPromptProvider
安全操作提示词：
- 策略配置提示词
- IP阻断提示词
- 安全事件处理提示词

### 自动完成提供者 (Completion Providers)

#### AgentCompletionProvider
探针相关自动完成：
- 探针类型自动完成
- 探针状态自动完成
- 探针版本自动完成

#### AssetCompletionProvider
资产相关自动完成：
- 资产类型自动完成
- 组织名称自动完成
- 重要性级别自动完成

#### IntelligenceCompletionProvider
情报相关自动完成：
- 情报源自动完成
- IOC类型自动完成
- 威胁类型自动完成

#### SecurityCompletionProvider
安全相关自动完成：
- 安全设备类型自动完成
- 安全域类型自动完成
- 告警级别自动完成

#### DataCompletionProvider
数据相关自动完成：
- 数据类型自动完成
- 查询条件自动完成
- 导出格式自动完成

#### OrderCompletionProvider
工单相关自动完成：
- 工单状态自动完成
- 工单类型自动完成
- 处理方式自动完成

#### LinkageCompletionProvider
联动相关自动完成：
- 联动策略类型自动完成
- 策略状态自动完成
- 操作类型自动完成

## 依赖关系

### 内部依赖
- `spring-ai-code-common`: 通用组件模块

### 外部依赖
- `spring-ai-starter-mcp-server-webmvc`: Spring AI MCP服务器
- `hutool-all`: 工具库
- `lombok`: 代码简化

## 使用方式

### 在其他模块中使用
```xml
<dependency>
    <groupId>com.wwj.code</groupId>
    <artifactId>spring-ai-code-mcp-ailpha</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 配置扫描
```java
@ComponentScan(basePackages = {
    "com.wwj.code.ailpha.*"    // 扫描ailpha模块的所有包
})
```

## 业务功能

### 探针管理
```java
// 探针注册
@McpResource("ailpha://agents/{agentCode}")
public AgentInfo getAgentInfo(String agentCode) {
    return agentService.getAgentInfo(agentCode);
}

// 探针配置
@McpResource("ailpha://agents/{agentCode}/config")
public AgentConfig getAgentConfig(String agentCode) {
    return agentService.getAgentConfig(agentCode);
}
```

### 资产管理
```java
// 资产查询
@McpResource("ailpha://assets/{assetId}")
public AssetInfo getAssetInfo(String assetId) {
    return assetService.getAssetInfo(assetId);
}

// 组织架构
@McpResource("ailpha://assets/organizations")
public List<Organization> getOrganizations() {
    return assetService.getOrganizations();
}
```

### 威胁情报
```java
// 情报查询
@McpResource("ailpha://intelligence/{sourceCode}")
public IntelligenceData getIntelligenceData(String sourceCode) {
    return intelligenceService.getIntelligenceData(sourceCode);
}

// IOC分析
@McpResource("ailpha://intelligence/ioc/{iocValue}")
public IoCAnalysis analyzeIOC(String iocValue) {
    return intelligenceService.analyzeIOC(iocValue);
}
```

### 安全联动
```java
// IP阻断
@McpResource("ailpha://security/block/{ipAddress}")
public BlockResult blockIP(String ipAddress) {
    return securityService.blockIP(ipAddress);
}

// 联动策略
@McpResource("ailpha://security/strategies/{strategyId}")
public LinkageStrategy getLinkageStrategy(String strategyId) {
    return securityService.getLinkageStrategy(strategyId);
}
```

### 数据管理
```java
// 数据查询
@McpResource("ailpha://data/query")
public DataResult queryData(DataQueryRequest request) {
    return dataService.queryData(request);
}

// 数据导出
@McpResource("ailpha://data/export")
public ExportResult exportData(DataExportRequest request) {
    return dataService.exportData(request);
}
```

### 工单管理
```java
// 工单查询
@McpResource("ailpha://orders/query")
public OrderResult queryOrders(OrderQueryRequest request) {
    return orderService.queryOrders(request);
}

// 工单分配
@McpResource("ailpha://orders/assign")
public AssignResult assignOrder(OrderAssignRequest request) {
    return orderService.assignOrder(request);
}
```

### 联动策略
```java
// 联动策略查询
@McpResource("ailpha://linkage/strategies")
public StrategyResult queryStrategies(LinkageStrategyQueryRequest request) {
    return linkageService.queryLinkageStrategies(request);
}

// IP访问
@McpResource("ailpha://linkage/access/{ipAddress}")
public AccessResult accessIp(String ipAddress, LinkageAccessIpRequest request) {
    return linkageService.accessIp(ipAddress, request);
}
```

## 开发指南

### 添加新的资源提供者
1. 在`mcp/resource`包下创建提供者类
2. 使用`@McpResource`注解定义资源URI
3. 实现资源访问逻辑
4. 添加错误处理

### 添加新的提示词提供者
1. 在`mcp/prompt`包下创建提供者类
2. 使用`@McpPrompt`注解定义提示词
3. 实现提示词生成逻辑
4. 支持参数化提示词

### 添加新的自动完成提供者
1. 在`mcp/completion`包下创建提供者类
2. 使用`@McpComplete`注解定义自动完成
3. 实现自动完成逻辑
4. 提供智能建议

### 添加新的业务服务
1. 在`service`包下创建服务接口
2. 在`service/impl`包下创建服务实现
3. 使用`@Service`注解注册服务
4. 添加业务逻辑和错误处理

## 配置说明

### AiLPHA配置
```yaml
ailpha:
  api:
    base-url: https://api.ailpha.com
    timeout: 30000
    retry-count: 3
  mcp:
    uri-prefix: "ailpha://"
    cache-enabled: true
    cache-ttl: 300
```

### 探针配置
```yaml
ailpha:
  agent:
    registration:
      enabled: true
      auto-discovery: true
    monitoring:
      enabled: true
      interval: 60
```

### 资产配置
```yaml
ailpha:
  asset:
    discovery:
      enabled: true
      scan-interval: 3600
    organization:
      sync-enabled: true
      sync-interval: 86400
```

## 完成情况

### 已完成功能 ✅
1. **探针管理**: 探针注册、配置、监控、事件记录、连通性测试
2. **资产管理**: 资产查询、添加、组织架构、安全域管理、安全设备管理
3. **威胁情报**: 情报源管理、情报数据查询、威胁分析、IOC分析
4. **安全分析**: 风险资产查询、安全漏洞查询、Sherlock IP分析
5. **安全联动**: IP阻断、联动策略、访问IP、阻断IP操作
6. **数据管理**: 数据查询、数据导出功能
7. **工单管理**: 工单查询、分配、处理、拒绝功能
8. **MCP协议**: 完整的MCP协议实现，支持资源、提示词、自动完成
9. **业务枚举**: 探针类型、状态、资产类型、风险等级等枚举类
10. **单元测试**: AgentServiceImpl的完整单元测试

### 技术特性 ✅
1. **强类型设计**: 完全避免Map使用，采用强类型DTO和VO
2. **配置化管理**: 提示词和自动完成支持外部配置文件
3. **代码复用**: 使用BaseCompletionProvider消除代码重复
4. **真实API调用**: 使用AiLPHAHttpClient进行真实HTTP调用
5. **完整日志**: 详细的日志记录和错误处理
6. **文档一致性**: 所有接口都与AiLPHA文档完全对应

## 注意事项

1. **业务逻辑**: 该模块包含具体的业务逻辑，需要谨慎修改
2. **API集成**: 需要正确配置AiLPHA API连接
3. **错误处理**: 提供统一的错误处理机制
4. **性能优化**: 考虑缓存和异步处理
5. **安全性**: 涉及安全数据，需要权限控制
6. **文档同步**: 所有接口变更需要同步更新AiLPHA文档

## 版本信息

- **当前版本**: 1.0.0
- **Java版本**: 17
- **Spring Boot版本**: 3.4.1
- **Spring AI版本**: 1.1.0-SNAPSHOT
- **Hutool版本**: 5.8.24

## 相关文档

- [项目整体说明](../README.md)
- [技术架构文档](../docs/architecture/技术架构.md)
- [AiLPHA平台文档](./AiLPHA大数据智能安全平台.md)
- [文档中心](../docs/README.md)

## 模块信息

- 名称: spring-ai-code-mcp-ailpha
- 版本: 1.0.0
- Java: 17
- Spring Boot: 3.4.1
- Spring AI: 1.1.0-SNAPSHOT
- 关键依赖: spring-ai-starter-mcp-server-webmvc, hutool-all, lombok
- 职责: AiLPHA平台业务MCP实现（探针、资产、情报、安全、联动、数据、工单）

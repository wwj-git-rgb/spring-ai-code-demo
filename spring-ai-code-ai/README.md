# Spring AI Code AI Module

## 模块概述

Spring AI Code AI Module 是项目的AI功能模块，负责集成和管理各种AI模型和服务。该模块目前处于初始阶段，为未来的AI功能开发提供基础架构。

## 功能特性

- **AI模型集成**: 集成各种AI模型和服务
- **智能对话**: 提供智能对话功能
- **文本生成**: 支持文本生成和摘要
- **代码分析**: 提供代码分析和建议
- **知识库**: 集成知识库和文档检索
- **模型管理**: AI模型的生命周期管理

## 技术栈

- **Spring AI**: 1.1.0-SNAPSHOT
- **Spring Boot**: 3.4.1
- **Java**: 17
- **OpenAI**: GPT模型集成
- **向量数据库**: 知识库存储

## 模块结构

```
spring-ai-code-ai/
├── src/main/java/com/wwj/code/ai/
│   ├── config/                         # 配置类
│   ├── service/                        # 服务层
│   │   ├── chat/                       # 对话服务
│   │   ├── generation/                 # 生成服务
│   │   ├── analysis/                   # 分析服务
│   │   └── knowledge/                  # 知识库服务
│   ├── model/                          # 数据模型
│   │   ├── request/                    # 请求模型
│   │   ├── response/                   # 响应模型
│   │   └── entity/                     # 实体模型
│   ├── client/                         # 客户端
│   └── util/                           # 工具类
├── src/main/resources/
│   ├── application.yml                 # 配置文件
│   └── prompts/                        # 提示词模板
├── pom.xml                           # Maven配置
└── README.md                         # 模块说明
```

## 核心组件

### AI配置
AI模块配置，负责：
- AI模型配置
- API密钥管理
- 服务端点配置
- 性能参数配置

### 对话服务 (Chat Service)
智能对话功能：
- 多轮对话管理
- 上下文维护
- 对话历史记录
- 个性化对话

### 生成服务 (Generation Service)
文本生成功能：
- 文本摘要生成
- 内容创作
- 翻译服务
- 代码生成

### 分析服务 (Analysis Service)
智能分析功能：
- 代码分析
- 文档分析
- 情感分析
- 主题分析

### 知识库服务 (Knowledge Service)
知识库管理：
- 文档索引
- 向量搜索
- 知识检索
- 知识更新

## 依赖关系

### 内部依赖
- `spring-ai-code-common`: 通用组件模块
- `spring-ai-code-model`: 数据模型模块

### 外部依赖
- `spring-ai-starter-openai`: OpenAI集成
- `spring-ai-starter-vector-store`: 向量数据库
- `spring-ai-starter-embedding`: 嵌入模型

## 使用方式

### 在其他模块中使用
```xml
<dependency>
    <groupId>com.wwj.code</groupId>
    <artifactId>spring-ai-code-ai</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 配置扫描
```java
@ComponentScan(basePackages = {
    "com.wwj.code.ai.*"    // 扫描ai模块的所有包
})
```

## AI功能示例

### 智能对话
```java
@Service
public class ChatService {
    
    @Autowired
    private ChatClient chatClient;
    
    public String chat(String message, String userId) {
        Prompt prompt = new Prompt(message);
        ChatResponse response = chatClient.call(prompt);
        return response.getResult().getOutput().getContent();
    }
}
```

### 代码分析
```java
@Service
public class CodeAnalysisService {
    
    @Autowired
    private ChatClient chatClient;
    
    public CodeAnalysisResult analyzeCode(String code, String language) {
        String prompt = String.format("请分析以下%s代码的质量和潜在问题：\n%s", language, code);
        Prompt analysisPrompt = new Prompt(prompt);
        ChatResponse response = chatClient.call(analysisPrompt);
        
        return new CodeAnalysisResult(response.getResult().getOutput().getContent());
    }
}
```

### 知识检索
```java
@Service
public class KnowledgeService {
    
    @Autowired
    private VectorStore vectorStore;
    
    public List<Document> searchKnowledge(String query) {
        return vectorStore.similaritySearch(query, 5);
    }
}
```

## 开发计划

### 第一阶段：基础架构
- [ ] 创建AI配置类
- [ ] 集成OpenAI服务
- [ ] 设置向量数据库
- [ ] 创建基础服务接口

### 第二阶段：核心功能
- [ ] 实现智能对话服务
- [ ] 实现文本生成服务
- [ ] 实现代码分析服务
- [ ] 实现知识库服务

### 第三阶段：高级功能
- [ ] 多模型支持
- [ ] 模型性能优化
- [ ] 知识库管理界面
- [ ] AI模型监控

## 配置说明

### AI模型配置
```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      base-url: https://api.openai.com
      chat:
        options:
          model: gpt-3.5-turbo
          temperature: 0.7
          max-tokens: 1000
```

### 向量数据库配置
```yaml
spring:
  ai:
    vectorstore:
      type: chroma
      chroma:
        host: localhost
        port: 8000
        collection-name: knowledge-base
```

### 知识库配置
```yaml
ai:
  knowledge:
    base-path: /data/knowledge
    index-interval: 3600
    max-documents: 10000
    embedding-model: text-embedding-ada-002
```

## 开发指南

### 添加新的AI服务
1. 在`service`包下创建服务接口
2. 在对应的子包下创建服务实现
3. 使用`@Service`注解注册服务
4. 添加AI模型调用逻辑

### 添加新的数据模型
1. 在`model`包下创建数据模型
2. 使用强类型设计，避免Map
3. 添加验证注解
4. 提供清晰的文档

### 集成新的AI模型
1. 在`client`包下创建客户端
2. 实现模型调用接口
3. 添加错误处理
4. 配置模型参数

### 添加提示词模板
1. 在`src/main/resources/prompts`目录下创建模板
2. 使用参数化设计
3. 提供多语言支持
4. 添加使用说明

## 注意事项

1. **API密钥安全**: 妥善管理AI服务的API密钥
2. **成本控制**: 监控AI服务的使用成本
3. **性能优化**: 考虑缓存和异步处理
4. **错误处理**: 提供完善的错误处理机制
5. **模型选择**: 根据需求选择合适的AI模型

## 版本信息

- **当前版本**: 1.0.0
- **Java版本**: 17
- **Spring Boot版本**: 3.4.1
- **Spring AI版本**: 1.1.0-SNAPSHOT
- **开发状态**: 初始阶段

## 相关文档

- [项目整体说明](../README.md)
- [技术架构文档](../docs/architecture/技术架构.md)
- [文档中心](../docs/README.md)

## 模块信息

- 名称: spring-ai-code-ai
- 版本: 1.0.0
- Java: 17
- Spring Boot: 3.4.1
- Spring AI: 1.1.0-SNAPSHOT
- 关键依赖: 规划中（后续补充）
- 职责: AI能力集成与服务（初始阶段）

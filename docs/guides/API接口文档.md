# Spring AI Code API接口文档

## 📋 概述

Spring AI Code 项目提供了完整的MCP（Model Context Protocol）协议支持，包括资源管理、提示词生成、自动完成、工具集成等功能。本文档详细说明了项目的API接口设计和使用方法。

## 🏗️ API架构

### 基础路径
```
/api/v1.0/          # 基础API路径
/api/v1.0/mcp/      # MCP协议相关接口
/api/v1.0/oauth/    # OAuth认证相关接口
/health             # 健康检查接口
```

### 响应格式
所有API接口都遵循统一的响应格式，使用DataResponse<T>强类型响应：

#### 成功响应格式
```json
{
  "success": true,
  "data": {
    // 具体数据内容（强类型实体对象）
  },
  "message": "操作成功",
  "timestamp": 1640995200000,
  "responseType": "SUCCESS"
}
```

#### 错误响应格式
```json
{
  "success": false,
  "error": {
    "code": "BadArgument",
    "message": "参数验证失败",
    "target": "request",
    "details": []
  },
  "timestamp": 1640995200000,
  "responseType": "ERROR"
}
```

#### 强类型实体类
项目使用强类型实体类替代Map<String, Object>，提供更好的类型安全和开发体验：

- **Agent模块**: AgentInfo、AgentConfig、AgentEvent、AgentMonitor、AgentPackage、AgentRule、AgentFile、AgentConnectivity
- **Alarm模块**: AlarmInfo、AlarmDetail、AlarmStatus  
- **Asset模块**: AssetInfo、AssetDetail、Organization
- **Intelligence模块**: IntelligenceInfo、IntelligenceDetail

## 🔧 健康检查接口

### 获取应用状态
```
GET /health
```

**响应示例**:
```json
{
  "status": "UP",
  "components": {
    "mcp": {
      "status": "UP"
    },
    "ailpha": {
      "status": "UP"
    }
  }
}
```

## 🌐 MCP协议接口

### 1. 资源管理

#### 1.1 获取资源列表
```
GET /api/v1.0/mcp/resources
```

**请求参数**:
- `type` (可选): 资源类型过滤
- `limit` (可选): 返回数量限制

**响应示例**:
```json
{
  "success": true,
  "data": [
    {
      "uri": "user-profile://john",
      "name": "用户配置文件",
      "description": "提供特定用户的配置文件信息",
      "mimeType": "text/plain"
    }
  ],
  "message": "获取资源列表成功"
}
```

#### 1.2 读取资源内容
```
GET /api/v1.0/mcp/resources/{uri}
```

**路径参数**:
- `uri`: 资源URI

**响应示例**:
```json
{
  "success": true,
  "data": {
    "contents": [
      {
        "uri": "user-profile://john",
        "mimeType": "text/plain",
        "text": "姓名: John Smith\n邮箱: john.smith@example.com\n年龄: 32\n位置: New York"
      }
    ]
  },
  "message": "读取资源成功"
}
```

### 2. 提示词管理

#### 2.1 获取提示词列表
```
GET /api/v1.0/mcp/prompts
```

**请求参数**:
- `category` (可选): 提示词分类
- `limit` (可选): 返回数量限制

**响应示例**:
```json
{
  "success": true,
  "data": [
    {
      "id": "code-analysis",
      "name": "代码分析提示词",
      "description": "用于分析代码质量和性能",
      "content": "请分析以下代码的质量和性能问题...",
      "category": "development"
    }
  ],
  "message": "获取提示词列表成功"
}
```

#### 2.2 创建提示词
```
POST /api/v1.0/mcp/prompts
```

**请求体**:
```json
{
  "name": "新提示词",
  "description": "提示词描述",
  "content": "提示词内容",
  "category": "development"
}
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "id": "new-prompt-123",
    "name": "新提示词",
    "description": "提示词描述",
    "content": "提示词内容",
    "category": "development",
    "createTime": 1640995200000
  },
  "message": "创建提示词成功"
}
```

### 3. 自动完成

#### 3.1 获取自动完成建议
```
POST /api/v1.0/mcp/completions
```

**请求体**:
```json
{
  "prompt": "用户输入的文本",
  "context": {
    "language": "java",
    "framework": "spring"
  },
  "maxTokens": 100
}
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "completions": [
      {
        "text": "建议的完成文本",
        "confidence": 0.95,
        "type": "code"
      }
    ]
  },
  "message": "获取自动完成建议成功"
}
```

### 4. 工具调用

#### 4.1 获取工具列表
```
GET /api/v1.0/mcp/tools
```

**响应示例**:
```json
{
  "success": true,
  "data": [
    {
      "name": "getAgentList",
      "description": "获取探针列表",
      "inputSchema": {
        "type": "object",
        "properties": {
          "agentType": {
            "type": "string",
            "description": "探针类型"
          },
          "status": {
            "type": "string",
            "description": "探针状态"
          }
        }
      }
    }
  ],
  "message": "获取工具列表成功"
}
```

#### 4.2 执行工具调用
```
POST /api/v1.0/mcp/tools/{toolName}/execute
```

**路径参数**:
- `toolName`: 工具名称

**请求体**:
```json
{
  "arguments": {
    "agentType": "soc",
    "status": "active"
  }
}
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "result": "工具执行结果",
    "executionTime": 150,
    "toolName": "getAgentList"
  },
  "message": "工具执行成功"
}
```

## 🛡️ AiLPHA业务接口

### 1. 探针管理

#### 1.1 注册探针
```
POST /api/v1.0/ailpha/agents/register
```

**请求体**:
```json
{
  "agentCode": "AGENT001",
  "agentIp": "192.168.1.100",
  "agentType": "soc",
  "name": "SOC探针1",
  "machineCode": "MACHINE001",
  "softVersion": "3.0.1",
  "licenseCode": "LICENSE001",
  "licenseType": 1,
  "licenseVersion": 1,
  "orgId": "ORG001"
}
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "agentId": "AGENT001",
    "status": "registered",
    "registerTime": 1640995200000
  },
  "message": "探针注册成功"
}
```

#### 1.2 获取探针列表
```
GET /api/v1.0/ailpha/agents
```

**请求参数**:
- `agentType` (可选): 探针类型
- `status` (可选): 探针状态
- `page` (可选): 页码
- `size` (可选): 每页数量

**响应示例**:
```json
{
  "success": true,
  "data": {
    "agents": [
      {
        "agentId": "AGENT001",
        "agentCode": "AGENT001",
        "agentIp": "192.168.1.100",
        "agentType": "soc",
        "name": "SOC探针1",
        "status": "active",
        "softVersion": "3.0.1",
        "lastHeartbeat": 1640995200000
      }
    ],
    "total": 1,
    "page": 1,
    "size": 10
  },
  "message": "获取探针列表成功"
}
```

#### 1.3 获取探针配置
```
GET /api/v1.0/ailpha/agents/{agentCode}/config
```

**路径参数**:
- `agentCode`: 探针代码

**请求参数**:
- `ruleVersion` (可选): 规则版本
- `version` (可选): 配置版本

**响应示例**:
```json
{
  "success": true,
  "data": {
    "agentCode": "AGENT001",
    "config": {
      "rules": [
        {
          "id": "RULE001",
          "name": "安全规则1",
          "content": "规则内容",
          "version": "1.0"
        }
      ],
      "settings": {
        "heartbeatInterval": 30,
        "logLevel": "INFO"
      }
    },
    "version": 1
  },
  "message": "获取探针配置成功"
}
```

### 2. 资产管理

#### 2.1 获取资产列表
```
GET /api/v1.0/ailpha/assets
```

**请求参数**:
- `type` (可选): 资产类型
- `status` (可选): 资产状态
- `orgId` (可选): 组织ID
- `page` (可选): 页码
- `size` (可选): 每页数量

**响应示例**:
```json
{
  "success": true,
  "data": {
    "assets": [
      {
        "assetId": "ASSET001",
        "name": "服务器1",
        "type": "server",
        "ip": "192.168.1.100",
        "status": "online",
        "orgId": "ORG001",
        "createTime": 1640995200000
      }
    ],
    "total": 1,
    "page": 1,
    "size": 10
  },
  "message": "获取资产列表成功"
}
```

### 3. 威胁情报

#### 3.1 查询威胁情报
```
POST /api/v1.0/ailpha/intelligence/query
```

**请求体**:
```json
{
  "indicators": [
    {
      "type": "ip",
      "value": "192.168.1.100"
    },
    {
      "type": "domain",
      "value": "example.com"
    }
  ],
  "sources": ["source1", "source2"]
}
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "results": [
      {
        "indicator": "192.168.1.100",
        "type": "ip",
        "threatLevel": "high",
        "description": "恶意IP地址",
        "sources": ["source1"],
        "lastSeen": 1640995200000
      }
    ]
  },
  "message": "查询威胁情报成功"
}
```

## 🔐 认证接口

### 1. OAuth2认证

#### 1.1 获取授权码
```
GET /api/v1.0/oauth/authorize
```

**请求参数**:
- `client_id`: 客户端ID
- `redirect_uri`: 重定向URI
- `response_type`: 响应类型 (code)
- `scope`: 权限范围
- `state`: 状态参数

#### 1.2 获取访问令牌
```
POST /api/v1.0/oauth/token
```

**请求体**:
```json
{
  "grant_type": "authorization_code",
  "code": "授权码",
  "redirect_uri": "重定向URI",
  "client_id": "客户端ID",
  "client_secret": "客户端密钥"
}
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "access_token": "访问令牌",
    "token_type": "Bearer",
    "expires_in": 3600,
    "refresh_token": "刷新令牌",
    "scope": "read write"
  },
  "message": "获取访问令牌成功"
}
```

### 2. API Key认证

#### 2.1 验证API Key
```
POST /api/v1.0/auth/verify
```

**请求头**:
```
X-API-Key: your-api-key
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "valid": true,
    "permissions": ["read", "write"],
    "expiresAt": 1640995200000
  },
  "message": "API Key验证成功"
}
```

## 📊 错误处理

### 错误响应格式
```json
{
  "success": false,
  "error": {
    "code": "ERROR_CODE",
    "message": "错误描述",
    "details": "详细错误信息"
  },
  "timestamp": 1640995200000
}
```

### 常见错误码

| 错误码 | HTTP状态码 | 描述 |
|--------|------------|------|
| `BadArgument` | 400 | 参数无效 |
| `Unauthorized` | 401 | 未授权 |
| `Forbidden` | 403 | 禁止访问 |
| `NotFound` | 404 | 资源未找到 |
| `Conflict` | 409 | 资源冲突 |
| `InternalError` | 500 | 内部错误 |

### 错误处理示例

#### 参数错误
```json
{
  "success": false,
  "error": {
    "code": "BadArgument",
    "message": "参数agentType不能为空",
    "details": "Required parameter 'agentType' is missing"
  },
  "timestamp": 1640995200000
}
```

#### 认证失败
```json
{
  "success": false,
  "error": {
    "code": "Unauthorized",
    "message": "API Key无效",
    "details": "Invalid API key provided"
  },
  "timestamp": 1640995200000
}
```

## 🔧 开发工具

### 1. API测试

#### 使用curl测试
```bash
# 获取探针列表
curl -X GET "http://localhost:8080/api/v1.0/ailpha/agents" \
  -H "X-API-Key: your-api-key" \
  -H "Content-Type: application/json"

# 注册探针
curl -X POST "http://localhost:8080/api/v1.0/ailpha/agents/register" \
  -H "X-API-Key: your-api-key" \
  -H "Content-Type: application/json" \
  -d '{
    "agentCode": "AGENT001",
    "agentIp": "192.168.1.100",
    "agentType": "soc",
    "name": "SOC探针1"
  }'
```

#### 使用Postman测试
1. 导入API集合
2. 设置环境变量
3. 配置认证信息
4. 执行API测试

### 2. 调试模式

启用调试模式查看详细日志：

```yaml
logging:
  level:
    com.wwj.code: DEBUG
    org.springframework.ai: DEBUG
    org.springframework.web: DEBUG
```

### 3. 监控指标

#### 健康检查
```
GET /actuator/health
```

#### 应用指标
```
GET /actuator/metrics
```

#### 应用信息
```
GET /actuator/info
```

## 📚 最佳实践

### 1. 请求优化
- 使用适当的HTTP方法
- 合理设置请求头
- 避免过大的请求体
- 使用分页参数

### 2. 错误处理
- 检查HTTP状态码
- 解析错误响应
- 实现重试机制
- 记录错误日志

### 3. 性能优化
- 使用连接池
- 实现缓存机制
- 异步处理
- 批量操作

### 4. 安全考虑
- 使用HTTPS
- 验证API Key
- 限制请求频率
- 日志脱敏

## 📞 技术支持

### 联系方式
- **API文档**: [文档地址]
- **技术支持**: [支持邮箱]
- **问题反馈**: [反馈地址]

### 更新日志
- **v1.0.0**: 初始版本，支持基础MCP协议和AiLPHA集成
- **v1.1.0**: 新增OAuth2认证支持
- **v1.2.0**: 优化API响应格式，增强错误处理

---

**总结**: 本文档详细说明了Spring AI Code项目的API接口设计和使用方法。通过本文档，开发者可以快速了解API功能，进行接口集成和开发工作。

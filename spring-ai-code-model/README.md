# Spring AI Code Model Module

## 模块概述

Spring AI Code Model Module 是项目的数据模型模块，提供统一的数据传输对象（DTO）、实体类（Entity）、值对象（VO）和枚举类。该模块遵循强类型设计原则，避免使用Map类型。

## 功能特性

- **强类型设计**: 所有数据模型都使用强类型，避免Map使用
- **分层数据模型**: 支持DTO、Entity、VO、Enum等多种数据模型
- **验证支持**: 集成Spring Boot Validation，提供数据验证
- **模块化组织**: 按功能域组织数据模型
- **通用性**: 提供跨模块共享的数据模型

## 技术栈

- **Spring Boot Validation**: 数据验证
- **Java**: 17
- **Lombok**: 代码简化
- **Maven**: 模块管理

## 模块结构

```
spring-ai-code-model/
├── src/main/java/com/wwj/code/model/
│   ├── config/                        # 配置类
│   │   └── ModelConfig.java          # 模型配置
│   ├── system/                        # 系统相关模型
│   ├── common/                        # 通用模型
│   └── mcp/                          # MCP相关模型
│       ├── dto/                       # 数据传输对象
│       ├── entity/                    # 实体类
│       ├── vo/                        # 值对象
│       └── enums/                     # 枚举类
├── pom.xml                           # Maven配置
└── README.md                         # 模块说明
```

## 核心组件

### ModelConfig
模型配置类，负责：
- 扫描model模块的所有包
- 注册数据模型组件
- 提供验证配置

### 数据模型类型

#### DTO (Data Transfer Object)
数据传输对象，用于：
- API请求和响应
- 模块间数据传输
- 外部接口交互

#### Entity
实体类，用于：
- 业务实体表示
- 数据库映射
- 核心业务对象

#### VO (Value Object)
值对象，用于：
- 不可变数据表示
- 业务值对象
- 计算结果表示

#### Enum
枚举类，用于：
- 状态定义
- 类型定义
- 常量管理

## 依赖关系

### 内部依赖
- `spring-ai-code-common`: 通用组件模块

### 外部依赖
- `spring-boot-starter-validation`: 数据验证
- `lombok`: 代码简化

## 使用方式

### 在其他模块中使用
```xml
<dependency>
    <groupId>com.wwj.code</groupId>
    <artifactId>spring-ai-code-model</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 配置扫描
```java
@ComponentScan(basePackages = {
    "com.wwj.code.model.*"    // 扫描model模块的所有包
})
```

## 数据模型示例

### DTO示例
```java
@Data
@Builder
public class UserRequest {
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    @Email(message = "邮箱格式不正确")
    private String email;
    
    @Min(value = 18, message = "年龄必须大于18岁")
    private Integer age;
}
```

### Entity示例
```java
@Entity
@Data
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String email;
    
    @Enumerated(EnumType.STRING)
    private UserStatus status;
}
```

### VO示例
```java
@Data
@Builder
public class UserInfo {
    private String displayName;
    private String avatar;
    private String role;
    private LocalDateTime lastLoginTime;
}
```

### Enum示例
```java
public enum UserStatus {
    ACTIVE("激活"),
    INACTIVE("未激活"),
    SUSPENDED("暂停");
    
    private final String description;
    
    UserStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
```

## 设计原则

### 强类型设计
- **禁止使用Map**: 所有数据模型都使用强类型
- **类型安全**: 编译时类型检查
- **清晰接口**: 明确的字段定义

### 分层设计
- **DTO层**: 对外接口层
- **Entity层**: 业务实体层
- **VO层**: 视图对象层
- **Enum层**: 枚举定义层

### 验证设计
- **字段验证**: 使用Bean Validation注解
- **业务验证**: 自定义验证逻辑
- **错误处理**: 统一的错误信息

## 开发指南

### 创建新的DTO
1. 在对应包下创建DTO类
2. 使用`@Data`和`@Builder`注解
3. 添加必要的验证注解
4. 提供清晰的字段说明

### 创建新的Entity
1. 在entity包下创建实体类
2. 使用JPA注解进行映射
3. 定义主键和索引
4. 考虑性能优化

### 创建新的VO
1. 在vo包下创建值对象
2. 设计不可变的数据结构
3. 提供便捷的构建方法
4. 考虑序列化支持

### 创建新的Enum
1. 在enums包下创建枚举类
2. 提供清晰的枚举值
3. 添加描述信息
4. 考虑国际化支持

## 注意事项

1. **类型安全**: 始终使用强类型，避免Object或Map
2. **验证完整性**: 为所有输入字段添加验证注解
3. **文档清晰**: 为所有字段提供清晰的注释
4. **性能考虑**: 考虑序列化和反序列化性能
5. **向后兼容**: 修改数据模型时考虑向后兼容性

## 版本信息

- **当前版本**: 1.0.0
- **Java版本**: 17
- **Spring Boot版本**: 3.4.1
- **验证框架**: Spring Boot Validation

## 相关文档

- [项目整体说明](../README.md)
- [技术架构文档](../docs/architecture/技术架构.md)
- [文档中心](../docs/README.md)

## 模块信息

- 名称: spring-ai-code-model
- 版本: 1.0.0
- Java: 17
- 关键依赖: spring-boot-starter-validation, hutool-all, lombok
- 职责: 统一的数据模型定义（DTO/Entity/VO/Enum），强类型与验证

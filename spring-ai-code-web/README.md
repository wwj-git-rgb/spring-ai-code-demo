# Spring AI Code Web Module

## 模块概述

Spring AI Code Web Module 是项目的Web模块，对应MVC架构的View层，负责视图层的逻辑处理。该模块目前处于初始阶段，为未来的Web界面开发提供基础架构。

## 功能特性

- **Web界面支持**: 为MCP服务器提供Web管理界面
- **视图层处理**: 处理前端请求和响应
- **静态资源**: 管理CSS、JavaScript、图片等静态资源
- **模板引擎**: 支持Thymeleaf等模板引擎
- **REST API**: 提供RESTful API接口

## 技术栈

- **Spring Boot**: 3.4.1
- **Spring Web MVC**: Web框架
- **Thymeleaf**: 模板引擎（可选）
- **Java**: 17
- **Maven**: 模块管理

## 模块结构

```
spring-ai-code-web/
├── src/main/java/com/wwj/code/web/
│   ├── controller/                     # 控制器层
│   ├── service/                        # 服务层
│   ├── config/                         # 配置类
│   └── interceptor/                    # 拦截器
├── src/main/resources/
│   ├── static/                         # 静态资源
│   │   ├── css/                        # 样式文件
│   │   ├── js/                         # JavaScript文件
│   │   └── images/                     # 图片资源
│   ├── templates/                      # 模板文件
│   └── application.yml                 # 配置文件
├── pom.xml                           # Maven配置
└── README.md                         # 模块说明
```

## 核心组件

### Web配置
Web模块配置，负责：
- Web MVC配置
- 静态资源配置
- 模板引擎配置
- 拦截器配置

### 控制器层
处理HTTP请求：
- REST API控制器
- 页面控制器
- 文件上传控制器
- 错误处理控制器

### 服务层
业务逻辑处理：
- Web服务接口
- 数据处理服务
- 文件处理服务

## 依赖关系

### 内部依赖
- 无内部模块依赖（基础模块）

### 外部依赖
- `spring-boot-starter-web`: Spring Web MVC
- `spring-boot-starter-thymeleaf`: Thymeleaf模板引擎（可选）

## 使用方式

### 在其他模块中使用
```xml
<dependency>
    <groupId>com.wwj.code</groupId>
    <artifactId>spring-ai-code-web</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 配置扫描
```java
@ComponentScan(basePackages = {
    "com.wwj.code.web.*"    // 扫描web模块的所有包
})
```

## 开发计划

### 第一阶段：基础架构
- [ ] 创建基础Web配置
- [ ] 设置静态资源目录
- [ ] 配置模板引擎
- [ ] 创建基础控制器

### 第二阶段：MCP管理界面
- [ ] MCP服务器状态页面
- [ ] 工具管理界面
- [ ] 资源管理界面
- [ ] 配置管理界面

### 第三阶段：高级功能
- [ ] 实时监控界面
- [ ] 日志查看界面
- [ ] 性能监控界面
- [ ] 用户管理界面

## 配置说明

### Web配置
```yaml
spring:
  web:
    resources:
      static-locations: classpath:/static/
      cache:
        period: 3600
  thymeleaf:
    cache: false
    prefix: classpath:/templates/
    suffix: .html
    encoding: UTF-8
    mode: HTML
```

### 服务器配置
```yaml
server:
  port: 8080
  servlet:
    context-path: /
  compression:
    enabled: true
    mime-types: text/html,text/xml,text/plain,text/css,text/javascript,application/javascript
```

## 开发指南

### 添加新的控制器
1. 在`controller`包下创建控制器类
2. 使用`@Controller`或`@RestController`注解
3. 定义请求映射方法
4. 添加参数验证和错误处理

### 添加新的服务
1. 在`service`包下创建服务接口
2. 在`service/impl`包下创建服务实现
3. 使用`@Service`注解注册服务
4. 添加业务逻辑

### 添加静态资源
1. 在`src/main/resources/static`目录下添加资源
2. 按类型组织资源（css、js、images等）
3. 在模板中引用资源

### 添加模板页面
1. 在`src/main/resources/templates`目录下创建模板
2. 使用Thymeleaf语法编写模板
3. 在控制器中返回模板名称

## 注意事项

1. **模块独立性**: 该模块应该独立于其他业务模块
2. **前端技术**: 选择合适的frontend技术栈
3. **性能优化**: 考虑静态资源缓存和压缩
4. **安全性**: 实现适当的访问控制和认证
5. **响应式设计**: 支持不同设备的访问

## 版本信息

- **当前版本**: 1.0.0
- **Java版本**: 17
- **Spring Boot版本**: 3.4.1
- **开发状态**: 初始阶段

## 相关文档

- [项目整体说明](../README.md)
- [技术架构文档](../docs/architecture/技术架构.md)
- [文档中心](../docs/README.md)

## 模块信息

- 名称: spring-ai-code-web
- 版本: 1.0.0
- Java: 17
- Spring Boot: 3.4.1
- 关键依赖: spring-boot-starter-web, thymeleaf(可选)
- 职责: Web界面与视图层支撑（初始阶段）

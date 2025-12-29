# OAuth2混合认证架构设计

## 架构概述

本文档描述了Spring AI Code项目中OAuth2混合认证架构的设计，该架构结合了Spring Security OAuth2授权服务器的完整性和MCP Server Spec的GitLab OAuth2代理模式的灵活性。

## 1. 架构设计原则

### 1.1 设计目标

- **完整性**: 支持标准OAuth2授权码流程
- **灵活性**: 支持多种OAuth2提供者（GitLab、GitHub等）
- **安全性**: 遵循OAuth2安全最佳实践
- **可扩展性**: 易于添加新的OAuth2提供者
- **兼容性**: 与现有MCP架构完美集成

### 1.2 核心组件

```
┌─────────────────────────────────────────────────────────────┐
│                    OAuth2混合认证架构                        │
├─────────────────────────────────────────────────────────────┤
│  ┌─────────────────┐    ┌─────────────────┐                 │
│  │   Spring Security │    │   MCP OAuth2    │                 │
│  │   OAuth2授权服务器 │    │   代理服务器     │                 │
│  └─────────────────┘    └─────────────────┘                 │
│           │                       │                        │
│           └───────────┬─────────────┘                        │
│                       │                                      │
│  ┌─────────────────┐  │  ┌─────────────────┐                 │
│  │   GitLab OAuth2  │  │  │   GitHub OAuth2  │                 │
│  │   提供者         │  │  │   提供者         │                 │
│  └─────────────────┘  │  └─────────────────┘                 │
│                       │                                      │
│  ┌─────────────────┐  │  ┌─────────────────┐                 │
│  │   OAuth2客户端   │  │  │   MCP客户端      │                 │
│  │   管理          │  │  │   管理          │                 │
│  └─────────────────┘  │  └─────────────────┘                 │
└─────────────────────────────────────────────────────────────┘
```

## 2. 架构层次设计

### 2.1 表示层（Web Layer）

```java
@RestController
@RequestMapping("/api/v1.0/oauth2")
public class OAuth2Controller {
    
    @GetMapping("/authorize")
    public ResponseEntity<String> authorize(@RequestParam String provider) {
        // 处理OAuth2授权请求
    }
    
    @PostMapping("/callback/{provider}")
    public ResponseEntity<OAuth2TokenResponse> callback(
        @PathVariable String provider,
        @RequestParam String code,
        @RequestParam String state) {
        // 处理OAuth2回调
    }
}

@RestController
@RequestMapping("/api/v1.0/gitlab")
public class GitLabController {
    
    @GetMapping("/user")
    public ResponseEntity<GitLabUserInfo> getUserProfile() {
        // 获取GitLab用户信息
    }
    
    @GetMapping("/projects")
    public ResponseEntity<List<GitLabProject>> getUserProjects() {
        // 获取用户项目列表
    }
}
```

### 2.2 服务层（Service Layer）

```java
@Service
public class OAuth2Service {
    
    public String generateAuthorizationUrl(String provider, String clientId, String redirectUri) {
        // 生成授权URL
    }
    
    public OAuth2TokenResponse exchangeCodeForToken(String provider, String code, String redirectUri) {
        // 交换授权码为令牌
    }
    
    public boolean validateToken(String token) {
        // 验证令牌有效性
    }
}

@Service
public class GitLabOAuth2Provider implements OAuth2Provider {
    
    @Override
    public String getProviderName() {
        return "gitlab";
    }
    
    @Override
    public String generateAuthorizationUrl(OAuth2Request request) {
        // 生成GitLab授权URL
    }
    
    @Override
    public OAuth2TokenResponse exchangeCodeForToken(String code, String redirectUri) {
        // 与GitLab交换令牌
    }
}
```

### 2.3 数据访问层（Repository Layer）

```java
@Repository
public class OAuth2Repository {
    
    public void saveClient(OAuth2Client client) {
        // 保存OAuth2客户端信息
    }
    
    public OAuth2Client findClientById(String clientId) {
        // 根据ID查找客户端
    }
    
    public void saveToken(OAuth2Token token) {
        // 保存OAuth2令牌
    }
    
    public OAuth2Token findTokenByValue(String tokenValue) {
        // 根据令牌值查找令牌
    }
}
```

## 3. 认证流程设计

### 3.1 标准OAuth2授权码流程

```mermaid
sequenceDiagram
    participant Client as MCP客户端
    participant AuthServer as OAuth2授权服务器
    participant Provider as GitLab提供者
    participant ResourceServer as 资源服务器

    Client->>AuthServer: 1. 请求授权
    AuthServer->>Provider: 2. 重定向到GitLab
    Provider->>Client: 3. 用户授权
    Provider->>AuthServer: 4. 返回授权码
    AuthServer->>Provider: 5. 交换令牌
    Provider->>AuthServer: 6. 返回访问令牌
    AuthServer->>Client: 7. 返回MCP令牌
    Client->>ResourceServer: 8. 使用令牌访问资源
```

### 3.2 混合认证流程

```mermaid
sequenceDiagram
    participant Client as MCP客户端
    participant SpringAuth as Spring Security OAuth2
    participant MCPProxy as MCP OAuth2代理
    participant GitLab as GitLab OAuth2

    Client->>SpringAuth: 1. 请求授权
    SpringAuth->>MCPProxy: 2. 委托给MCP代理
    MCPProxy->>GitLab: 3. 重定向到GitLab
    GitLab->>Client: 4. 用户授权
    GitLab->>MCPProxy: 5. 返回授权码
    MCPProxy->>GitLab: 6. 交换令牌
    GitLab->>MCPProxy: 7. 返回GitLab令牌
    MCPProxy->>SpringAuth: 8. 生成MCP令牌
    SpringAuth->>Client: 9. 返回MCP令牌
```

## 4. 配置管理设计

### 4.1 Spring Security OAuth2配置

```java
@Configuration
@EnableWebSecurity
@EnableOAuth2AuthorizationServer
public class OAuth2SecurityConfig {

    @Bean
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/oauth2/**").permitAll()
                .requestMatchers("/api/v1.0/mcp/**").authenticated()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(resource -> resource.jwt(Customizer.withDefaults()))
            .csrf(CsrfConfigurer::disable)
            .cors(Customizer.withDefaults())
            .build();
    }

    @Bean
    public RegisteredClientRepository registeredClientRepository() {
        RegisteredClient gitlabClient = RegisteredClient.withId("gitlab-client")
            .clientId("gitlab-client")
            .clientSecret("{noop}secret")
            .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
            .redirectUri("http://localhost:8080/oauth2/callback/gitlab")
            .scope("read_user")
            .scope("read_api")
            .build();

        return new InMemoryRegisteredClientRepository(gitlabClient);
    }
}
```

### 4.2 MCP OAuth2代理配置

```java
@Configuration
@EnableConfigurationProperties(GitLabOAuth2Properties.class)
public class GitLabOAuth2Config {

    @Bean
    public GitLabOAuth2Provider gitLabOAuth2Provider(GitLabOAuth2Properties properties) {
        return new GitLabOAuth2Provider(properties);
    }

    @Bean
    public OAuth2ProviderRegistry oAuth2ProviderRegistry(List<OAuth2Provider> providers) {
        return new OAuth2ProviderRegistry(providers);
    }
}
```

### 4.3 应用配置

```yaml
spring:
  security:
    oauth2:
      authorization-server:
        client:
          gitlab-client:
            registration:
              client-id: ${GITLAB_CLIENT_ID}
              client-secret: ${GITLAB_CLIENT_SECRET}
              client-authentication-methods: client_secret_basic
              authorization-grant-types: authorization_code,client_credentials
              redirect-uris: ${GITLAB_REDIRECT_URI}
              scopes: read_user,read_api

gitlab:
  oauth2:
    server-url: ${GITLAB_SERVER_URL:https://gitlab.com}
    client-id: ${GITLAB_CLIENT_ID}
    client-secret: ${GITLAB_CLIENT_SECRET}
    redirect-uri: ${GITLAB_REDIRECT_URI}
    scope: read_user,read_api
    auth-url: /oauth/authorize
    token-url: /oauth/token
    user-api-url: /api/v4/user
    projects-api-url: /api/v4/projects

mcp:
  oauth2:
    token-expiration: 3600
    refresh-token-expiration: 7200
    enable-token-refresh: true
```

## 5. 安全设计

### 5.1 令牌安全

- **JWT令牌**: 使用JWT格式的访问令牌
- **令牌加密**: 敏感信息使用AES加密
- **令牌过期**: 设置合理的令牌过期时间
- **刷新令牌**: 支持令牌自动刷新

### 5.2 通信安全

- **HTTPS**: 所有OAuth2通信使用HTTPS
- **状态参数**: 使用随机状态参数防止CSRF攻击
- **PKCE**: 支持PKCE扩展增强安全性

### 5.3 存储安全

- **令牌存储**: 令牌使用加密存储
- **客户端凭据**: 客户端密钥使用安全存储
- **会话管理**: 安全的会话管理机制

## 6. 监控和日志

### 6.1 认证监控

- **认证成功率**: 监控OAuth2认证成功率
- **令牌使用**: 监控令牌使用情况
- **异常检测**: 检测异常认证行为

### 6.2 审计日志

- **认证事件**: 记录所有认证相关事件
- **令牌操作**: 记录令牌的创建、使用、撤销
- **安全事件**: 记录安全相关事件

## 7. 扩展性设计

### 7.1 多提供者支持

```java
public interface OAuth2Provider {
    String getProviderName();
    String generateAuthorizationUrl(OAuth2Request request);
    OAuth2TokenResponse exchangeCodeForToken(String code, String redirectUri);
    UserInfo getUserInfo(String accessToken);
}

@Component
public class OAuth2ProviderRegistry {
    private final Map<String, OAuth2Provider> providers;
    
    public OAuth2Provider getProvider(String name) {
        return providers.get(name);
    }
    
    public void registerProvider(OAuth2Provider provider) {
        providers.put(provider.getProviderName(), provider);
    }
}
```

### 7.2 插件化架构

- **提供者插件**: 支持动态加载OAuth2提供者
- **认证策略插件**: 支持自定义认证策略
- **令牌处理插件**: 支持自定义令牌处理逻辑

## 8. 部署架构

### 8.1 单机部署

```
┌─────────────────────────────────────┐
│           Spring Boot应用            │
├─────────────────────────────────────┤
│  ┌─────────────┐  ┌─────────────┐   │
│  │ OAuth2授权   │  │ MCP OAuth2  │   │
│  │   服务器     │  │   代理      │   │
│  └─────────────┘  └─────────────┘   │
│  ┌─────────────┐  ┌─────────────┐   │
│  │ GitLab集成   │  │ 令牌管理    │   │
│  └─────────────┘  └─────────────┘   │
└─────────────────────────────────────┘
```

### 8.2 微服务部署

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│ OAuth2授权   │    │ MCP OAuth2  │    │ GitLab集成   │
│   服务      │    │   代理服务   │    │   服务      │
└─────────────┘    └─────────────┘    └─────────────┘
       │                   │                   │
       └───────────────────┼───────────────────┘
                           │
                   ┌─────────────┐
                   │   API网关    │
                   └─────────────┘
```

## 9. 总结

OAuth2混合认证架构通过结合Spring Security OAuth2授权服务器和MCP OAuth2代理模式，实现了：

- **完整的OAuth2支持**: 支持标准OAuth2授权码流程
- **灵活的提供者集成**: 支持多种OAuth2提供者
- **安全的令牌管理**: 安全的令牌生成、存储和验证
- **可扩展的架构**: 支持插件化和微服务部署
- **完善的监控**: 全面的认证监控和审计日志

该架构为Spring AI Code项目提供了强大而灵活的OAuth2认证能力，支持与GitLab等外部服务的深度集成。


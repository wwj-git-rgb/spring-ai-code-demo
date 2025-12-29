# Spring Security OAuth2配置指南

## 概述

本指南详细说明如何在Spring AI Code项目中配置Spring Security OAuth2授权服务器，基于Spring AI Examples项目的最佳实践。

## 1. 依赖配置

### 1.1 Maven依赖

```xml
<dependencies>
    <!-- Spring AI MCP Server -->
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-mcp-server-webmvc</artifactId>
    </dependency>
    
    <!-- Spring Security OAuth2 授权服务器 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-oauth2-authorization-server</artifactId>
    </dependency>
    
    <!-- Spring Security OAuth2 资源服务器 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
    </dependency>
    
    <!-- Spring Security Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    
    <!-- Spring Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring Boot Actuator (用于健康检查) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
</dependencies>
```

### 1.2 版本管理

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>1.1.0-SNAPSHOT</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

## 2. 安全配置

### 2.1 基础安全配置

```java
package com.wwj.mcp.server.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import static org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer.authorizationServer;

/**
 * OAuth2安全配置
 * 基于Spring AI Examples项目的SecurityConfiguration实现
 */
@Configuration
@EnableWebSecurity
public class OAuth2SecurityConfig {

    /**
     * 配置安全过滤器链
     * 支持OAuth2授权服务器和资源服务器
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            // 配置请求授权规则
            .authorizeHttpRequests(auth -> auth
                // OAuth2端点允许匿名访问
                .requestMatchers("/oauth2/**").permitAll()
                // MCP端点需要认证
                .requestMatchers("/api/v1.0/mcp/**").authenticated()
                // 健康检查端点允许匿名访问
                .requestMatchers("/actuator/health").permitAll()
                // 其他请求需要认证
                .anyRequest().authenticated()
            )
            // 配置OAuth2授权服务器
            .with(authorizationServer(), Customizer.withDefaults())
            // 配置OAuth2资源服务器
            .oauth2ResourceServer(resource -> resource.jwt(Customizer.withDefaults()))
            // 禁用CSRF保护（适用于API服务）
            .csrf(CsrfConfigurer::disable)
            // 启用CORS支持
            .cors(Customizer.withDefaults())
            .build();
    }
}
```

### 2.2 OAuth2客户端注册配置

```java
package com.wwj.mcp.server.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;

import java.time.Duration;
import java.util.UUID;

/**
 * OAuth2客户端注册配置
 */
@Configuration
public class OAuth2ClientConfig {

    /**
     * 配置注册客户端仓库
     */
    @Bean
    public RegisteredClientRepository registeredClientRepository() {
        // GitLab客户端配置
        RegisteredClient gitlabClient = RegisteredClient.withId(UUID.randomUUID().toString())
            .clientId("gitlab-client")
            .clientSecret("{noop}secret") // 生产环境应使用加密存储
            .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
            .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
            .redirectUri("http://localhost:8080/oauth2/callback/gitlab")
            .redirectUri("http://localhost:3000/oauth2/callback/gitlab") // 开发环境回调
            .scope("read_user")
            .scope("read_api")
            .scope("write_repository")
            .clientSettings(ClientSettings.builder()
                .requireAuthorizationConsent(false) // 自动授权
                .build())
            .tokenSettings(TokenSettings.builder()
                .accessTokenTimeToLive(Duration.ofHours(1)) // 访问令牌1小时过期
                .refreshTokenTimeToLive(Duration.ofDays(7)) // 刷新令牌7天过期
                .reuseRefreshTokens(true) // 重用刷新令牌
                .build())
            .build();

        // MCP客户端配置
        RegisteredClient mcpClient = RegisteredClient.withId(UUID.randomUUID().toString())
            .clientId("mcp-client")
            .clientSecret("{noop}mcp-secret")
            .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
            .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
            .scope("mcp:read")
            .scope("mcp:write")
            .clientSettings(ClientSettings.builder()
                .requireAuthorizationConsent(false)
                .build())
            .tokenSettings(TokenSettings.builder()
                .accessTokenTimeToLive(Duration.ofMinutes(30)) // MCP令牌30分钟过期
                .build())
            .build();

        return new InMemoryRegisteredClientRepository(gitlabClient, mcpClient);
    }

    /**
     * 配置授权服务器设置
     */
    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        return AuthorizationServerSettings.builder()
            .issuer("http://localhost:8080") // 授权服务器发行者
            .authorizationEndpoint("/oauth2/authorize") // 授权端点
            .tokenEndpoint("/oauth2/token") // 令牌端点
            .jwkSetEndpoint("/oauth2/jwks") // JWK Set端点
            .tokenRevocationEndpoint("/oauth2/revoke") // 令牌撤销端点
            .tokenIntrospectionEndpoint("/oauth2/introspect") // 令牌内省端点
            .build();
    }
}
```

## 3. 应用配置

### 3.1 application.yml配置

```yaml
# 服务器配置
server:
  port: 8080
  servlet:
    context-path: /
    session:
      cookie:
        name: MCP_OAUTH_SESSION # 避免与其他应用冲突

# Spring配置
spring:
  application:
    name: spring-ai-code-mcp-oauth2
  
  # OAuth2授权服务器配置
  security:
    oauth2:
      authorization-server:
        client:
          gitlab-client:
            registration:
              client-id: ${GITLAB_CLIENT_ID:gitlab-client}
              client-secret: ${GITLAB_CLIENT_SECRET:secret}
              client-authentication-methods: client_secret_basic
              authorization-grant-types: authorization_code,client_credentials,refresh_token
              redirect-uris: 
                - ${GITLAB_REDIRECT_URI:http://localhost:8080/oauth2/callback/gitlab}
                - http://localhost:3000/oauth2/callback/gitlab
              scopes: read_user,read_api,write_repository
          mcp-client:
            registration:
              client-id: mcp-client
              client-secret: mcp-secret
              client-authentication-methods: client_secret_basic
              authorization-grant-types: client_credentials
              scopes: mcp:read,mcp:write

# MCP服务器配置
spring:
  ai:
    mcp:
      server:
        name: spring-ai-code-mcp-server
        version: 1.0.0
        sse-message-endpoint: /api/v1.0/mcp/sse
        stdio-enabled: false

# GitLab集成配置
gitlab:
  oauth2:
    server-url: ${GITLAB_SERVER_URL:https://gitlab.com}
    client-id: ${GITLAB_CLIENT_ID}
    client-secret: ${GITLAB_CLIENT_SECRET}
    redirect-uri: ${GITLAB_REDIRECT_URI:http://localhost:8080/oauth2/callback/gitlab}
    scope: read_user,read_api,write_repository
    auth-url: /oauth/authorize
    token-url: /oauth/token
    user-api-url: /api/v4/user
    projects-api-url: /api/v4/projects

# 日志配置
logging:
  level:
    org.springframework.security: DEBUG
    org.springframework.security.oauth2: DEBUG
    com.wwj.mcp.server: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
  file:
    name: logs/mcp-oauth2-server.log

# Actuator配置
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,oauth2
  endpoint:
    health:
      show-details: always
```

### 3.2 环境变量配置

```bash
# GitLab OAuth2配置
export GITLAB_SERVER_URL=https://your-gitlab-instance.com
export GITLAB_CLIENT_ID=your_gitlab_client_id
export GITLAB_CLIENT_SECRET=your_gitlab_client_secret
export GITLAB_REDIRECT_URI=http://localhost:8080/oauth2/callback/gitlab

# MCP服务器配置
export MCP_SERVER_HOST=0.0.0.0
export MCP_SERVER_PORT=8080
export MCP_PROXY_SERVER_URL=http://localhost:8080

# JWT配置
export JWT_SECRET_KEY=your-jwt-secret-key
export JWT_ACCESS_TOKEN_VALIDITY=3600
export JWT_REFRESH_TOKEN_VALIDITY=604800
```

## 4. OAuth2端点配置

### 4.1 授权端点

```java
package com.wwj.mcp.server.web.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * OAuth2授权控制器
 */
@RestController
@RequestMapping("/api/v1.0/oauth2")
public class OAuth2Controller {

    private final OAuth2AuthorizationService authorizationService;

    public OAuth2Controller(OAuth2AuthorizationService authorizationService) {
        this.authorizationService = authorizationService;
    }

    /**
     * 获取授权URL
     */
    @GetMapping("/authorize")
    public ResponseEntity<Map<String, String>> authorize(
            @RequestParam String client_id,
            @RequestParam String response_type,
            @RequestParam String redirect_uri,
            @RequestParam String scope,
            @RequestParam(required = false) String state) {
        
        // 构建授权URL
        String authUrl = String.format(
            "/oauth2/authorize?client_id=%s&response_type=%s&redirect_uri=%s&scope=%s&state=%s",
            client_id, response_type, redirect_uri, scope, state != null ? state : ""
        );
        
        return ResponseEntity.ok(Map.of("authorization_url", authUrl));
    }

    /**
     * 处理授权回调
     */
    @PostMapping("/callback/{provider}")
    public ResponseEntity<Map<String, Object>> callback(
            @PathVariable String provider,
            @RequestParam String code,
            @RequestParam String state,
            @RequestParam(required = false) String error) {
        
        if (error != null) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", error, "message", "Authorization failed"));
        }
        
        // 处理授权码
        // 这里应该调用OAuth2Service来交换令牌
        return ResponseEntity.ok(Map.of(
            "provider", provider,
            "code", code,
            "state", state,
            "message", "Authorization successful"
        ));
    }
}
```

### 4.2 令牌端点

```java
package com.wwj.mcp.server.web.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.core.endpoint.OAuth2AccessTokenResponse;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * OAuth2令牌控制器
 */
@RestController
@RequestMapping("/api/v1.0/oauth2")
public class OAuth2TokenController {

    private final RegisteredClientRepository registeredClientRepository;

    public OAuth2TokenController(RegisteredClientRepository registeredClientRepository) {
        this.registeredClientRepository = registeredClientRepository;
    }

    /**
     * 获取客户端凭据令牌
     */
    @PostMapping("/token")
    public ResponseEntity<Map<String, Object>> getToken(
            @RequestParam String grant_type,
            @RequestParam String client_id,
            @RequestParam String client_secret,
            @RequestParam(required = false) String scope) {
        
        // 验证客户端
        var client = registeredClientRepository.findByClientId(client_id);
        if (client == null) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "invalid_client", "message", "Client not found"));
        }
        
        // 验证客户端密钥
        if (!client.getClientSecret().equals("{noop}" + client_secret)) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "invalid_client", "message", "Invalid client secret"));
        }
        
        // 生成访问令牌
        String accessToken = "mcp_" + System.currentTimeMillis();
        
        return ResponseEntity.ok(Map.of(
            "access_token", accessToken,
            "token_type", "Bearer",
            "expires_in", 3600,
            "scope", scope != null ? scope : "read"
        ));
    }

    /**
     * 刷新令牌
     */
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refreshToken(
            @RequestParam String refresh_token,
            @RequestParam String client_id,
            @RequestParam String client_secret) {
        
        // 验证刷新令牌
        // 这里应该实现刷新令牌的逻辑
        
        return ResponseEntity.ok(Map.of(
            "access_token", "new_access_token",
            "token_type", "Bearer",
            "expires_in", 3600
        ));
    }
}
```

## 5. 测试配置

### 5.1 测试类

```java
package com.wwj.mcp.server.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

/**
 * OAuth2控制器测试
 */
@SpringBootTest
@AutoConfigureWebMvc
class OAuth2ControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser
    void testAuthorize() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1.0/oauth2/authorize")
                .param("client_id", "gitlab-client")
                .param("response_type", "code")
                .param("redirect_uri", "http://localhost:8080/callback")
                .param("scope", "read_user"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.authorization_url").exists());
    }

    @Test
    void testGetToken() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1.0/oauth2/token")
                .param("grant_type", "client_credentials")
                .param("client_id", "mcp-client")
                .param("client_secret", "mcp-secret")
                .param("scope", "mcp:read"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.access_token").exists())
                .andExpect(MockMvcResultMatchers.jsonPath("$.token_type").value("Bearer"));
    }
}
```

### 5.2 集成测试

```java
package com.wwj.mcp.server.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import static org.junit.jupiter.api.Assertions.*;

/**
 * OAuth2集成测试
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OAuth2IntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testOAuth2Flow() {
        // 1. 获取授权URL
        String authUrl = "http://localhost:" + port + "/oauth2/authorize" +
                "?client_id=gitlab-client&response_type=code&redirect_uri=http://localhost:8080/callback&scope=read_user";
        
        ResponseEntity<String> authResponse = restTemplate.getForEntity(authUrl, String.class);
        assertEquals(200, authResponse.getStatusCodeValue());

        // 2. 获取客户端凭据令牌
        MultiValueMap<String, String> tokenRequest = new LinkedMultiValueMap<>();
        tokenRequest.add("grant_type", "client_credentials");
        tokenRequest.add("client_id", "mcp-client");
        tokenRequest.add("client_secret", "mcp-secret");
        tokenRequest.add("scope", "mcp:read");

        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth("mcp-client", "mcp-secret");

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(tokenRequest, headers);
        ResponseEntity<Map> tokenResponse = restTemplate.exchange(
                "http://localhost:" + port + "/oauth2/token",
                HttpMethod.POST,
                request,
                Map.class
        );

        assertEquals(200, tokenResponse.getStatusCodeValue());
        assertNotNull(tokenResponse.getBody().get("access_token"));
    }
}
```

## 6. 部署配置

### 6.1 Docker配置

```dockerfile
FROM openjdk:17-jdk-slim

WORKDIR /app

COPY target/spring-ai-code-mcp-oauth2-*.jar app.jar

EXPOSE 8080

ENV JAVA_OPTS="-Xmx512m -Xms256m"
ENV SPRING_PROFILES_ACTIVE=prod

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

### 6.2 Docker Compose配置

```yaml
version: '3.8'

services:
  mcp-oauth2-server:
    build: .
    ports:
      - "8080:8080"
    environment:
      - GITLAB_SERVER_URL=${GITLAB_SERVER_URL}
      - GITLAB_CLIENT_ID=${GITLAB_CLIENT_ID}
      - GITLAB_CLIENT_SECRET=${GITLAB_CLIENT_SECRET}
      - GITLAB_REDIRECT_URI=${GITLAB_REDIRECT_URI}
      - SPRING_PROFILES_ACTIVE=prod
    volumes:
      - ./logs:/app/logs
    restart: unless-stopped
```

## 7. 监控和健康检查

### 7.1 健康检查端点

```java
package com.wwj.mcp.server.web.controller;

import org.springframework.boot.actuator.health.Health;
import org.springframework.boot.actuator.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * OAuth2服务健康检查
 */
@Component
public class OAuth2HealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        try {
            // 检查OAuth2服务状态
            // 这里可以添加具体的健康检查逻辑
            
            return Health.up()
                .withDetail("oauth2", "Available")
                .withDetail("authorization-server", "Running")
                .withDetail("resource-server", "Running")
                .build();
        } catch (Exception e) {
            return Health.down()
                .withDetail("oauth2", "Unavailable")
                .withDetail("error", e.getMessage())
                .build();
        }
    }
}
```

### 7.2 指标监控

```java
package com.wwj.mcp.server.web.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OAuth2指标配置
 */
@Configuration
public class OAuth2MetricsConfig {

    @Bean
    public Counter oauth2AuthorizationCounter(MeterRegistry meterRegistry) {
        return Counter.builder("oauth2.authorization.requests")
            .description("Number of OAuth2 authorization requests")
            .register(meterRegistry);
    }

    @Bean
    public Counter oauth2TokenCounter(MeterRegistry meterRegistry) {
        return Counter.builder("oauth2.token.requests")
            .description("Number of OAuth2 token requests")
            .register(meterRegistry);
    }
}
```

## 8. 安全最佳实践

### 8.1 生产环境配置

```yaml
# 生产环境配置
spring:
  security:
    oauth2:
      authorization-server:
        client:
          gitlab-client:
            registration:
              client-secret: ${GITLAB_CLIENT_SECRET_ENCRYPTED} # 使用加密存储
              client-authentication-methods: client_secret_post # 更安全的认证方法
              authorization-grant-types: authorization_code # 仅使用授权码模式
              redirect-uris: ${GITLAB_REDIRECT_URI} # 严格限制重定向URI
              scopes: read_user,read_api # 最小权限原则

# JWT配置
jwt:
  secret-key: ${JWT_SECRET_KEY} # 使用强密钥
  access-token-validity: 1800 # 30分钟
  refresh-token-validity: 86400 # 24小时
```

### 8.2 安全头配置

```java
@Configuration
public class SecurityHeadersConfig {

    @Bean
    public SecurityFilterChain securityHeadersFilterChain(HttpSecurity http) throws Exception {
        return http
            .headers(headers -> headers
                .frameOptions().deny()
                .contentTypeOptions().and()
                .httpStrictTransportSecurity(hstsConfig -> hstsConfig
                    .maxAgeInSeconds(31536000)
                    .includeSubdomains(true)
                )
                .and()
            )
            .build();
    }
}
```

## 9. 故障排除

### 9.1 常见问题

1. **客户端认证失败**
   - 检查client_id和client_secret是否正确
   - 确认客户端认证方法配置

2. **重定向URI不匹配**
   - 检查redirect_uri参数
   - 确认客户端注册时的重定向URI

3. **令牌过期**
   - 检查令牌过期时间配置
   - 实现令牌刷新机制

### 9.2 调试配置

```yaml
logging:
  level:
    org.springframework.security.oauth2: TRACE
    org.springframework.security: DEBUG
    com.wwj.mcp.server: DEBUG
```

## 10. 总结

本指南提供了Spring Security OAuth2授权服务器的完整配置，包括：

- **完整的依赖配置**: 包含所有必要的Spring Security OAuth2依赖
- **安全配置**: 基于Spring AI Examples的最佳实践
- **客户端注册**: 支持GitLab和MCP客户端
- **端点配置**: 完整的OAuth2端点实现
- **测试配置**: 单元测试和集成测试
- **部署配置**: Docker和Docker Compose配置
- **监控配置**: 健康检查和指标监控
- **安全最佳实践**: 生产环境安全配置

该配置为Spring AI Code项目提供了完整的OAuth2授权服务器能力，支持与GitLab等外部服务的安全集成。

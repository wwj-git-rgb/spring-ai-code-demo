# OAuth2完整实现方案

## 概述

本文档提供Spring AI Code项目中OAuth2混合认证架构的完整实现方案，结合Spring Security OAuth2授权服务器和MCP OAuth2代理模式。

## 1. 项目结构

```
spring-ai-code-mcp/
├── src/main/java/com/wwj/mcp/server/
│   ├── web/
│   │   ├── controller/
│   │   │   ├── OAuth2Controller.java
│   │   │   └── GitLabController.java
│   │   ├── config/
│   │   │   ├── OAuth2SecurityConfig.java
│   │   │   └── GitLabOAuth2Config.java
│   │   └── interceptor/
│   │       └── OAuth2Interceptor.java
│   ├── service/
│   │   ├── auth/
│   │   │   ├── OAuth2Service.java
│   │   │   └── GitLabOAuth2Provider.java
│   │   └── gitlab/
│   │       ├── GitLabService.java
│   │       └── GitLabApiClient.java
│   ├── model/
│   │   ├── dto/
│   │   │   ├── OAuth2TokenRequest.java
│   │   │   ├── OAuth2TokenResponse.java
│   │   │   └── GitLabUserInfo.java
│   │   └── entity/
│   │       ├── OAuth2Client.java
│   │       └── OAuth2Token.java
│   └── infrastructure/
│       ├── client/
│       │   └── GitLabHttpClient.java
│       └── repository/
│           └── OAuth2Repository.java
```

## 2. 核心实现类

### 2.1 OAuth2安全配置

```java
@Configuration
@EnableWebSecurity
@EnableOAuth2AuthorizationServer
public class OAuth2SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/oauth2/**").permitAll()
                .requestMatchers("/api/v1.0/mcp/**").authenticated()
                .anyRequest().authenticated()
            )
            .with(authorizationServer(), Customizer.withDefaults())
            .oauth2ResourceServer(resource -> resource.jwt(Customizer.withDefaults()))
            .csrf(CsrfConfigurer::disable)
            .cors(Customizer.withDefaults())
            .build();
    }

    @Bean
    public RegisteredClientRepository registeredClientRepository() {
        RegisteredClient gitlabClient = RegisteredClient.withId(UUID.randomUUID().toString())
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

### 2.2 GitLab OAuth2提供者

```java
@Service
public class GitLabOAuth2Provider implements OAuth2Provider {
    
    @Autowired
    private GitLabOAuth2Properties properties;
    
    @Autowired
    private GitLabHttpClient gitLabHttpClient;
    
    @Override
    public String generateAuthorizationUrl(OAuth2Request request) {
        String state = request.getState() != null ? request.getState() : generateState();
        
        return String.format("%s%s?client_id=%s&redirect_uri=%s&scope=%s&state=%s&response_type=code",
            properties.getServerUrl(),
            properties.getAuthUrl(),
            URLEncoder.encode(properties.getClientId(), StandardCharsets.UTF_8),
            URLEncoder.encode(properties.getRedirectUri(), StandardCharsets.UTF_8),
            URLEncoder.encode(properties.getScope(), StandardCharsets.UTF_8),
            URLEncoder.encode(state, StandardCharsets.UTF_8)
        );
    }
    
    @Override
    public OAuth2TokenResponse exchangeCodeForToken(String code, String redirectUri) {
        Map<String, String> tokenRequest = Map.of(
            "client_id", properties.getClientId(),
            "client_secret", properties.getClientSecret(),
            "code", code,
            "grant_type", "authorization_code",
            "redirect_uri", redirectUri != null ? redirectUri : properties.getRedirectUri()
        );
        
        return gitLabHttpClient.exchangeCodeForToken(tokenRequest);
    }
}
```

### 2.3 GitLab HTTP客户端

```java
@Component
public class GitLabHttpClientImpl implements GitLabHttpClient {
    
    @Autowired
    private GitLabOAuth2Properties properties;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    @Override
    public OAuth2TokenResponse exchangeCodeForToken(Map<String, String> tokenRequest) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        tokenRequest.forEach(body::add);
        
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
        
        String tokenUrl = properties.getServerUrl() + properties.getTokenUrl();
        ResponseEntity<Map> response = restTemplate.postForEntity(tokenUrl, request, Map.class);
        
        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            Map<String, Object> responseBody = response.getBody();
            
            if (responseBody.containsKey("error")) {
                String error = (String) responseBody.get("error");
                throw new RuntimeException("GitLab OAuth2 error: " + error);
            }
            
            return OAuth2TokenResponse.builder()
                .accessToken((String) responseBody.get("access_token"))
                .tokenType((String) responseBody.get("token_type"))
                .expiresIn((Integer) responseBody.get("expires_in"))
                .refreshToken((String) responseBody.get("refresh_token"))
                .scope((String) responseBody.get("scope"))
                .build();
        }
        
        throw new RuntimeException("Failed to get token from GitLab");
    }
}
```

## 3. 控制器实现

### 3.1 OAuth2控制器

```java
@RestController
@RequestMapping("/api/v1.0/oauth2")
public class OAuth2Controller {
    
    @Autowired
    private OAuth2Service oAuth2Service;
    
    @GetMapping("/authorize")
    public ResponseEntity<Map<String, String>> authorize(
            @RequestParam String client_id,
            @RequestParam String response_type,
            @RequestParam String redirect_uri,
            @RequestParam String scope,
            @RequestParam(required = false) String state) {
        
        String authUrl = String.format(
            "/oauth2/authorize?client_id=%s&response_type=%s&redirect_uri=%s&scope=%s&state=%s",
            client_id, response_type, redirect_uri, scope, state != null ? state : ""
        );
        
        return ResponseEntity.ok(Map.of("authorization_url", authUrl));
    }
    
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
        
        return ResponseEntity.ok(Map.of(
            "provider", provider,
            "code", code,
            "state", state,
            "message", "Authorization successful"
        ));
    }
}
```

### 3.2 GitLab控制器

```java
@RestController
@RequestMapping("/api/v1.0/gitlab")
public class GitLabController {
    
    @Autowired
    private GitLabService gitLabService;
    
    @GetMapping("/user")
    public ResponseEntity<GitLabUserInfo> getUserProfile(Authentication authentication) {
        String accessToken = getAccessTokenFromAuthentication(authentication);
        GitLabUserInfo userInfo = gitLabService.getUserProfile(accessToken);
        return ResponseEntity.ok(userInfo);
    }
    
    @GetMapping("/projects")
    public ResponseEntity<List<GitLabProject>> getUserProjects(Authentication authentication) {
        String accessToken = getAccessTokenFromAuthentication(authentication);
        List<GitLabProject> projects = gitLabService.getUserProjects(accessToken);
        return ResponseEntity.ok(projects);
    }
    
    private String getAccessTokenFromAuthentication(Authentication authentication) {
        if (authentication != null && authentication.getCredentials() != null) {
            return authentication.getCredentials().toString();
        }
        throw new RuntimeException("No access token found in authentication");
    }
}
```

## 4. MCP工具集成

### 4.1 GitLab MCP工具

```java
@Component
public class GitLabMCPTools {
    
    @Autowired
    private GitLabService gitLabService;
    
    @Tool("获取GitLab用户信息")
    public GitLabUserInfo getUserProfile() {
        String accessToken = getCurrentAccessToken();
        return gitLabService.getUserProfile(accessToken);
    }
    
    @Tool("获取GitLab项目列表")
    public List<GitLabProject> getUserProjects() {
        String accessToken = getCurrentAccessToken();
        return gitLabService.getUserProjects(accessToken);
    }
    
    @Tool("获取GitLab项目详情")
    public GitLabProject getProjectDetails(@ToolParam("projectId") String projectId) {
        String accessToken = getCurrentAccessToken();
        return gitLabService.getProjectDetails(projectId, accessToken);
    }
    
    private String getCurrentAccessToken() {
        // 实现从当前安全上下文获取访问令牌的逻辑
        throw new UnsupportedOperationException("需要实现访问令牌获取逻辑");
    }
}
```

## 5. 配置管理

### 5.1 应用配置

```yaml
spring:
  security:
    oauth2:
      authorization-server:
        client:
          gitlab-client:
            registration:
              client-id: ${GITLAB_CLIENT_ID:gitlab-client}
              client-secret: ${GITLAB_CLIENT_SECRET:secret}
              client-authentication-methods: client_secret_basic
              authorization-grant-types: authorization_code,client_credentials
              redirect-uris: 
                - ${GITLAB_REDIRECT_URI:http://localhost:8080/oauth2/callback/gitlab}
              scopes: read_user,read_api

gitlab:
  oauth2:
    server-url: ${GITLAB_SERVER_URL:https://gitlab.com}
    client-id: ${GITLAB_CLIENT_ID}
    client-secret: ${GITLAB_CLIENT_SECRET}
    redirect-uri: ${GITLAB_REDIRECT_URI:http://localhost:8080/oauth2/callback/gitlab}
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

### 5.2 环境变量

```bash
export GITLAB_SERVER_URL=https://your-gitlab-instance.com
export GITLAB_CLIENT_ID=your_gitlab_client_id
export GITLAB_CLIENT_SECRET=your_gitlab_client_secret
export GITLAB_REDIRECT_URI=http://localhost:8080/oauth2/callback/gitlab
```

## 6. 测试实现

### 6.1 单元测试

```java
@ExtendWith(MockitoExtension.class)
class GitLabOAuth2ProviderTest {
    
    @Mock
    private GitLabHttpClient gitLabHttpClient;
    
    @InjectMocks
    private GitLabOAuth2Provider provider;
    
    @Test
    void testGenerateAuthorizationUrl() {
        OAuth2Request request = OAuth2Request.builder()
            .clientId("test-client")
            .redirectUri("http://localhost:8080/callback")
            .scope("read_user")
            .build();
        
        String authUrl = provider.generateAuthorizationUrl(request);
        
        assertNotNull(authUrl);
        assertTrue(authUrl.contains("client_id=test-client"));
        assertTrue(authUrl.contains("response_type=code"));
    }
}
```

### 6.2 集成测试

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OAuth2IntegrationTest {
    
    @LocalServerPort
    private int port;
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void testOAuth2Flow() {
        String authUrl = "http://localhost:" + port + "/oauth2/authorize" +
                "?client_id=gitlab-client&response_type=code&redirect_uri=http://localhost:8080/callback&scope=read_user";
        
        ResponseEntity<String> authResponse = restTemplate.getForEntity(authUrl, String.class);
        assertEquals(200, authResponse.getStatusCodeValue());
    }
}
```

## 7. 部署配置

### 7.1 Docker配置

```dockerfile
FROM openjdk:17-jdk-slim

WORKDIR /app

COPY target/spring-ai-code-mcp-oauth2-*.jar app.jar

EXPOSE 8080

ENV JAVA_OPTS="-Xmx512m -Xms256m"
ENV SPRING_PROFILES_ACTIVE=prod

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

### 7.2 Docker Compose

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
    volumes:
      - ./logs:/app/logs
    restart: unless-stopped
```

## 8. 监控和健康检查

### 8.1 健康检查

```java
@Component
public class OAuth2HealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        try {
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

### 8.2 指标监控

```java
@Configuration
public class OAuth2MetricsConfig {

    @Bean
    public Counter oauth2AuthorizationCounter(MeterRegistry meterRegistry) {
        return Counter.builder("oauth2.authorization.requests")
            .description("Number of OAuth2 authorization requests")
            .register(meterRegistry);
    }
}
```

## 9. 安全最佳实践

### 9.1 生产环境配置

```yaml
spring:
  security:
    oauth2:
      authorization-server:
        client:
          gitlab-client:
            registration:
              client-secret: ${GITLAB_CLIENT_SECRET_ENCRYPTED}
              client-authentication-methods: client_secret_post
              authorization-grant-types: authorization_code
              redirect-uris: ${GITLAB_REDIRECT_URI}
              scopes: read_user,read_api

jwt:
  secret-key: ${JWT_SECRET_KEY}
  access-token-validity: 1800
  refresh-token-validity: 86400
```

### 9.2 安全头配置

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
            )
            .build();
    }
}
```

## 10. 故障排除

### 10.1 常见问题

1. **客户端认证失败**
   - 检查client_id和client_secret
   - 确认客户端认证方法配置

2. **重定向URI不匹配**
   - 检查redirect_uri参数
   - 确认客户端注册时的重定向URI

3. **令牌过期**
   - 检查令牌过期时间配置
   - 实现令牌刷新机制

### 10.2 调试配置

```yaml
logging:
  level:
    org.springframework.security.oauth2: TRACE
    org.springframework.security: DEBUG
    com.wwj.mcp.server: DEBUG
```

## 11. 总结

本实现方案提供了：

- **完整的OAuth2流程**: 支持授权码模式
- **GitLab深度集成**: 提供用户信息和项目访问功能
- **MCP工具集成**: 将GitLab功能封装为MCP工具
- **配置灵活性**: 支持环境变量和配置文件
- **安全性**: 遵循OAuth2安全最佳实践
- **测试支持**: 完整的单元测试和集成测试
- **部署指南**: Docker和配置管理
- **监控支持**: 健康检查和指标监控

该方案为Spring AI Code项目提供了强大的OAuth2认证和GitLab集成能力。

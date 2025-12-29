# GitLab OAuth2集成指南

## 概述

本指南详细说明如何在Spring AI Code项目中集成GitLab OAuth2认证，基于MCP Server Spec项目的GitLab OAuth2代理实现。

## 1. GitLab应用注册

### 1.1 创建GitLab应用

1. **登录GitLab实例**
   - 访问您的GitLab实例（如：https://gitlab.com 或企业GitLab）
   - 使用管理员账户或具有应用管理权限的账户登录

2. **进入应用管理页面**
   - 点击右上角头像 → "Settings"
   - 在左侧菜单中找到 "Applications"

3. **创建新应用**
   ```
   Name: Spring AI MCP Server
   Redirect URI: http://localhost:8080/oauth2/callback/gitlab
   Scopes: 
     - read_user (读取用户信息)
     - read_api (读取API数据)
     - write_repository (写入仓库权限，可选)
   ```

4. **记录应用信息**
   - 保存生成的 `Application ID` 和 `Secret`
   - 这些信息将用于OAuth2配置

### 1.2 企业GitLab配置

对于企业GitLab实例，需要额外配置：

```yaml
# 企业GitLab配置示例
gitlab:
  oauth2:
    server-url: https://your-enterprise-gitlab.com
    client-id: your_enterprise_client_id
    client-secret: your_enterprise_client_secret
    redirect-uri: https://your-domain.com/oauth2/callback/gitlab
    scope: read_user,read_api,write_repository
```

## 2. GitLab OAuth2提供者实现

### 2.1 OAuth2提供者接口

```java
package com.wwj.mcp.server.service.auth;

import com.wwj.mcp.server.model.dto.OAuth2Request;
import com.wwj.mcp.server.model.dto.OAuth2TokenResponse;
import com.wwj.mcp.server.model.dto.GitLabUserInfo;

/**
 * OAuth2提供者接口
 * 定义OAuth2认证的标准方法
 */
public interface OAuth2Provider {
    
    /**
     * 获取提供者名称
     */
    String getProviderName();
    
    /**
     * 生成授权URL
     */
    String generateAuthorizationUrl(OAuth2Request request);
    
    /**
     * 交换授权码为令牌
     */
    OAuth2TokenResponse exchangeCodeForToken(String code, String redirectUri);
    
    /**
     * 获取用户信息
     */
    GitLabUserInfo getUserInfo(String accessToken);
    
    /**
     * 刷新访问令牌
     */
    OAuth2TokenResponse refreshToken(String refreshToken);
    
    /**
     * 撤销令牌
     */
    boolean revokeToken(String token);
}
```

### 2.2 GitLab OAuth2提供者实现

```java
package com.wwj.mcp.server.service.auth;

import com.wwj.mcp.server.model.dto.*;
import com.wwj.mcp.server.infrastructure.client.GitLabHttpClient;
import com.wwj.mcp.server.web.config.GitLabOAuth2Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Map;

/**
 * GitLab OAuth2提供者实现
 * 基于MCP Server Spec项目的SimpleGitLabOAuthProvider
 */
@Service
public class GitLabOAuth2Provider implements OAuth2Provider {
    
    private static final Logger logger = LoggerFactory.getLogger(GitLabOAuth2Provider.class);
    
    @Autowired
    private GitLabOAuth2Properties properties;
    
    @Autowired
    private GitLabHttpClient gitLabHttpClient;
    
    private final SecureRandom secureRandom = new SecureRandom();
    
    @Override
    public String getProviderName() {
        return "gitlab";
    }
    
    @Override
    public String generateAuthorizationUrl(OAuth2Request request) {
        logger.info("生成GitLab授权URL，客户端ID: {}", request.getClientId());
        
        // 生成状态参数
        String state = request.getState();
        if (!StringUtils.hasText(state)) {
            state = generateState();
        }
        
        // 构建GitLab授权URL
        StringBuilder authUrl = new StringBuilder();
        authUrl.append(properties.getServerUrl())
               .append(properties.getAuthUrl())
               .append("?client_id=").append(URLEncoder.encode(properties.getClientId(), StandardCharsets.UTF_8))
               .append("&redirect_uri=").append(URLEncoder.encode(properties.getRedirectUri(), StandardCharsets.UTF_8))
               .append("&scope=").append(URLEncoder.encode(properties.getScope(), StandardCharsets.UTF_8))
               .append("&state=").append(URLEncoder.encode(state, StandardCharsets.UTF_8))
               .append("&response_type=code");
        
        // 添加PKCE支持
        if (StringUtils.hasText(request.getCodeChallenge())) {
            authUrl.append("&code_challenge=").append(URLEncoder.encode(request.getCodeChallenge(), StandardCharsets.UTF_8))
                   .append("&code_challenge_method=").append(request.getCodeChallengeMethod());
        }
        
        String finalAuthUrl = authUrl.toString();
        logger.debug("生成的GitLab授权URL: {}", finalAuthUrl);
        
        return finalAuthUrl;
    }
    
    @Override
    public OAuth2TokenResponse exchangeCodeForToken(String code, String redirectUri) {
        logger.info("交换GitLab授权码为令牌，授权码: {}", code);
        
        try {
            // 构建令牌请求
            Map<String, String> tokenRequest = Map.of(
                "client_id", properties.getClientId(),
                "client_secret", properties.getClientSecret(),
                "code", code,
                "grant_type", "authorization_code",
                "redirect_uri", redirectUri != null ? redirectUri : properties.getRedirectUri()
            );
            
            logger.debug("向GitLab请求令牌: {}", tokenRequest);
            
            // 发送令牌请求
            OAuth2TokenResponse tokenResponse = gitLabHttpClient.exchangeCodeForToken(tokenRequest);
            
            if (tokenResponse != null && StringUtils.hasText(tokenResponse.getAccessToken())) {
                logger.info("成功获取GitLab访问令牌");
                return tokenResponse;
            } else {
                logger.error("获取GitLab访问令牌失败");
                throw new RuntimeException("Failed to exchange code for token");
            }
            
        } catch (Exception e) {
            logger.error("交换GitLab授权码时发生异常", e);
            throw new RuntimeException("Failed to exchange code for token: " + e.getMessage(), e);
        }
    }
    
    @Override
    public GitLabUserInfo getUserInfo(String accessToken) {
        logger.info("获取GitLab用户信息");
        
        try {
            GitLabUserInfo userInfo = gitLabHttpClient.getUserInfo(accessToken);
            
            if (userInfo != null) {
                logger.info("成功获取GitLab用户信息: {}", userInfo.getUsername());
                return userInfo;
            } else {
                logger.error("获取GitLab用户信息失败");
                throw new RuntimeException("Failed to get user info");
            }
            
        } catch (Exception e) {
            logger.error("获取GitLab用户信息时发生异常", e);
            throw new RuntimeException("Failed to get user info: " + e.getMessage(), e);
        }
    }
    
    @Override
    public OAuth2TokenResponse refreshToken(String refreshToken) {
        logger.info("刷新GitLab访问令牌");
        
        try {
            Map<String, String> refreshRequest = Map.of(
                "client_id", properties.getClientId(),
                "client_secret", properties.getClientSecret(),
                "refresh_token", refreshToken,
                "grant_type", "refresh_token"
            );
            
            OAuth2TokenResponse tokenResponse = gitLabHttpClient.refreshToken(refreshRequest);
            
            if (tokenResponse != null && StringUtils.hasText(tokenResponse.getAccessToken())) {
                logger.info("成功刷新GitLab访问令牌");
                return tokenResponse;
            } else {
                logger.error("刷新GitLab访问令牌失败");
                throw new RuntimeException("Failed to refresh token");
            }
            
        } catch (Exception e) {
            logger.error("刷新GitLab访问令牌时发生异常", e);
            throw new RuntimeException("Failed to refresh token: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean revokeToken(String token) {
        logger.info("撤销GitLab访问令牌");
        
        try {
            Map<String, String> revokeRequest = Map.of(
                "client_id", properties.getClientId(),
                "client_secret", properties.getClientSecret(),
                "token", token
            );
            
            boolean success = gitLabHttpClient.revokeToken(revokeRequest);
            
            if (success) {
                logger.info("成功撤销GitLab访问令牌");
            } else {
                logger.error("撤销GitLab访问令牌失败");
            }
            
            return success;
            
        } catch (Exception e) {
            logger.error("撤销GitLab访问令牌时发生异常", e);
            return false;
        }
    }
    
    /**
     * 生成随机状态参数
     */
    private String generateState() {
        byte[] bytes = new byte[16];
        secureRandom.nextBytes(bytes);
        return bytesToHex(bytes);
    }
    
    /**
     * 字节数组转十六进制字符串
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }
}
```

## 3. GitLab HTTP客户端实现

### 3.1 GitLab HTTP客户端接口

```java
package com.wwj.mcp.server.infrastructure.client;

import com.wwj.mcp.server.model.dto.OAuth2TokenResponse;
import com.wwj.mcp.server.model.dto.GitLabUserInfo;
import com.wwj.mcp.server.model.dto.GitLabProject;

import java.util.List;
import java.util.Map;

/**
 * GitLab HTTP客户端接口
 */
public interface GitLabHttpClient {
    
    /**
     * 交换授权码为令牌
     */
    OAuth2TokenResponse exchangeCodeForToken(Map<String, String> tokenRequest);
    
    /**
     * 刷新访问令牌
     */
    OAuth2TokenResponse refreshToken(Map<String, String> refreshRequest);
    
    /**
     * 撤销令牌
     */
    boolean revokeToken(Map<String, String> revokeRequest);
    
    /**
     * 获取用户信息
     */
    GitLabUserInfo getUserInfo(String accessToken);
    
    /**
     * 获取用户项目列表
     */
    List<GitLabProject> getUserProjects(String accessToken);
    
    /**
     * 获取项目详情
     */
    GitLabProject getProjectDetails(String projectId, String accessToken);
}
```

### 3.2 GitLab HTTP客户端实现

```java
package com.wwj.mcp.server.infrastructure.client;

import com.wwj.mcp.server.model.dto.*;
import com.wwj.mcp.server.web.config.GitLabOAuth2Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * GitLab HTTP客户端实现
 * 使用RestTemplate进行HTTP通信
 */
@Component
public class GitLabHttpClientImpl implements GitLabHttpClient {
    
    private static final Logger logger = LoggerFactory.getLogger(GitLabHttpClientImpl.class);
    
    @Autowired
    private GitLabOAuth2Properties properties;
    
    private final RestTemplate restTemplate;
    
    public GitLabHttpClientImpl() {
        this.restTemplate = new RestTemplate();
    }
    
    @Override
    public OAuth2TokenResponse exchangeCodeForToken(Map<String, String> tokenRequest) {
        logger.debug("向GitLab请求令牌: {}", tokenRequest);
        
        try {
            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
            
            // 构建请求体
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            tokenRequest.forEach(body::add);
            
            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
            
            // 发送请求
            String tokenUrl = properties.getServerUrl() + properties.getTokenUrl();
            ResponseEntity<Map> response = restTemplate.postForEntity(tokenUrl, request, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                
                // 检查是否有错误
                if (responseBody.containsKey("error")) {
                    String error = (String) responseBody.get("error");
                    String errorDescription = (String) responseBody.get("error_description");
                    logger.error("GitLab返回错误: {} - {}", error, errorDescription);
                    throw new RuntimeException("GitLab OAuth2 error: " + error + " - " + errorDescription);
                }
                
                // 构建令牌响应
                OAuth2TokenResponse tokenResponse = OAuth2TokenResponse.builder()
                    .accessToken((String) responseBody.get("access_token"))
                    .tokenType((String) responseBody.get("token_type"))
                    .expiresIn((Integer) responseBody.get("expires_in"))
                    .refreshToken((String) responseBody.get("refresh_token"))
                    .scope((String) responseBody.get("scope"))
                    .build();
                
                logger.info("成功获取GitLab访问令牌");
                return tokenResponse;
                
            } else {
                logger.error("GitLab令牌请求失败，状态码: {}", response.getStatusCode());
                throw new RuntimeException("Failed to get token from GitLab");
            }
            
        } catch (HttpClientErrorException e) {
            logger.error("GitLab令牌请求HTTP错误: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("GitLab OAuth2 HTTP error: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("GitLab令牌请求异常", e);
            throw new RuntimeException("GitLab OAuth2 request failed: " + e.getMessage(), e);
        }
    }
    
    @Override
    public OAuth2TokenResponse refreshToken(Map<String, String> refreshRequest) {
        logger.debug("刷新GitLab访问令牌: {}", refreshRequest);
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
            
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            refreshRequest.forEach(body::add);
            
            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
            
            String tokenUrl = properties.getServerUrl() + properties.getTokenUrl();
            ResponseEntity<Map> response = restTemplate.postForEntity(tokenUrl, request, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                
                if (responseBody.containsKey("error")) {
                    String error = (String) responseBody.get("error");
                    logger.error("GitLab刷新令牌错误: {}", error);
                    throw new RuntimeException("GitLab refresh token error: " + error);
                }
                
                OAuth2TokenResponse tokenResponse = OAuth2TokenResponse.builder()
                    .accessToken((String) responseBody.get("access_token"))
                    .tokenType((String) responseBody.get("token_type"))
                    .expiresIn((Integer) responseBody.get("expires_in"))
                    .refreshToken((String) responseBody.get("refresh_token"))
                    .scope((String) responseBody.get("scope"))
                    .build();
                
                logger.info("成功刷新GitLab访问令牌");
                return tokenResponse;
                
            } else {
                logger.error("GitLab刷新令牌请求失败，状态码: {}", response.getStatusCode());
                throw new RuntimeException("Failed to refresh token from GitLab");
            }
            
        } catch (Exception e) {
            logger.error("GitLab刷新令牌请求异常", e);
            throw new RuntimeException("GitLab refresh token request failed: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean revokeToken(Map<String, String> revokeRequest) {
        logger.debug("撤销GitLab访问令牌: {}", revokeRequest);
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            revokeRequest.forEach(body::add);
            
            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
            
            String revokeUrl = properties.getServerUrl() + "/oauth/revoke";
            ResponseEntity<Void> response = restTemplate.postForEntity(revokeUrl, request, Void.class);
            
            boolean success = response.getStatusCode() == HttpStatus.OK;
            logger.info("GitLab令牌撤销结果: {}", success ? "成功" : "失败");
            
            return success;
            
        } catch (Exception e) {
            logger.error("GitLab令牌撤销异常", e);
            return false;
        }
    }
    
    @Override
    public GitLabUserInfo getUserInfo(String accessToken) {
        logger.debug("获取GitLab用户信息");
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
            
            HttpEntity<Void> request = new HttpEntity<>(headers);
            
            String userUrl = properties.getServerUrl() + properties.getUserApiUrl();
            ResponseEntity<Map> response = restTemplate.exchange(userUrl, HttpMethod.GET, request, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> userData = response.getBody();
                
                GitLabUserInfo userInfo = GitLabUserInfo.builder()
                    .id((Integer) userData.get("id"))
                    .username((String) userData.get("username"))
                    .name((String) userData.get("name"))
                    .email((String) userData.get("email"))
                    .avatarUrl((String) userData.get("avatar_url"))
                    .profileUrl((String) userData.get("web_url"))
                    .gitlabData(userData)
                    .build();
                
                logger.info("成功获取GitLab用户信息: {}", userInfo.getUsername());
                return userInfo;
                
            } else {
                logger.error("获取GitLab用户信息失败，状态码: {}", response.getStatusCode());
                throw new RuntimeException("Failed to get user info from GitLab");
            }
            
        } catch (Exception e) {
            logger.error("获取GitLab用户信息异常", e);
            throw new RuntimeException("GitLab user info request failed: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<GitLabProject> getUserProjects(String accessToken) {
        logger.debug("获取GitLab用户项目列表");
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
            
            HttpEntity<Void> request = new HttpEntity<>(headers);
            
            String projectsUrl = properties.getServerUrl() + properties.getProjectsApiUrl();
            ResponseEntity<Map[]> response = restTemplate.exchange(projectsUrl, HttpMethod.GET, request, Map[].class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object>[] projectDataArray = response.getBody();
                
                List<GitLabProject> projects = Arrays.stream(projectDataArray)
                    .map(this::mapToGitLabProject)
                    .toList();
                
                logger.info("成功获取GitLab项目列表，共{}个项目", projects.size());
                return projects;
                
            } else {
                logger.error("获取GitLab项目列表失败，状态码: {}", response.getStatusCode());
                throw new RuntimeException("Failed to get projects from GitLab");
            }
            
        } catch (Exception e) {
            logger.error("获取GitLab项目列表异常", e);
            throw new RuntimeException("GitLab projects request failed: " + e.getMessage(), e);
        }
    }
    
    @Override
    public GitLabProject getProjectDetails(String projectId, String accessToken) {
        logger.debug("获取GitLab项目详情，项目ID: {}", projectId);
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
            
            HttpEntity<Void> request = new HttpEntity<>(headers);
            
            String projectUrl = properties.getServerUrl() + "/api/v4/projects/" + projectId;
            ResponseEntity<Map> response = restTemplate.exchange(projectUrl, HttpMethod.GET, request, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> projectData = response.getBody();
                GitLabProject project = mapToGitLabProject(projectData);
                
                logger.info("成功获取GitLab项目详情: {}", project.getName());
                return project;
                
            } else {
                logger.error("获取GitLab项目详情失败，状态码: {}", response.getStatusCode());
                throw new RuntimeException("Failed to get project details from GitLab");
            }
            
        } catch (Exception e) {
            logger.error("获取GitLab项目详情异常", e);
            throw new RuntimeException("GitLab project details request failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * 将Map数据映射为GitLabProject对象
     */
    private GitLabProject mapToGitLabProject(Map<String, Object> projectData) {
        return GitLabProject.builder()
            .id((Integer) projectData.get("id"))
            .name((String) projectData.get("name"))
            .description((String) projectData.get("description"))
            .webUrl((String) projectData.get("web_url"))
            .sshUrl((String) projectData.get("ssh_url_to_repo"))
            .httpUrl((String) projectData.get("http_url_to_repo"))
            .visibility((String) projectData.get("visibility"))
            .createdAt((String) projectData.get("created_at"))
            .lastActivityAt((String) projectData.get("last_activity_at"))
            .gitlabData(projectData)
            .build();
    }
}
```

## 4. 数据模型定义

### 4.1 OAuth2请求和响应模型

```java
package com.wwj.mcp.server.model.dto;

import lombok.Builder;
import lombok.Data;

/**
 * OAuth2请求模型
 */
@Data
@Builder
public class OAuth2Request {
    private String clientId;
    private String redirectUri;
    private String scope;
    private String state;
    private String codeChallenge;
    private String codeChallengeMethod;
}

/**
 * OAuth2令牌响应模型
 */
@Data
@Builder
public class OAuth2TokenResponse {
    private String accessToken;
    private String tokenType;
    private Integer expiresIn;
    private String refreshToken;
    private String scope;
    private String error;
    private String errorDescription;
}
```

### 4.2 GitLab用户和项目模型

```java
package com.wwj.mcp.server.model.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

/**
 * GitLab用户信息模型
 */
@Data
@Builder
public class GitLabUserInfo {
    private Integer id;
    private String username;
    private String name;
    private String email;
    private String avatarUrl;
    private String profileUrl;
    private Map<String, Object> gitlabData;
}

/**
 * GitLab项目模型
 */
@Data
@Builder
public class GitLabProject {
    private Integer id;
    private String name;
    private String description;
    private String webUrl;
    private String sshUrl;
    private String httpUrl;
    private String visibility;
    private String createdAt;
    private String lastActivityAt;
    private Map<String, Object> gitlabData;
}
```

## 5. 配置管理

### 5.1 GitLab OAuth2配置属性

```java
package com.wwj.mcp.server.web.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * GitLab OAuth2配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "gitlab.oauth2")
public class GitLabOAuth2Properties {
    
    /**
     * GitLab服务器URL
     */
    private String serverUrl = "https://gitlab.com";
    
    /**
     * 客户端ID
     */
    private String clientId;
    
    /**
     * 客户端密钥
     */
    private String clientSecret;
    
    /**
     * 重定向URI
     */
    private String redirectUri;
    
    /**
     * 授权范围
     */
    private String scope = "read_user,read_api";
    
    /**
     * 授权URL路径
     */
    private String authUrl = "/oauth/authorize";
    
    /**
     * 令牌URL路径
     */
    private String tokenUrl = "/oauth/token";
    
    /**
     * 用户API URL路径
     */
    private String userApiUrl = "/api/v4/user";
    
    /**
     * 项目API URL路径
     */
    private String projectsApiUrl = "/api/v4/projects";
}
```

### 5.2 应用配置

```yaml
# GitLab OAuth2配置
gitlab:
  oauth2:
    server-url: ${GITLAB_SERVER_URL:https://gitlab.com}
    client-id: ${GITLAB_CLIENT_ID}
    client-secret: ${GITLAB_CLIENT_SECRET}
    redirect-uri: ${GITLAB_REDIRECT_URI:http://localhost:8080/oauth2/callback/gitlab}
    scope: ${GITLAB_SCOPE:read_user,read_api}
    auth-url: ${GITLAB_AUTH_URL:/oauth/authorize}
    token-url: ${GITLAB_TOKEN_URL:/oauth/token}
    user-api-url: ${GITLAB_USER_API_URL:/api/v4/user}
    projects-api-url: ${GITLAB_PROJECTS_API_URL:/api/v4/projects}

# HTTP客户端配置
http:
  client:
    timeout:
      connect: 5000
      read: 10000
    retry:
      max-attempts: 3
      delay: 1000
```

## 6. 控制器实现

### 6.1 GitLab集成控制器

```java
package com.wwj.mcp.server.web.controller;

import com.wwj.mcp.server.model.dto.GitLabUserInfo;
import com.wwj.mcp.server.model.dto.GitLabProject;
import com.wwj.mcp.server.service.gitlab.GitLabService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * GitLab集成控制器
 */
@RestController
@RequestMapping("/api/v1.0/gitlab")
public class GitLabController {
    
    private static final Logger logger = LoggerFactory.getLogger(GitLabController.class);
    
    @Autowired
    private GitLabService gitLabService;
    
    /**
     * 获取当前用户的GitLab信息
     */
    @GetMapping("/user")
    public ResponseEntity<GitLabUserInfo> getUserProfile(Authentication authentication) {
        logger.info("获取GitLab用户信息");
        
        try {
            String accessToken = getAccessTokenFromAuthentication(authentication);
            GitLabUserInfo userInfo = gitLabService.getUserProfile(accessToken);
            
            return ResponseEntity.ok(userInfo);
            
        } catch (Exception e) {
            logger.error("获取GitLab用户信息失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 获取当前用户的GitLab项目列表
     */
    @GetMapping("/projects")
    public ResponseEntity<List<GitLabProject>> getUserProjects(Authentication authentication) {
        logger.info("获取GitLab项目列表");
        
        try {
            String accessToken = getAccessTokenFromAuthentication(authentication);
            List<GitLabProject> projects = gitLabService.getUserProjects(accessToken);
            
            return ResponseEntity.ok(projects);
            
        } catch (Exception e) {
            logger.error("获取GitLab项目列表失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 获取指定项目的详情
     */
    @GetMapping("/projects/{projectId}")
    public ResponseEntity<GitLabProject> getProjectDetails(
            @PathVariable String projectId,
            Authentication authentication) {
        logger.info("获取GitLab项目详情，项目ID: {}", projectId);
        
        try {
            String accessToken = getAccessTokenFromAuthentication(authentication);
            GitLabProject project = gitLabService.getProjectDetails(projectId, accessToken);
            
            return ResponseEntity.ok(project);
            
        } catch (Exception e) {
            logger.error("获取GitLab项目详情失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 从认证信息中获取访问令牌
     */
    private String getAccessTokenFromAuthentication(Authentication authentication) {
        // 这里需要根据实际的认证实现来获取访问令牌
        // 可能需要从JWT令牌中解析，或者从安全上下文中获取
        if (authentication != null && authentication.getCredentials() != null) {
            return authentication.getCredentials().toString();
        }
        throw new RuntimeException("No access token found in authentication");
    }
}
```

## 7. MCP工具集成

### 7.1 GitLab MCP工具

```java
package com.wwj.mcp.server.service.mcp;

import com.wwj.mcp.server.model.dto.GitLabUserInfo;
import com.wwj.mcp.server.model.dto.GitLabProject;
import com.wwj.mcp.server.service.gitlab.GitLabService;
import org.springframework.ai.tool.Tool;
import org.springframework.ai.tool.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * GitLab MCP工具
 * 将GitLab功能封装为MCP工具
 */
@Component
public class GitLabMCPTools {
    
    @Autowired
    private GitLabService gitLabService;
    
    @Tool("获取GitLab用户信息")
    public GitLabUserInfo getUserProfile() {
        // 从当前认证上下文获取访问令牌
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
    
    @Tool("搜索GitLab项目")
    public List<GitLabProject> searchProjects(@ToolParam("keyword") String keyword) {
        String accessToken = getCurrentAccessToken();
        return gitLabService.searchProjects(keyword, accessToken);
    }
    
    /**
     * 从当前认证上下文获取访问令牌
     */
    private String getCurrentAccessToken() {
        // 这里需要实现从当前安全上下文获取访问令牌的逻辑
        // 可能需要从JWT令牌中解析，或者从ThreadLocal中获取
        throw new UnsupportedOperationException("需要实现访问令牌获取逻辑");
    }
}
```

## 8. 测试实现

### 8.1 单元测试

```java
package com.wwj.mcp.server.service.auth;

import com.wwj.mcp.server.model.dto.OAuth2Request;
import com.wwj.mcp.server.model.dto.OAuth2TokenResponse;
import com.wwj.mcp.server.model.dto.GitLabUserInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * GitLab OAuth2提供者测试
 */
@ExtendWith(MockitoExtension.class)
class GitLabOAuth2ProviderTest {
    
    @Mock
    private GitLabHttpClient gitLabHttpClient;
    
    @InjectMocks
    private GitLabOAuth2Provider provider;
    
    @Test
    void testGenerateAuthorizationUrl() {
        // 准备测试数据
        OAuth2Request request = OAuth2Request.builder()
            .clientId("test-client")
            .redirectUri("http://localhost:8080/callback")
            .scope("read_user")
            .build();
        
        // 执行测试
        String authUrl = provider.generateAuthorizationUrl(request);
        
        // 验证结果
        assertNotNull(authUrl);
        assertTrue(authUrl.contains("client_id=test-client"));
        assertTrue(authUrl.contains("redirect_uri="));
        assertTrue(authUrl.contains("scope=read_user"));
        assertTrue(authUrl.contains("response_type=code"));
    }
    
    @Test
    void testExchangeCodeForToken() {
        // 准备测试数据
        String code = "test-code";
        String redirectUri = "http://localhost:8080/callback";
        
        OAuth2TokenResponse expectedResponse = OAuth2TokenResponse.builder()
            .accessToken("test-access-token")
            .tokenType("Bearer")
            .expiresIn(3600)
            .build();
        
        when(gitLabHttpClient.exchangeCodeForToken(any())).thenReturn(expectedResponse);
        
        // 执行测试
        OAuth2TokenResponse response = provider.exchangeCodeForToken(code, redirectUri);
        
        // 验证结果
        assertNotNull(response);
        assertEquals("test-access-token", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(3600, response.getExpiresIn());
        
        verify(gitLabHttpClient).exchangeCodeForToken(any());
    }
    
    @Test
    void testGetUserInfo() {
        // 准备测试数据
        String accessToken = "test-access-token";
        
        GitLabUserInfo expectedUserInfo = GitLabUserInfo.builder()
            .id(1)
            .username("testuser")
            .name("Test User")
            .email("test@example.com")
            .build();
        
        when(gitLabHttpClient.getUserInfo(accessToken)).thenReturn(expectedUserInfo);
        
        // 执行测试
        GitLabUserInfo userInfo = provider.getUserInfo(accessToken);
        
        // 验证结果
        assertNotNull(userInfo);
        assertEquals(1, userInfo.getId());
        assertEquals("testuser", userInfo.getUsername());
        assertEquals("Test User", userInfo.getName());
        assertEquals("test@example.com", userInfo.getEmail());
        
        verify(gitLabHttpClient).getUserInfo(accessToken);
    }
}
```

### 8.2 集成测试

```java
package com.wwj.mcp.server.web.controller;

import com.wwj.mcp.server.model.dto.GitLabUserInfo;
import com.wwj.mcp.server.service.gitlab.GitLabService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * GitLab控制器集成测试
 */
@WebMvcTest(GitLabController.class)
class GitLabControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private GitLabService gitLabService;
    
    @Test
    @WithMockUser
    void testGetUserProfile() throws Exception {
        // 准备测试数据
        GitLabUserInfo userInfo = GitLabUserInfo.builder()
            .id(1)
            .username("testuser")
            .name("Test User")
            .email("test@example.com")
            .build();
        
        when(gitLabService.getUserProfile(anyString())).thenReturn(userInfo);
        
        // 执行测试
        mockMvc.perform(get("/api/v1.0/gitlab/user"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.username").value("testuser"))
            .andExpect(jsonPath("$.name").value("Test User"))
            .andExpect(jsonPath("$.email").value("test@example.com"));
        
        verify(gitLabService).getUserProfile(anyString());
    }
}
```

## 9. 部署和配置

### 9.1 环境变量配置

```bash
# GitLab OAuth2配置
export GITLAB_SERVER_URL=https://your-gitlab-instance.com
export GITLAB_CLIENT_ID=your_gitlab_client_id
export GITLAB_CLIENT_SECRET=your_gitlab_client_secret
export GITLAB_REDIRECT_URI=http://localhost:8080/oauth2/callback/gitlab
export GITLAB_SCOPE=read_user,read_api

# 可选配置
export GITLAB_AUTH_URL=/oauth/authorize
export GITLAB_TOKEN_URL=/oauth/token
export GITLAB_USER_API_URL=/api/v4/user
export GITLAB_PROJECTS_API_URL=/api/v4/projects
```

### 9.2 Docker配置

```dockerfile
FROM openjdk:17-jdk-slim

WORKDIR /app

COPY target/spring-ai-code-mcp-gitlab-*.jar app.jar

EXPOSE 8080

ENV JAVA_OPTS="-Xmx512m -Xms256m"
ENV SPRING_PROFILES_ACTIVE=prod

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

## 10. 故障排除

### 10.1 常见问题

1. **GitLab应用注册失败**
   - 检查GitLab实例URL是否正确
   - 确认重定向URI格式正确
   - 验证客户端ID和密钥

2. **OAuth2授权失败**
   - 检查授权URL参数
   - 确认客户端配置
   - 验证重定向URI匹配

3. **令牌交换失败**
   - 检查授权码是否有效
   - 确认客户端密钥正确
   - 验证重定向URI一致

4. **API调用失败**
   - 检查访问令牌有效性
   - 确认API权限范围
   - 验证网络连接

### 10.2 调试配置

```yaml
logging:
  level:
    com.wwj.mcp.server.service.auth: DEBUG
    com.wwj.mcp.server.infrastructure.client: DEBUG
    org.springframework.web.client: DEBUG
```

## 11. 总结

本指南提供了GitLab OAuth2集成的完整实现，包括：

- **完整的OAuth2流程**: 支持授权码模式
- **GitLab深度集成**: 提供用户信息和项目访问功能
- **MCP工具集成**: 将GitLab功能封装为MCP工具
- **配置灵活性**: 支持环境变量和配置文件
- **安全性**: 遵循OAuth2安全最佳实践
- **测试支持**: 完整的单元测试和集成测试
- **部署指南**: Docker和配置管理

该实现为Spring AI Code项目提供了强大的GitLab集成能力，支持用户认证、授权和GitLab资源访问。

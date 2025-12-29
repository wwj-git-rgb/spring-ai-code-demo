package com.wwj.code.common.interceptor;

import com.wwj.code.common.context.ApiKeyContext;
import com.wwj.code.common.model.LogEvent;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * API Key请求拦截器
 * 专门处理SSE长连接中的API Key和baseUrl解析和上下文注入
 * 在SSE连接建立时解析客户端传递的apiKey和baseUrl header并存储到线程上下文中
 * 
 * @author wwj
 * @since 1.0.0
 */
@Slf4j
@Component
public class ApiKeyRequestInterceptor implements HandlerInterceptor {
    
    /**
     * API Key header名称
     */
    private static final String API_KEY_HEADER = "apiKey";
    
    /**
     * 备用API Key header名称
     */
    private static final String X_API_KEY_HEADER = "X-API-Key";
    
    /**
     * Authorization header名称
     */
    private static final String AUTHORIZATION_HEADER = "Authorization";
    
    /**
     * baseUrl header名称
     */
    private static final String BASE_URL_HEADER = "baseUrl";
    
    /**
     * 备用baseUrl header名称
     */
    private static final String X_BASE_URL_HEADER = "X-Base-Url";
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        try {
            log.debug("开始处理请求: {} {}", request.getMethod(), request.getRequestURI());
            
            // 尝试从不同的header中获取API Key和baseUrl
            String apiKey = extractApiKeyFromRequest(request);
            String baseUrl = extractBaseUrlFromRequest(request);
            
            log.debug("提取到的API Key: {}, baseUrl: {}", 
                    apiKey != null ? maskApiKey(apiKey) : "null", 
                    baseUrl != null ? baseUrl : "null");
            
            // 将API Key和baseUrl存储到线程上下文中
            if (apiKey != null || baseUrl != null) {
                ApiKeyContext.setCurrentData(apiKey, baseUrl);
                
                // 验证设置是否成功
                String currentApiKey = ApiKeyContext.getCurrentApiKey();
                String currentBaseUrl = ApiKeyContext.getCurrentBaseUrl();
                log.debug("验证ApiKeyContext设置结果 - API Key: {}, baseUrl: {}", 
                        currentApiKey != null ? maskApiKey(currentApiKey) : "null",
                        currentBaseUrl != null ? currentBaseUrl : "null");
                
                // 使用实体类创建日志事件
                LogEvent event = LogEvent.apiKeySet(
                        request.getRequestURI(),
                        apiKey != null ? maskApiKey(apiKey) : "null",
                        baseUrl != null ? baseUrl : "null"
                );
                log.info("{}", event);
            } else {
                log.debug("请求中未找到有效的API Key或baseUrl，来源: {}", request.getRequestURI());
                log.debug("请求头信息: {}", getRequestHeaders(request));
            }
            
        } catch (Exception e) {
            log.error("解析API Key或baseUrl时发生错误: {}", e.getMessage(), e);
        }
        
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        try {
            // 请求完成后清理线程上下文，防止内存泄漏
            ApiKeyContext.clearAll();
        } catch (Exception e) {
            log.error("清理API Key上下文时发生错误: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 从HTTP请求中提取API Key
     * 支持多种header格式：
     * 1. apiKey: 直接传递API Key
     * 2. X-API-Key: 标准化的API Key header
     * 3. Authorization: Bearer token格式
     * 
     * @param request HTTP请求对象
     * @return API Key值，如果未找到则返回null
     */
    private String extractApiKeyFromRequest(HttpServletRequest request) {
        // 1. 尝试从apiKey header获取
        String apiKey = request.getHeader(API_KEY_HEADER);
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            log.debug("从apiKey header获取到API Key");
            return apiKey.trim();
        }
        
        // 2. 尝试从X-API-Key header获取
        apiKey = request.getHeader(X_API_KEY_HEADER);
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            log.debug("从X-API-Key header获取到API Key");
            return apiKey.trim();
        }
        
        // 3. 尝试从Authorization header获取Bearer token
        String authorization = request.getHeader(AUTHORIZATION_HEADER);
        if (authorization != null && authorization.startsWith("Bearer ")) {
            apiKey = authorization.substring(7).trim(); // 移除"Bearer "前缀
            if (!apiKey.isEmpty()) {
                log.debug("从Authorization Bearer header获取到API Key");
                return apiKey;
            }
        }
        
        return null;
    }
    
    /**
     * 从HTTP请求中提取baseUrl
     * 支持多种header格式：
     * 1. baseUrl: 直接传递baseUrl
     * 2. X-Base-Url: 标准化的baseUrl header
     * 
     * @param request HTTP请求对象
     * @return baseUrl值，如果未找到则返回null
     */
    private String extractBaseUrlFromRequest(HttpServletRequest request) {
        // 1. 尝试从baseUrl header获取
        String baseUrl = request.getHeader(BASE_URL_HEADER);
        if (baseUrl != null && !baseUrl.trim().isEmpty()) {
            log.debug("从baseUrl header获取到baseUrl: {}", baseUrl);
            return baseUrl.trim();
        }
        
        // 2. 尝试从X-Base-Url header获取
        baseUrl = request.getHeader(X_BASE_URL_HEADER);
        if (baseUrl != null && !baseUrl.trim().isEmpty()) {
            log.debug("从X-Base-Url header获取到baseUrl: {}", baseUrl);
            return baseUrl.trim();
        }
        
        return null;
    }
    
    /**
     * 获取API Key的掩码版本，用于日志输出
     * 
     * @param apiKey 原始API Key
     * @return 掩码后的API Key
     */
    private String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() <= 8) {
            return "***";
        }
        return apiKey.substring(0, 4) + "****" + apiKey.substring(apiKey.length() - 4);
    }
    
    /**
     * 获取请求头信息，用于调试
     * 
     * @param request HTTP请求对象
     * @return 请求头信息字符串
     */
    private String getRequestHeaders(HttpServletRequest request) {
        StringBuilder headers = new StringBuilder();
        headers.append("Headers: ");
        
        // 检查关键的API Key相关header
        String[] keyHeaders = {API_KEY_HEADER, X_API_KEY_HEADER, AUTHORIZATION_HEADER, BASE_URL_HEADER, X_BASE_URL_HEADER};
        for (String headerName : keyHeaders) {
            String headerValue = request.getHeader(headerName);
            if (headerValue != null) {
                if (headerName.toLowerCase().contains("key") || headerName.toLowerCase().contains("auth")) {
                    headers.append(headerName).append("=").append(maskApiKey(headerValue)).append(", ");
                } else {
                    headers.append(headerName).append("=").append(headerValue).append(", ");
                }
            }
        }
        
        return headers.toString();
    }
}

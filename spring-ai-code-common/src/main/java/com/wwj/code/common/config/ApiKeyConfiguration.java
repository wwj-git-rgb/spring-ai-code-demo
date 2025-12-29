package com.wwj.code.common.config;

import com.wwj.code.common.interceptor.ApiKeyRequestInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * API Key配置类
 * 注册API Key相关的拦截器和配置
 * 专门处理SSE长连接中的API Key传递
 * 
 * @author wwj
 * @since 1.0.0
 */
@Slf4j
@Configuration
public class ApiKeyConfiguration implements WebMvcConfigurer {
    
    @Autowired
    private ApiKeyRequestInterceptor apiKeyRequestInterceptor;



    /** 默认基础URL，从配置属性ailpha.base-url读取 */
    @Value("${ailpha.base-url:}")
    private String defaultBaseUrl;



    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册API Key拦截器，扩展路径模式以覆盖所有可能的请求
        registry.addInterceptor(apiKeyRequestInterceptor)
                // MCP相关端点
                .addPathPatterns("/open/api/mcp/**")  // MCP SSE端点
                .addPathPatterns("/api/v1.0/mcp/**")  // MCP API端点
                .addPathPatterns("/mcp/**")           // 通用MCP端点
                // AiLPHA相关端点
                .addPathPatterns("/api/v1.0/ailpha/**") // AiLPHA API端点
                .addPathPatterns("/openapi/**")        // OpenAPI端点
                // 通用API端点
                .addPathPatterns("/api/**")           // 所有API端点
                .addPathPatterns("/open/**")           // 所有开放端点
                .order(1); // 设置拦截器优先级，确保在其他拦截器之前执行
        
        log.info("API Key拦截器已注册，将处理MCP、AiLPHA和相关API端点的API Key传递");
    }
}

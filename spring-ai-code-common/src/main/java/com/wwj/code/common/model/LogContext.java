package com.wwj.code.common.model;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

/**
 * 日志上下文实体类
 * 包含请求相关的所有上下文信息
 * 遵循DAS-REST-API规则，使用强类型而非Map
 * 
 * @author wwj
 * @since 1.0.0
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LogContext {
    
    /**
     * 请求追踪ID
     */
    private String traceId;
    
    /**
     * 请求ID
     */
    private String requestId;
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 请求URI
     */
    private String uri;
    
    /**
     * HTTP方法
     */
    private String method;
    
    /**
     * 响应状态码
     */
    private Integer status;
    
    /**
     * 客户端IP地址
     */
    private String clientIP;
    
    /**
     * 客户端User-Agent
     */
    private String userAgent;
    
    /**
     * 从MDC创建LogContext实例
     * 
     * @return LogContext实例
     */
    public static LogContext fromMdc() {
        return LogContext.builder()
                .traceId(org.slf4j.MDC.get("traceId"))
                .requestId(org.slf4j.MDC.get("requestId"))
                .userId(org.slf4j.MDC.get("userId"))
                .uri(org.slf4j.MDC.get("requestUri"))
                .method(org.slf4j.MDC.get("requestMethod"))
                .status(getStatusFromMdc())
                .clientIP(org.slf4j.MDC.get("clientIP"))
                .userAgent(org.slf4j.MDC.get("userAgent"))
                .build();
    }
    
    /**
     * 从MDC获取状态码
     * 
     * @return 状态码，如果为null则返回null
     */
    private static Integer getStatusFromMdc() {
        String statusStr = org.slf4j.MDC.get("status");
        if (statusStr != null && !statusStr.trim().isEmpty()) {
            try {
                return Integer.parseInt(statusStr.trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
    
    /**
     * 获取客户端IP，如果为null则返回"unknown"
     * 
     * @return 客户端IP
     */
    public String getClientIPOrDefault() {
        return clientIP != null ? clientIP : "unknown";
    }
    
    /**
     * 获取User-Agent，如果为null则返回"unknown"
     * 
     * @return User-Agent
     */
    public String getUserAgentOrDefault() {
        return userAgent != null ? userAgent : "unknown";
    }
    
    /**
     * 获取用户ID，如果为null则返回null
     * 
     * @return 用户ID
     */
    public String getUserIdOrDefault() {
        return userId;
    }

    @Override
    public String toString() {
        return JSONUtil.toJsonStr(this);
    }
}

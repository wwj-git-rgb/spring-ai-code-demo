package com.wwj.code.start.filter;

import com.wwj.code.common.CommonStrategyUtils;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 请求日志过滤器
 * 为每个请求生成唯一追踪ID，记录请求日志
 * 遵循单一职责原则，只负责请求日志过滤
 * 
 * @author wwj
 * @since 1.0.0
 */
@Slf4j
@Component
@Order(1)
public class RequestLoggingFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        long startTime = System.currentTimeMillis();
        
        // 生成或复用traceId/requestId
        String mdcTraceId = org.slf4j.MDC.get("traceId");
        String traceId = (mdcTraceId != null && !mdcTraceId.isEmpty()) ? mdcTraceId : CommonStrategyUtils.generateTraceId();
        String mdcRequestId = org.slf4j.MDC.get("requestId");
        String requestId = (mdcRequestId != null && !mdcRequestId.isEmpty()) ? mdcRequestId : CommonStrategyUtils.generateRequestId();
        
        // 获取请求信息
        String userId = getUserId(request);
        String clientIP = getClientIP(request);
        String userAgent = request.getHeader("User-Agent");
        String requestUri = request.getRequestURI();
        String requestMethod = request.getMethod();
        
        // 设置MDC上下文，包含客户端信息
        CommonStrategyUtils.setMdcContext(traceId, requestId, userId, clientIP, userAgent, requestUri, requestMethod);
        
        try {
            // 记录请求开始（统一API日志）
            CommonStrategyUtils.logApiRequestStart(traceId, requestMethod, requestUri);
            
            // 执行过滤器链
            filterChain.doFilter(request, response);
            
            // 计算执行时间
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 设置状态码到MDC
            org.slf4j.MDC.put("status", String.valueOf(response.getStatus()));
            
            // 记录请求完成（统一API日志）
            CommonStrategyUtils.logApiRequestSuccess(traceId, requestMethod, executionTime, 0);
            
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 异常分支设置状态码500到MDC（如无特殊映射）
            org.slf4j.MDC.put("status", String.valueOf(500));
            
            // 记录请求异常（统一API日志）
            CommonStrategyUtils.logApiRequestError(traceId, requestMethod, executionTime, e.getMessage(), e);
            
            throw e;
        } finally {
            // 清除MDC上下文，防止内存泄漏
            CommonStrategyUtils.clearMdcContext();
        }
    }
    
    /**
     * 获取用户ID
     * 
     * @param request HTTP请求
     * @return 用户ID
     */
    private String getUserId(HttpServletRequest request) {
        // 这里可以从请求头、Session或Token中获取用户ID
        // 暂时返回null，实际项目中需要根据认证方式实现
        return null;
    }
    
    /**
     * 获取客户端IP地址
     * 支持多种代理场景下的真实IP获取
     * 
     * @param request HTTP请求
     * @return 客户端IP地址
     */
    private String getClientIP(HttpServletRequest request) {
        // 1. 尝试从X-Forwarded-For header获取（代理服务器传递）
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            // 取第一个IP（最原始的客户端IP）
            String[] ips = xForwardedFor.split(",");
            String clientIP = ips[0].trim();
            if (!"unknown".equalsIgnoreCase(clientIP)) {
                return clientIP;
            }
        }
        
        // 2. 尝试从X-Real-IP header获取
        String xRealIP = request.getHeader("X-Real-IP");
        if (xRealIP != null && !xRealIP.isEmpty() && !"unknown".equalsIgnoreCase(xRealIP)) {
            return xRealIP.trim();
        }
        
        // 3. 尝试从X-Client-IP header获取
        String xClientIP = request.getHeader("X-Client-IP");
        if (xClientIP != null && !xClientIP.isEmpty() && !"unknown".equalsIgnoreCase(xClientIP)) {
            return xClientIP.trim();
        }
        
        // 4. 尝试从CF-Connecting-IP header获取（Cloudflare）
        String cfConnectingIP = request.getHeader("CF-Connecting-IP");
        if (cfConnectingIP != null && !cfConnectingIP.isEmpty() && !"unknown".equalsIgnoreCase(cfConnectingIP)) {
            return cfConnectingIP.trim();
        }
        
        // 5. 最后使用RemoteAddr
        return request.getRemoteAddr();
    }
}

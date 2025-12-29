package com.wwj.code.mcp.service.filter;

import com.wwj.code.common.model.LogEvent;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Enumeration;

/**
 * MCP请求过滤器
 * 用于拦截和处理MCP相关的请求，支持SSE和WebMVC传输
 * 修复MCP服务器激活错误，确保请求正确路由
 * 遵循单一职责原则，只负责MCP协议特定的处理逻辑
 * 
 * @author wwj
 * @since 1.0.0
 */
@Slf4j
@WebFilter(urlPatterns = "/open/api/mcp/*", asyncSupported = true)
public class McpFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("McpFilter初始化 - 处理路径: {}", "/open/api/mcp/");
        Filter.super.init(filterConfig);
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequestWrapper requestWrapper = new HttpServletRequestWrapper((HttpServletRequest) servletRequest);
        
        // 使用实体类创建日志事件
        LogEvent event = LogEvent.mcpRequest(
                requestWrapper.getRequestURI(),
                requestWrapper.getMethod()
        );
        log.info("{}", event);
        
        // 记录请求头信息（调试用）
        Enumeration<String> headerNames = requestWrapper.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String name = headerNames.nextElement();
            log.trace("请求头 - {}: {}", name, requestWrapper.getHeader(name));
        }
        
        // 执行过滤器链
        filterChain.doFilter(requestWrapper, servletResponse);
    }

    @Override
    public void destroy() {
        log.info("McpFilter销毁");
        Filter.super.destroy();
    }
}
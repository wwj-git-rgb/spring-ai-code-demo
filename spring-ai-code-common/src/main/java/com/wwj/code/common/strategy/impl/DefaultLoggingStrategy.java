package com.wwj.code.common.strategy.impl;

import com.wwj.code.common.model.LogEvent;
import com.wwj.code.common.strategy.LoggingStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 默认日志记录策略实现
 * 使用SLF4J进行日志记录
 * 
 * 统一JSON格式输出：所有日志都使用结构化JSON格式
 * 包含traceId、requestId、userId、uri、method、status、clientIP、userAgent等关键字段
 * 遵循DAS-REST-API规则，使用强类型实体类而非String.format
 * 
 * @author wwj
 * @since 1.0.0
 */
@Slf4j
@Component
public class DefaultLoggingStrategy implements LoggingStrategy {
    
    @Override
    public void logApiRequestStart(String traceId, String methodName, String endpoint, Object... params) {
        LogEvent event = LogEvent.apiStart(methodName, endpoint, java.util.Arrays.toString(params));
        log.info("{}", event);
    }
    
    @Override
    public void logApiRequestSuccess(String traceId, String methodName, long executionTime, int responseSize) {
        LogEvent event = LogEvent.apiSuccess(methodName, executionTime, responseSize);
        log.info("{}", event);
    }
    
    @Override
    public void logApiRequestError(String traceId, String methodName, long executionTime, String error) {
        LogEvent event = LogEvent.apiError(methodName, executionTime, error);
        log.error("{}", event);
    }
    
    @Override
    public void logApiRequestError(String traceId, String methodName, long executionTime, String error, Exception exception) {
        LogEvent event = LogEvent.apiError(methodName, executionTime, error);
        log.error("{}", event, exception);
    }
    
    @Override
    public void logBusinessOperationStart(String traceId, String operation, Object... params) {
        LogEvent event = LogEvent.businessStart(operation, java.util.Arrays.toString(params));
        log.info("{}", event);
    }
    
    @Override
    public void logBusinessOperationSuccess(String traceId, String operation, long executionTime, Object result) {
        LogEvent event = LogEvent.businessSuccess(operation, executionTime, result != null ? result.toString() : "null");
        log.info("{}", event);
    }
    
    @Override
    public void logBusinessOperationError(String traceId, String operation, long executionTime, String error) {
        LogEvent event = LogEvent.businessError(operation, executionTime, error);
        log.error("{}", event);
    }
    
    @Override
    public void logPerformance(String traceId, String operation, long executionTime, long threshold) {
        if (executionTime > threshold) {
            LogEvent event = LogEvent.builder()
                    .event("performance_warning")
                    .context(com.wwj.code.common.model.LogContext.fromMdc())
                    .operation(operation)
                    .durationMs(executionTime)
                    .threshold(threshold)
                    .build();
            log.warn("{}", event);
        } else {
            LogEvent event = LogEvent.builder()
                    .event("performance_normal")
                    .context(com.wwj.code.common.model.LogContext.fromMdc())
                    .operation(operation)
                    .durationMs(executionTime)
                    .build();
            log.debug("{}", event);
        }
    }
    
    @Override
    public void logDebug(String traceId, String message, Object data) {
        LogEvent event = LogEvent.builder()
                .event("debug")
                .context(com.wwj.code.common.model.LogContext.fromMdc())
                .message(message)
                .data(data != null ? data.toString() : "null")
                .build();
        log.debug("{}", event);
    }
    
    @Override
    public void logWarning(String traceId, String message, Map<String, Object> details) {
        LogEvent event = LogEvent.builder()
                .event("warning")
                .context(com.wwj.code.common.model.LogContext.fromMdc())
                .message(message)
                .details(details != null ? details.toString() : "null")
                .build();
        log.warn("{}", event);
    }
    
    @Override
    public void logError(String traceId, String message, Exception exception) {
        LogEvent event = LogEvent.builder()
                .event("error")
                .context(com.wwj.code.common.model.LogContext.fromMdc())
                .message(message)
                .build();
        log.error("{}", event, exception);
    }
    
    @Override
    public void logSystemEvent(String traceId, String event, String description, Map<String, Object> metadata) {
        LogEvent logEvent = LogEvent.builder()
                .event("system_" + event)
                .context(com.wwj.code.common.model.LogContext.fromMdc())
                .message(description)
                .metadata(metadata != null ? metadata.toString() : "null")
                .build();
        log.info("{}", logEvent);
    }
    
    @Override
    public void logMethodStep(String traceId, String methodName, String step, Object data) {
        LogEvent event = LogEvent.builder()
                .event("method_step")
                .context(com.wwj.code.common.model.LogContext.fromMdc())
                .methodName(methodName)
                .step(step)
                .data(data != null ? data.toString() : "null")
                .build();
        log.debug("{}", event);
    }
    
    @Override
    public void logMcpOperation(String operation, String details) {
        String traceId = org.slf4j.MDC.get("traceId");
        if (traceId == null) {
            traceId = "mcp_" + System.currentTimeMillis();
        }
        LogEvent event = LogEvent.builder()
                .event("mcp_operation")
                .context(com.wwj.code.common.model.LogContext.fromMdc())
                .operation(operation)
                .details(details)
                .build();
        log.info("{}", event);
    }
    
    @Override
    public void logMcpError(String operation, String error, Throwable throwable) {
        String traceId = org.slf4j.MDC.get("traceId");
        if (traceId == null) {
            traceId = "mcp_" + System.currentTimeMillis();
        }
        LogEvent event = LogEvent.builder()
                .event("mcp_error")
                .context(com.wwj.code.common.model.LogContext.fromMdc())
                .operation(operation)
                .error(error)
                .build();
        log.error("{}", event, throwable);
    }
    
    @Override
    public void logMcpWarning(String operation, String warning) {
        String traceId = org.slf4j.MDC.get("traceId");
        if (traceId == null) {
            traceId = "mcp_" + System.currentTimeMillis();
        }
        LogEvent event = LogEvent.builder()
                .event("mcp_warning")
                .context(com.wwj.code.common.model.LogContext.fromMdc())
                .operation(operation)
                .message(warning)
                .build();
        log.warn("{}", event);
    }
}

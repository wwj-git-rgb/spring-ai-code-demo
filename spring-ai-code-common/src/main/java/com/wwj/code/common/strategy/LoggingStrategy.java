package com.wwj.code.common.strategy;

import java.util.Map;

/**
 * 日志记录策略接口
 * 定义日志记录的标准接口，支持不同的日志记录策略
 * 
 * @author wwj
 * @since 1.0.0
 */
public interface LoggingStrategy {
    
    /**
     * 记录API请求开始日志
     * 
     * @param traceId 请求追踪ID
     * @param methodName 方法名
     * @param endpoint 端点路径
     * @param params 请求参数
     */
    void logApiRequestStart(String traceId, String methodName, String endpoint, Object... params);
    
    /**
     * 记录API请求成功日志
     * 
     * @param traceId 请求追踪ID
     * @param methodName 方法名
     * @param executionTime 执行时间（毫秒）
     * @param responseSize 响应大小
     */
    void logApiRequestSuccess(String traceId, String methodName, long executionTime, int responseSize);
    
    /**
     * 记录API请求失败日志
     * 
     * @param traceId 请求追踪ID
     * @param methodName 方法名
     * @param executionTime 执行时间（毫秒）
     * @param error 错误信息
     */
    void logApiRequestError(String traceId, String methodName, long executionTime, String error);
    
    /**
     * 记录API请求失败日志（带异常）
     * 
     * @param traceId 请求追踪ID
     * @param methodName 方法名
     * @param executionTime 执行时间（毫秒）
     * @param error 错误信息
     * @param exception 异常对象
     */
    void logApiRequestError(String traceId, String methodName, long executionTime, String error, Exception exception);
    
    /**
     * 记录业务操作开始日志
     * 
     * @param traceId 请求追踪ID
     * @param operation 操作描述
     * @param params 操作参数
     */
    void logBusinessOperationStart(String traceId, String operation, Object... params);
    
    /**
     * 记录业务操作成功日志
     * 
     * @param traceId 请求追踪ID
     * @param operation 操作描述
     * @param executionTime 执行时间（毫秒）
     * @param result 操作结果
     */
    void logBusinessOperationSuccess(String traceId, String operation, long executionTime, Object result);
    
    /**
     * 记录业务操作失败日志
     * 
     * @param traceId 请求追踪ID
     * @param operation 操作描述
     * @param executionTime 执行时间（毫秒）
     * @param error 错误信息
     */
    void logBusinessOperationError(String traceId, String operation, long executionTime, String error);
    
    /**
     * 记录性能监控日志
     * 
     * @param traceId 请求追踪ID
     * @param operation 操作描述
     * @param executionTime 执行时间（毫秒）
     * @param threshold 性能阈值（毫秒）
     */
    void logPerformance(String traceId, String operation, long executionTime, long threshold);
    
    /**
     * 记录调试信息日志
     * 
     * @param traceId 请求追踪ID
     * @param message 调试信息
     * @param data 调试数据
     */
    void logDebug(String traceId, String message, Object data);
    
    /**
     * 记录警告信息日志
     * 
     * @param traceId 请求追踪ID
     * @param message 警告信息
     * @param details 详细信息
     */
    void logWarning(String traceId, String message, Map<String, Object> details);
    
    /**
     * 记录错误信息日志
     * 
     * @param traceId 请求追踪ID
     * @param message 错误信息
     * @param exception 异常对象
     */
    void logError(String traceId, String message, Exception exception);
    
    /**
     * 记录系统事件日志
     * 
     * @param traceId 请求追踪ID
     * @param event 事件类型
     * @param description 事件描述
     * @param metadata 事件元数据
     */
    void logSystemEvent(String traceId, String event, String description, Map<String, Object> metadata);
    
    /**
     * 记录方法调用链日志
     * 
     * @param traceId 请求追踪ID
     * @param methodName 方法名
     * @param step 步骤描述
     * @param data 步骤数据
     */
    void logMethodStep(String traceId, String methodName, String step, Object data);
    
    /**
     * 记录MCP操作日志
     * 
     * @param operation 操作名称
     * @param details 操作详情
     */
    void logMcpOperation(String operation, String details);
    
    /**
     * 记录MCP错误日志
     * 
     * @param operation 操作名称
     * @param error 错误信息
     * @param throwable 异常对象
     */
    void logMcpError(String operation, String error, Throwable throwable);
    
    /**
     * 记录MCP警告日志
     * 
     * @param operation 操作名称
     * @param warning 警告信息
     */
    void logMcpWarning(String operation, String warning);
}

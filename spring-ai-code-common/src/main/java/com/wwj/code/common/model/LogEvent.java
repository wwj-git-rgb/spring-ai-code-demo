package com.wwj.code.common.model;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.util.JSONPObject;
import lombok.Builder;
import lombok.Data;

/**
 * 日志事件实体类
 * 包含事件类型和上下文信息
 * 遵循DAS-REST-API规则，使用强类型而非Map
 * 
 * @author wwj
 * @since 1.0.0
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LogEvent {
    
    /**
     * 事件类型
     */
    private String event;
    
    /**
     * 日志上下文
     */
    private LogContext context;
    
    /**
     * 方法名称
     */
    private String methodName;
    
    /**
     * 端点路径
     */
    private String endpoint;
    
    /**
     * 操作名称
     */
    private String operation;
    
    /**
     * 执行时间（毫秒）
     */
    private Long durationMs;
    
    /**
     * 响应大小
     */
    private Integer responseSize;
    
    /**
     * 错误信息
     */
    private String error;
    
    /**
     * 参数信息
     */
    private String params;
    
    /**
     * 结果信息
     */
    private String result;
    
    /**
     * 阈值信息
     */
    private Long threshold;
    
    /**
     * 消息内容
     */
    private String message;
    
    /**
     * 数据内容
     */
    private String data;
    
    /**
     * 详细信息
     */
    private String details;
    
    /**
     * 元数据
     */
    private String metadata;
    
    /**
     * 步骤信息
     */
    private String step;
    
    /**
     * 来源信息
     */
    private String source;
    
    /**
     * API Key信息
     */
    private String apiKey;
    
    /**
     * Base URL信息
     */
    private String baseUrl;
    
    /**
     * 创建API请求开始事件
     * 
     * @param methodName 方法名称
     * @param endpoint 端点路径
     * @param params 参数信息
     * @return LogEvent实例
     */
    public static LogEvent apiStart(String methodName, String endpoint, String params) {
        return LogEvent.builder()
                .event("api_start")
                .context(LogContext.fromMdc())
                .methodName(methodName)
                .endpoint(endpoint)
                .params(params)
                .build();
    }
    
    /**
     * 创建API请求成功事件
     * 
     * @param methodName 方法名称
     * @param durationMs 执行时间
     * @param responseSize 响应大小
     * @return LogEvent实例
     */
    public static LogEvent apiSuccess(String methodName, Long durationMs, Integer responseSize) {
        return LogEvent.builder()
                .event("api_success")
                .context(LogContext.fromMdc())
                .methodName(methodName)
                .durationMs(durationMs)
                .responseSize(responseSize)
                .build();
    }
    
    /**
     * 创建API请求错误事件
     * 
     * @param methodName 方法名称
     * @param durationMs 执行时间
     * @param error 错误信息
     * @return LogEvent实例
     */
    public static LogEvent apiError(String methodName, Long durationMs, String error) {
        return LogEvent.builder()
                .event("api_error")
                .context(LogContext.fromMdc())
                .methodName(methodName)
                .durationMs(durationMs)
                .error(error)
                .build();
    }
    
    /**
     * 创建业务操作开始事件
     * 
     * @param operation 操作名称
     * @param params 参数信息
     * @return LogEvent实例
     */
    public static LogEvent businessStart(String operation, String params) {
        return LogEvent.builder()
                .event("business_start")
                .context(LogContext.fromMdc())
                .operation(operation)
                .params(params)
                .build();
    }
    
    /**
     * 创建业务操作成功事件
     * 
     * @param operation 操作名称
     * @param durationMs 执行时间
     * @param result 结果信息
     * @return LogEvent实例
     */
    public static LogEvent businessSuccess(String operation, Long durationMs, String result) {
        return LogEvent.builder()
                .event("business_success")
                .context(LogContext.fromMdc())
                .operation(operation)
                .durationMs(durationMs)
                .result(result)
                .build();
    }
    
    /**
     * 创建业务操作错误事件
     * 
     * @param operation 操作名称
     * @param durationMs 执行时间
     * @param error 错误信息
     * @return LogEvent实例
     */
    public static LogEvent businessError(String operation, Long durationMs, String error) {
        return LogEvent.builder()
                .event("business_error")
                .context(LogContext.fromMdc())
                .operation(operation)
                .durationMs(durationMs)
                .error(error)
                .build();
    }
    
    /**
     * 创建MCP请求事件
     * 
     * @param uri URI路径
     * @param method HTTP方法
     * @return LogEvent实例
     */
    public static LogEvent mcpRequest(String uri, String method) {
        return LogEvent.builder()
                .event("mcp_request")
                .context(LogContext.fromMdc())
                .endpoint(uri)
                .methodName(method)
                .build();
    }
    
    /**
     * 创建API Key设置事件
     * 
     * @param source 来源
     * @param apiKey API Key
     * @param baseUrl Base URL
     * @return LogEvent实例
     */
    public static LogEvent apiKeySet(String source, String apiKey, String baseUrl) {
        return LogEvent.builder()
                .event("api_key_set")
                .context(LogContext.fromMdc())
                .source(source)
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .build();
    }

    @Override
    public String toString() {
        return JSONUtil.toJsonStr(this);
    }
}

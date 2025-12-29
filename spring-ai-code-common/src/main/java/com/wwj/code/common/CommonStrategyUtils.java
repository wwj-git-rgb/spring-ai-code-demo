package com.wwj.code.common;

import com.wwj.code.common.strategy.IdGenerationStrategy;
import com.wwj.code.common.strategy.LoggingStrategy;
import com.wwj.code.common.strategy.TimeStrategy;
import com.wwj.code.common.strategy.ValidationStrategy;
import com.wwj.code.common.utils.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 通用工具类门面
 * 使用策略模式整合所有工具方法，提供统一的API接口
 * 
 * 单例实现说明：
 * - 通过Spring管理的单例Bean保存策略实例（实例字段）
 * - 对外保持静态方法不变，静态方法内部委托到单例实例
 * - 通过SpringUtil在早期调用时兜底获取实例，避免初始化时序问题
 * 
 * @author wwj
 * @since 1.0.0
 */
@Slf4j
@Component
public class CommonStrategyUtils {
    
    private static volatile CommonStrategyUtils instance;
    
    private final IdGenerationStrategy idStrategy;
    private final LoggingStrategy loggingStrategy;
    private final TimeStrategy timeStrategy;
    private final ValidationStrategy validationStrategy;
    
    @Autowired
    public CommonStrategyUtils(IdGenerationStrategy idStrategy,
                               LoggingStrategy loggingStrategy,
                               TimeStrategy timeStrategy,
                               ValidationStrategy validationStrategy) {
        this.idStrategy = idStrategy;
        this.loggingStrategy = loggingStrategy;
        this.timeStrategy = timeStrategy;
        this.validationStrategy = validationStrategy;
        instance = this;
    }
    
    private static CommonStrategyUtils getInstance() {
        if (instance == null) {
            try {
                instance = SpringUtil.getBean(CommonStrategyUtils.class);
            } catch (Exception ex) {
                // 兜底失败时提示清晰错误，避免NPE
                throw new IllegalStateException("CommonStrategyUtils 尚未初始化，且无法从Spring上下文获取实例", ex);
            }
        }
        return instance;
    }
    
    // ==================== ID生成方法 ====================
    
    /**
     * 生成请求追踪ID
     * 
     * @return 追踪ID
     */
    public static String generateTraceId() {
        return getInstance().idStrategy.generateTraceId();
    }
    
    /**
     * 生成请求ID
     * 
     * @return 请求ID
     */
    public static String generateRequestId() {
        return getInstance().idStrategy.generateRequestId();
    }
    
    /**
     * 生成响应ID
     * 
     * @return 响应ID
     */
    public static String generateResponseId() {
        return getInstance().idStrategy.generateResponseId();
    }
    
    // ==================== 时间处理方法 ====================
    
    /**
     * 获取当前时间戳（毫秒）
     * 
     * @return 当前时间戳
     */
    public static Long getCurrentTimestamp() {
        return getInstance().timeStrategy.getCurrentTimestamp();
    }
    
    /**
     * 格式化当前时间
     * 
     * @return 格式化的时间字符串
     */
    public static String getCurrentTimeFormatted() {
        return getInstance().timeStrategy.getCurrentTimeFormatted();
    }
    
    /**
     * 格式化指定时间
     * 
     * @param dateTime 时间对象
     * @return 格式化的时间字符串
     */
    public static String formatTime(LocalDateTime dateTime) {
        return getInstance().timeStrategy.formatTime(dateTime);
    }
    
    // ==================== 数据验证方法 ====================
    
    /**
     * 验证纬度是否有效
     * 
     * @param latitude 纬度
     * @return 是否有效
     */
    public static boolean isValidLatitude(Double latitude) {
        return getInstance().validationStrategy.isValidLatitude(latitude);
    }
    
    /**
     * 验证经度是否有效
     * 
     * @param longitude 经度
     * @return 是否有效
     */
    public static boolean isValidLongitude(Double longitude) {
        return getInstance().validationStrategy.isValidLongitude(longitude);
    }
    
    /**
     * 验证坐标是否有效
     * 
     * @param latitude 纬度
     * @param longitude 经度
     * @return 是否有效
     */
    public static boolean isValidCoordinates(Double latitude, Double longitude) {
        return getInstance().validationStrategy.isValidCoordinates(latitude, longitude);
    }
    
    /**
     * 验证州代码是否有效（两字母美国州代码）
     * 
     * @param state 州代码
     * @return 是否有效
     */
    public static boolean isValidStateCode(String state) {
        return getInstance().validationStrategy.isValidStateCode(state);
    }
    
    /**
     * 验证用户名是否有效
     * 
     * @param username 用户名
     * @return 是否有效
     */
    public static boolean isValidUsername(String username) {
        return getInstance().validationStrategy.isValidUsername(username);
    }
    
    /**
     * 安全地获取字符串值
     * 
     * @param value 原始值
     * @return 安全的字符串值
     */
    public static String safeString(String value) {
        return getInstance().validationStrategy.safeString(value);
    }
    
    /**
     * 安全地获取字符串值，如果为空则返回默认值
     * 
     * @param value 原始值
     * @param defaultValue 默认值
     * @return 安全的字符串值
     */
    public static String safeString(String value, String defaultValue) {
        return getInstance().validationStrategy.safeString(value, defaultValue);
    }
    
    // ==================== 日志记录方法 ====================
    
    /**
     * 记录API请求开始日志
     * 
     * @param traceId 请求追踪ID
     * @param methodName 方法名
     * @param endpoint 端点路径
     * @param params 请求参数
     */
    public static void logApiRequestStart(String traceId, String methodName, String endpoint, Object... params) {
        getInstance().loggingStrategy.logApiRequestStart(traceId, methodName, endpoint, params);
    }
    
    /**
     * 记录API请求成功日志
     * 
     * @param traceId 请求追踪ID
     * @param methodName 方法名
     * @param executionTime 执行时间（毫秒）
     * @param responseSize 响应大小
     */
    public static void logApiRequestSuccess(String traceId, String methodName, long executionTime, int responseSize) {
        getInstance().loggingStrategy.logApiRequestSuccess(traceId, methodName, executionTime, responseSize);
    }
    
    /**
     * 记录API请求失败日志
     * 
     * @param traceId 请求追踪ID
     * @param methodName 方法名
     * @param executionTime 执行时间（毫秒）
     * @param error 错误信息
     */
    public static void logApiRequestError(String traceId, String methodName, long executionTime, String error) {
        getInstance().loggingStrategy.logApiRequestError(traceId, methodName, executionTime, error);
    }
    
    /**
     * 记录API请求失败日志（带异常）
     * 
     * @param traceId 请求追踪ID
     * @param methodName 方法名
     * @param executionTime 执行时间（毫秒）
     * @param error 错误信息
     * @param exception 异常对象
     */
    public static void logApiRequestError(String traceId, String methodName, long executionTime, String error, Exception exception) {
        getInstance().loggingStrategy.logApiRequestError(traceId, methodName, executionTime, error, exception);
    }
    
    /**
     * 记录业务操作开始日志
     * 
     * @param traceId 请求追踪ID
     * @param operation 操作描述
     * @param params 操作参数
     */
    public static void logBusinessOperationStart(String traceId, String operation, Object... params) {
        getInstance().loggingStrategy.logBusinessOperationStart(traceId, operation, params);
    }
    
    /**
     * 记录业务操作成功日志
     * 
     * @param traceId 请求追踪ID
     * @param operation 操作描述
     * @param executionTime 执行时间（毫秒）
     * @param result 操作结果
     */
    public static void logBusinessOperationSuccess(String traceId, String operation, long executionTime, Object result) {
        getInstance().loggingStrategy.logBusinessOperationSuccess(traceId, operation, executionTime, result);
    }
    
    /**
     * 记录业务操作失败日志
     * 
     * @param traceId 请求追踪ID
     * @param operation 操作描述
     * @param executionTime 执行时间（毫秒）
     * @param error 错误信息
     */
    public static void logBusinessOperationError(String traceId, String operation, long executionTime, String error) {
        getInstance().loggingStrategy.logBusinessOperationError(traceId, operation, executionTime, error);
    }
    
    /**
     * 记录性能监控日志
     * 
     * @param traceId 请求追踪ID
     * @param operation 操作描述
     * @param executionTime 执行时间（毫秒）
     * @param threshold 性能阈值（毫秒）
     */
    public static void logPerformance(String traceId, String operation, long executionTime, long threshold) {
        getInstance().loggingStrategy.logPerformance(traceId, operation, executionTime, threshold);
    }
    
    /**
     * 记录调试信息日志
     * 
     * @param traceId 请求追踪ID
     * @param message 调试信息
     * @param data 调试数据
     */
    public static void logDebug(String traceId, String message, Object data) {
        getInstance().loggingStrategy.logDebug(traceId, message, data);
    }
    
    /**
     * 记录警告信息日志
     * 
     * @param traceId 请求追踪ID
     * @param message 警告信息
     * @param details 详细信息
     */
    public static void logWarning(String traceId, String message, Map<String, Object> details) {
        getInstance().loggingStrategy.logWarning(traceId, message, details);
    }
    
    /**
     * 记录错误信息日志
     * 
     * @param traceId 请求追踪ID
     * @param message 错误信息
     * @param exception 异常对象
     */
    public static void logError(String traceId, String message, Exception exception) {
        getInstance().loggingStrategy.logError(traceId, message, exception);
    }
    
    /**
     * 记录系统事件日志
     * 
     * @param traceId 请求追踪ID
     * @param event 事件类型
     * @param description 事件描述
     * @param metadata 事件元数据
     */
    public static void logSystemEvent(String traceId, String event, String description, Map<String, Object> metadata) {
        getInstance().loggingStrategy.logSystemEvent(traceId, event, description, metadata);
    }
    
    /**
     * 记录方法调用链日志
     * 
     * @param traceId 请求追踪ID
     * @param methodName 方法名
     * @param step 步骤描述
     * @param data 步骤数据
     */
    public static void logMethodStep(String traceId, String methodName, String step, Object data) {
        getInstance().loggingStrategy.logMethodStep(traceId, methodName, step, data);
    }
    
    /**
     * 记录MCP操作日志
     * 
     * @param operation 操作名称
     * @param details 操作详情
     */
    public static void logMcpOperation(String operation, String details) {
        getInstance().loggingStrategy.logMcpOperation(operation, details);
    }
    
    /**
     * 记录MCP错误日志
     * 
     * @param operation 操作名称
     * @param error 错误信息
     * @param throwable 异常对象
     */
    public static void logMcpError(String operation, String error, Throwable throwable) {
        getInstance().loggingStrategy.logMcpError(operation, error, throwable);
    }
    
    /**
     * 记录MCP警告日志
     * 
     * @param operation 操作名称
     * @param warning 警告信息
     */
    public static void logMcpWarning(String operation, String warning) {
        getInstance().loggingStrategy.logMcpWarning(operation, warning);
    }
    
    // ==================== MDC上下文管理方法 ====================
    
    /**
     * 设置MDC上下文
     * 
     * @param traceId 追踪ID
     * @param requestId 请求ID
     */
    public static void setMdcContext(String traceId, String requestId) {
        org.slf4j.MDC.put("traceId", traceId);
        org.slf4j.MDC.put("requestId", requestId);
    }
    
    /**
     * 设置MDC上下文（带用户信息）
     * 
     * @param traceId 追踪ID
     * @param requestId 请求ID
     * @param userId 用户ID
     */
    public static void setMdcContext(String traceId, String requestId, String userId) {
        setMdcContext(traceId, requestId);
        if (userId != null) {
            org.slf4j.MDC.put("userId", userId);
        }
    }
    
    /**
     * 设置MDC上下文（完整信息）
     * 
     * @param traceId 追踪ID
     * @param requestId 请求ID
     * @param userId 用户ID
     * @param clientIp 客户端IP
     * @param userAgent 用户代理
     * @param requestUri 请求URI
     * @param requestMethod 请求方法
     */
    public static void setMdcContext(String traceId, String requestId, String userId, 
                                   String clientIp, String userAgent, String requestUri, String requestMethod) {
        setMdcContext(traceId, requestId, userId);
        
        if (clientIp != null) {
            org.slf4j.MDC.put("clientIp", clientIp);
        }
        if (userAgent != null) {
            org.slf4j.MDC.put("userAgent", userAgent);
        }
        if (requestUri != null) {
            org.slf4j.MDC.put("requestUri", requestUri);
        }
        if (requestMethod != null) {
            org.slf4j.MDC.put("requestMethod", requestMethod);
        }
    }
    
    /**
     * 清除MDC上下文
     */
    public static void clearMdcContext() {
        org.slf4j.MDC.clear();
    }
}

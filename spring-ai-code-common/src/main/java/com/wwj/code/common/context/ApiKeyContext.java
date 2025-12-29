package com.wwj.code.common.context;

import com.alibaba.ttl.TransmittableThreadLocal;
import lombok.extern.slf4j.Slf4j;

/**
 * API Key上下文管理类
 * 提供线程安全的API Key和baseUrl存储和获取功能
 * 用于在MCP工具执行过程中传递API Key和服务器地址
 * 
 * @author wwj
 * @since 1.0.0
 */
@Slf4j
public class ApiKeyContext {
    

    
    /**
     * 线程本地存储，用于存储当前线程的API Key数据
     * 使用TransmittableThreadLocal确保异步线程池和子线程可以继承父线程的数据
     */
    private static final TransmittableThreadLocal<ApiKeyData> CONTEXT_HOLDER = new TransmittableThreadLocal<>();
    
    /**
     * 设置当前线程的API Key和baseUrl
     * 
     * @param apiKey API Key值
     * @param baseUrl baseUrl值
     */
    public static void setCurrentData(String apiKey, String baseUrl) {
        ApiKeyData data = new ApiKeyData(apiKey, baseUrl);
        CONTEXT_HOLDER.set(data);
        log.debug("设置当前线程API Key数据 - API Key: {}, baseUrl: {}", 
                data.getMaskedApiKey(), data.getBaseUrl());
    }
    
    /**
     * 设置当前线程的API Key
     * 
     * @param apiKey API Key值
     */
    public static void setCurrentApiKey(String apiKey) {
        ApiKeyData currentData = CONTEXT_HOLDER.get();
        if (currentData == null) {
            currentData = new ApiKeyData(apiKey, null);
        } else {
            currentData.setApiKey(apiKey);
            currentData.setTimestamp(System.currentTimeMillis());
        }
        CONTEXT_HOLDER.set(currentData);
        log.debug("设置当前线程API Key: {}", maskApiKey(apiKey));
    }
    
    /**
     * 设置当前线程的baseUrl
     * 
     * @param baseUrl baseUrl值
     */
    public static void setCurrentBaseUrl(String baseUrl) {
        ApiKeyData currentData = CONTEXT_HOLDER.get();
        if (currentData == null) {
            currentData = new ApiKeyData(null, baseUrl);
        } else {
            currentData.setBaseUrl(baseUrl);
            currentData.setTimestamp(System.currentTimeMillis());
        }
        CONTEXT_HOLDER.set(currentData);
        log.debug("设置当前线程baseUrl: {}", baseUrl);
    }
    
    /**
     * 获取当前线程的API Key数据
     * 
     * @return 当前线程的API Key数据，如果未设置则返回null
     */
    public static ApiKeyData getCurrentData() {
        return CONTEXT_HOLDER.get();
    }
    
    /**
     * 获取当前线程的API Key
     * 
     * @return 当前线程的API Key，如果未设置则返回null
     */
    public static String getCurrentApiKey() {
        ApiKeyData data = CONTEXT_HOLDER.get();
        if (data != null && data.hasValidApiKey()) {
            log.debug("获取当前线程API Key: {}", data.getMaskedApiKey());
            return data.getApiKey();
        }
        return null;
    }
    
    /**
     * 获取当前线程的baseUrl
     * 
     * @return 当前线程的baseUrl，如果未设置则返回null
     */
    public static String getCurrentBaseUrl() {
        ApiKeyData data = CONTEXT_HOLDER.get();
        if (data != null && data.hasValidBaseUrl()) {
            log.debug("获取当前线程baseUrl: {}", data.getBaseUrl());
            return data.getBaseUrl();
        }
        return null;
    }
    
    /**
     * 清除当前线程的所有上下文数据
     * 应该在请求处理完成后调用，防止内存泄漏
     */
    public static void clearAll() {
        ApiKeyData data = CONTEXT_HOLDER.get();
        if (data != null) {
            log.debug("清除当前线程API Key数据 - API Key: {}, baseUrl: {}", 
                    data.getMaskedApiKey(), data.getBaseUrl());
        }
        CONTEXT_HOLDER.remove();
    }
    
    /**
     * 清除当前线程的API Key
     */
    public static void clearCurrentApiKey() {
        ApiKeyData data = CONTEXT_HOLDER.get();
        if (data != null) {
            String oldApiKey = data.getApiKey();
            data.setApiKey(null);
            data.setTimestamp(System.currentTimeMillis());
            log.debug("清除当前线程API Key: {}", maskApiKey(oldApiKey));
        }
    }
    
    /**
     * 清除当前线程的baseUrl
     */
    public static void clearCurrentBaseUrl() {
        ApiKeyData data = CONTEXT_HOLDER.get();
        if (data != null) {
            String oldBaseUrl = data.getBaseUrl();
            data.setBaseUrl(null);
            data.setTimestamp(System.currentTimeMillis());
            log.debug("清除当前线程baseUrl: {}", oldBaseUrl);
        }
    }
    
    /**
     * 检查当前线程是否设置了API Key
     * 
     * @return 如果设置了API Key则返回true，否则返回false
     */
    public static boolean hasApiKey() {
        ApiKeyData data = CONTEXT_HOLDER.get();
        return data != null && data.hasValidApiKey();
    }
    
    /**
     * 检查当前线程是否设置了baseUrl
     * 
     * @return 如果设置了baseUrl则返回true，否则返回false
     */
    public static boolean hasBaseUrl() {
        ApiKeyData data = CONTEXT_HOLDER.get();
        return data != null && data.hasValidBaseUrl();
    }
    
    /**
     * 检查当前线程是否设置了任何数据
     * 
     * @return 如果设置了任何数据则返回true，否则返回false
     */
    public static boolean hasData() {
        ApiKeyData data = CONTEXT_HOLDER.get();
        return data != null && (data.hasValidApiKey() || data.hasValidBaseUrl());
    }
    
    /**
     * 获取API Key的掩码版本，用于日志输出
     * 只显示前4位和后4位，中间用*替代
     * 
     * @param apiKey 原始API Key
     * @return 掩码后的API Key
     */
    private static String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() <= 8) {
            return "***";
        }
        return apiKey.substring(0, 4) + "****" + apiKey.substring(apiKey.length() - 4);
    }
    
    /**
     * 私有构造函数，防止实例化
     */
    private ApiKeyContext() {
        throw new UnsupportedOperationException("ApiKeyContext是工具类，不能实例化");
    }
}

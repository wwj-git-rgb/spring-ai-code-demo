package com.wwj.code.common.context;

import lombok.Data;

/**
 * API Key上下文数据实体
 */
@Data
public class ApiKeyData {
    /**
     * API Key值
     */
    private String apiKey;

    /**
     * 服务器基础URL
     */
    private String baseUrl;

    /**
     * 创建时间戳
     */
    private long timestamp;

    public ApiKeyData(String apiKey, String baseUrl) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 检查API Key是否有效
     */
    public boolean hasValidApiKey() {
        return apiKey != null && !apiKey.trim().isEmpty();
    }

    /**
     * 检查baseUrl是否有效
     */
    public boolean hasValidBaseUrl() {
        return baseUrl != null && !baseUrl.trim().isEmpty();
    }

    /**
     * 获取API Key的掩码版本
     */
    public String getMaskedApiKey() {
        if (apiKey == null || apiKey.length() <= 8) {
            return "***";
        }
        return apiKey.substring(0, 4) + "****" + apiKey.substring(apiKey.length() - 4);
    }
}
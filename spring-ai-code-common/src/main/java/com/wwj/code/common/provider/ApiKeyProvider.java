package com.wwj.code.common.provider;

/**
 * API Key提供者接口
 * 定义获取API Key的能力，支持多种API Key来源
 * 
 * @author wwj
 * @since 1.0.0
 */
public interface ApiKeyProvider {
    
    /**
     * 获取API Key
     * 
     * @return API Key值，如果无法获取则返回null
     */
    String getApiKey();
    
    /**
     * 检查是否能够提供API Key
     * 
     * @return 如果能够提供API Key则返回true，否则返回false
     */
    boolean canProvideApiKey();
    
    /**
     * 获取API Key提供者的名称
     * 
     * @return 提供者名称
     */
    String getProviderName();
}


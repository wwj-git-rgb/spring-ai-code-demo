package com.wwj.code.common.provider;

import com.wwj.code.common.context.ApiKeyContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 上下文API Key提供者
 * 从线程上下文中获取API Key，适用于SSE长连接场景
 * 
 * @author wwj
 * @since 1.0.0
 */
@Slf4j
@Component
public class ContextApiKeyProvider implements ApiKeyProvider {
    
    @Override
    public String getApiKey() {
        String apiKey = ApiKeyContext.getCurrentApiKey();
        if (apiKey != null) {
            log.debug("从上下文获取到API Key: {}", maskApiKey(apiKey));
        } else {
            log.debug("上下文中未找到API Key");
        }
        return apiKey;
    }
    
    @Override
    public boolean canProvideApiKey() {
        return ApiKeyContext.hasApiKey();
    }
    
    @Override
    public String getProviderName() {
        return "ContextApiKeyProvider";
    }
    
    /**
     * 获取API Key的掩码版本，用于日志输出
     * 
     * @param apiKey 原始API Key
     * @return 掩码后的API Key
     */
    private String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() <= 8) {
            return "***";
        }
        return apiKey.substring(0, 4) + "****" + apiKey.substring(apiKey.length() - 4);
    }
}

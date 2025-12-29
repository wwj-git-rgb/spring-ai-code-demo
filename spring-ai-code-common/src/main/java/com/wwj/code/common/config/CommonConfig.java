package com.wwj.code.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ComponentScan;

/**
 * 通用组件配置类
 * 自动扫描和注册所有通用组件
 * 
 * @author wwj
 * @since 1.0.0
 */
@Configuration
@ComponentScan(basePackages = {
    "com.wwj.code.common.**"    // 扫描common模块的所有包
})
public class CommonConfig {

    /**
     * 通用组件包路径说明
     * 
     * 自动扫描以下组件：
     * 
     * Config Components (com.wwj.code.common.config.*):
     * - ApiKeyConfiguration: API Key拦截器配置
     * - 其他配置类
     * 
     * Interceptor Components (com.wwj.code.common.interceptor.*):
     * - ApiKeyRequestInterceptor: API Key请求拦截器
     * - 其他拦截器
     * 
     * Context Components (com.wwj.code.common.context.*):
     * - ApiKeyContext: API Key上下文管理
     * - 其他上下文类
     * 
     * Util Components (com.wwj.code.common.util.*):
     * - 工具类
     * - 辅助方法
     * 
     * Provider Components (com.wwj.code.common.provider.*):
     * - ApiKeyProvider: API Key提供者接口
     * - ContextApiKeyProvider: 上下文API Key提供者实现
     * - 其他提供者组件
     */
}

package com.wwj.code.common.strategy;

/**
 * ID生成策略接口
 * 定义ID生成的标准接口，支持不同的ID生成策略
 * 
 * @author wwj
 * @since 1.0.0
 */
public interface IdGenerationStrategy {
    
    /**
     * 生成请求追踪ID
     * 
     * @return 追踪ID
     */
    String generateTraceId();
    
    /**
     * 生成请求ID
     * 
     * @return 请求ID
     */
    String generateRequestId();
    
    /**
     * 生成响应ID
     * 
     * @return 响应ID
     */
    String generateResponseId();
}

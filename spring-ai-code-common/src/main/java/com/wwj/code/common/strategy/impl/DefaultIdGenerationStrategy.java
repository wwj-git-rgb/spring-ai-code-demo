package com.wwj.code.common.strategy.impl;

import com.wwj.code.common.strategy.IdGenerationStrategy;
import org.springframework.stereotype.Component;

/**
 * 默认ID生成策略实现
 * 使用时间戳和线程ID生成唯一标识符
 * 
 * @author wwj
 * @since 1.0.0
 */
@Component
public class DefaultIdGenerationStrategy implements IdGenerationStrategy {
    
    @Override
    public String generateTraceId() {
        return "trace_" + System.currentTimeMillis() + "_" + Thread.currentThread().getId();
    }
    
    @Override
    public String generateRequestId() {
        return "req_" + System.currentTimeMillis() + "_" + Thread.currentThread().getId();
    }
    
    @Override
    public String generateResponseId() {
        return "resp_" + System.currentTimeMillis() + "_" + Thread.currentThread().getId();
    }
}

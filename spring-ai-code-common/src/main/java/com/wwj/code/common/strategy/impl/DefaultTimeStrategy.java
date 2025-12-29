package com.wwj.code.common.strategy.impl;

import com.wwj.code.common.strategy.TimeStrategy;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 默认时间处理策略实现
 * 使用标准时间格式处理时间相关操作
 * 
 * @author wwj
 * @since 1.0.0
 */
@Component
public class DefaultTimeStrategy implements TimeStrategy {
    
    /**
     * 默认时间格式
     */
    private static final String DEFAULT_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    
    @Override
    public Long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }
    
    @Override
    public String getCurrentTimeFormatted() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(DEFAULT_TIME_FORMAT));
    }
    
    @Override
    public String formatTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        return dateTime.format(DateTimeFormatter.ofPattern(DEFAULT_TIME_FORMAT));
    }
    
    @Override
    public String getDefaultTimeFormat() {
        return DEFAULT_TIME_FORMAT;
    }
}

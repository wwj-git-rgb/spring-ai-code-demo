package com.wwj.code.common.strategy;

import java.time.LocalDateTime;

/**
 * 时间处理策略接口
 * 定义时间处理的标准接口，支持不同的时间处理策略
 * 
 * @author wwj
 * @since 1.0.0
 */
public interface TimeStrategy {
    
    /**
     * 获取当前时间戳（毫秒）
     * 
     * @return 当前时间戳
     */
    Long getCurrentTimestamp();
    
    /**
     * 格式化当前时间
     * 
     * @return 格式化的时间字符串
     */
    String getCurrentTimeFormatted();
    
    /**
     * 格式化指定时间
     * 
     * @param dateTime 时间对象
     * @return 格式化的时间字符串
     */
    String formatTime(LocalDateTime dateTime);
    
    /**
     * 获取默认时间格式
     * 
     * @return 默认时间格式字符串
     */
    String getDefaultTimeFormat();
}

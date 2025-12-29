package com.wwj.code.common.strategy;

/**
 * 数据验证策略接口
 * 定义数据验证的标准接口，支持不同的验证策略
 * 
 * @author wwj
 * @since 1.0.0
 */
public interface ValidationStrategy {
    
    /**
     * 验证纬度是否有效
     * 
     * @param latitude 纬度
     * @return 是否有效
     */
    boolean isValidLatitude(Double latitude);
    
    /**
     * 验证经度是否有效
     * 
     * @param longitude 经度
     * @return 是否有效
     */
    boolean isValidLongitude(Double longitude);
    
    /**
     * 验证坐标是否有效
     * 
     * @param latitude 纬度
     * @param longitude 经度
     * @return 是否有效
     */
    boolean isValidCoordinates(Double latitude, Double longitude);
    
    /**
     * 验证州代码是否有效（两字母美国州代码）
     * 
     * @param state 州代码
     * @return 是否有效
     */
    boolean isValidStateCode(String state);
    
    /**
     * 验证用户名是否有效
     * 
     * @param username 用户名
     * @return 是否有效
     */
    boolean isValidUsername(String username);
    
    /**
     * 安全地获取字符串值
     * 
     * @param value 原始值
     * @return 安全的字符串值
     */
    String safeString(String value);
    
    /**
     * 安全地获取字符串值，如果为空则返回默认值
     * 
     * @param value 原始值
     * @param defaultValue 默认值
     * @return 安全的字符串值
     */
    String safeString(String value, String defaultValue);
}

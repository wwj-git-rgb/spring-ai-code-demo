package com.wwj.code.common.strategy.impl;

import com.wwj.code.common.strategy.ValidationStrategy;
import org.springframework.stereotype.Component;

/**
 * 默认数据验证策略实现
 * 提供基本的数据验证功能
 * 
 * @author wwj
 * @since 1.0.0
 */
@Component
public class DefaultValidationStrategy implements ValidationStrategy {
    
    @Override
    public boolean isValidLatitude(Double latitude) {
        return latitude != null && latitude >= -90.0 && latitude <= 90.0;
    }
    
    @Override
    public boolean isValidLongitude(Double longitude) {
        return longitude != null && longitude >= -180.0 && longitude <= 180.0;
    }
    
    @Override
    public boolean isValidCoordinates(Double latitude, Double longitude) {
        return isValidLatitude(latitude) && isValidLongitude(longitude);
    }
    
    @Override
    public boolean isValidStateCode(String state) {
        if (state == null || state.trim().isEmpty()) {
            return false;
        }
        String trimmedState = state.trim().toUpperCase();
        return trimmedState.length() == 2 && trimmedState.matches("[A-Z]{2}");
    }
    
    @Override
    public boolean isValidUsername(String username) {
        return username != null && !username.trim().isEmpty() && username.length() <= 50;
    }
    
    @Override
    public String safeString(String value) {
        return value != null ? value.trim() : "";
    }
    
    @Override
    public String safeString(String value, String defaultValue) {
        String safeValue = safeString(value);
        return safeValue.isEmpty() ? defaultValue : safeValue;
    }
}

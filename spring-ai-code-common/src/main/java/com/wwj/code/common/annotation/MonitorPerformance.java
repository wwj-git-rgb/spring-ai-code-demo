package com.wwj.code.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 性能监控注解
 * 用于标记需要监控执行时间的方法
 * 
 * @author wwj
 * @since 1.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface MonitorPerformance {
    
    /**
     * 性能阈值（毫秒）
     * 超过此阈值将记录警告日志
     * 
     * @return 性能阈值
     */
    long threshold() default 3000;
    
    /**
     * 方法描述
     * 
     * @return 方法描述
     */
    String description() default "";
    
    /**
     * 是否记录详细性能信息
     * 
     * @return true表示记录详细信息
     */
    boolean detailed() default true;
}

package com.wwj.code.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 日志操作注解
 * 用于标记需要自动记录日志的方法
 * 支持JSON格式输出和多种配置选项
 * 
 * @author wwj
 * @since 1.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogOperation {
    
    /**
     * 操作描述
     * 
     * @return 操作描述
     */
    String value() default "";
    
    /**
     * 是否记录方法参数
     * 
     * @return true表示记录参数
     */
    boolean logParams() default true;
    
    /**
     * 是否记录方法返回值
     * 
     * @return true表示记录返回值
     */
    boolean logResult() default true;
    
    /**
     * 日志级别
     * 
     * @return 日志级别
     */
    String level() default "INFO";
    
    /**
     * 是否使用JSON格式输出
     * 
     * @return true表示使用JSON格式
     */
    boolean jsonFormat() default true;
    
    /**
     * 是否包含MDC上下文信息
     * 
     * @return true表示包含MDC上下文
     */
    boolean includeMdc() default true;
    
    /**
     * 操作类型
     * 
     * @return 操作类型
     */
    String operationType() default "business";
    
    /**
     * 是否记录执行时间
     * 
     * @return true表示记录执行时间
     */
    boolean logExecutionTime() default true;
}

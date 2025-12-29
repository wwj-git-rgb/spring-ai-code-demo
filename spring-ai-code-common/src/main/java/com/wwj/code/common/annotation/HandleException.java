package com.wwj.code.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 异常处理注解
 * 用于标记需要统一异常处理的方法
 * 
 * @author wwj
 * @since 1.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface HandleException {
    
    /**
     * 异常处理描述
     * 
     * @return 异常处理描述
     */
    String value() default "";
    
    /**
     * 包含的异常类型
     * 只处理指定的异常类型
     * 
     * @return 包含的异常类型数组
     */
    Class<? extends Exception>[] include() default {};
    
    /**
     * 排除的异常类型
     * 不处理指定的异常类型
     * 
     * @return 排除的异常类型数组
     */
    Class<? extends Exception>[] exclude() default {};
    
    /**
     * 是否重新抛出异常
     * 
     * @return true表示重新抛出异常
     */
    boolean rethrow() default true;
}

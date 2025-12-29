package com.wwj.code.common.aspect;

import com.wwj.code.common.CommonStrategyUtils;
import com.wwj.code.common.annotation.HandleException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * 异常处理切面
 * 支持两种触发方式：
 * 1) 方法标注 @HandleException
 * 2) 包路径扫描（service/client 包下的公共方法）
 */
@Slf4j
@Aspect
@Component
public class ExceptionHandlingAspect {

    @Pointcut("@annotation(com.wwj.code.common.annotation.HandleException)")
    public void annotatedHandleException() {}

    @Pointcut("execution(public * com.wwj.code..service..*.*(..)) || execution(public * com.wwj.code..client..*.*(..))")
    public void packageTargets() {}

    @AfterThrowing(pointcut = "annotatedHandleException() || packageTargets()", throwing = "exception")
    public void handleMethodException(JoinPoint joinPoint, Throwable exception) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        HandleException handleException = method.getAnnotation(HandleException.class);

        String methodName = method.getName();
        String className = method.getDeclaringClass().getSimpleName();
        String description = (handleException != null && !handleException.value().isEmpty())
                ? handleException.value() : className + "." + methodName;

        String mdcTraceId = org.slf4j.MDC.get("traceId");
        String traceId = (mdcTraceId != null && !mdcTraceId.isEmpty()) ? mdcTraceId : CommonStrategyUtils.generateTraceId();

        boolean shouldHandle = (handleException == null) || shouldHandleException(exception, handleException);
        boolean rethrow = (handleException != null) && handleException.rethrow();

        if (shouldHandle) {
            // 区分Exception和Error的处理
            if (exception instanceof Exception) {
                CommonStrategyUtils.logError(traceId, description, (Exception) exception);
            } else {
                // 对于Error类型，使用logMcpError方法（支持Throwable）
                CommonStrategyUtils.logMcpError(description, exception.getMessage(), exception);
            }
            String operation = String.format("%s.%s", className, methodName);
            CommonStrategyUtils.logMethodStep(traceId, operation, "异常处理",
                    String.format("异常类型: %s, 异常信息: %s", exception.getClass().getSimpleName(), exception.getMessage()));
        }

        if (rethrow) {
            throw exception;
        }
    }

    private boolean shouldHandleException(Throwable exception, HandleException handleException) {
        Class<? extends Exception>[] include = handleException.include();
        Class<? extends Exception>[] exclude = handleException.exclude();

        if (include.length > 0) {
            return Arrays.stream(include).anyMatch(type -> type.isInstance(exception));
        }

        if (exclude.length > 0) {
            return Arrays.stream(exclude).noneMatch(type -> type.isInstance(exception));
        }

        return true;
    }
}

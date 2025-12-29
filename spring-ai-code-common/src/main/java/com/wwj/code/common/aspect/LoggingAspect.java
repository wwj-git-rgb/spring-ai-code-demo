package com.wwj.code.common.aspect;

import com.wwj.code.common.CommonStrategyUtils;
import com.wwj.code.common.annotation.LogOperation;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * 日志记录切面
 * 支持两种触发方式：
 * 1) 方法标注 @LogOperation
 * 2) 包路径扫描（service/client 包下的公共方法）
 */
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    @Pointcut("@annotation(com.wwj.code.common.annotation.LogOperation)")
    public void annotatedLogOperation() {}

    @Pointcut("(execution(public * com.wwj.code..service..*.*(..)) || execution(public * com.wwj.code..client..*.*(..))) && !execution(public * com.wwj.code..service..filter..*.*(..))")
    public void packageTargets() {}

    /**
     * 环绕通知：注解或包扫描命中即记录日志
     */
    @Around("annotatedLogOperation() || packageTargets()")
    public Object logMethodExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        LogOperation logOperation = method.getAnnotation(LogOperation.class);

        String methodName = method.getName();
        String className = method.getDeclaringClass().getSimpleName();
        String defaultOperation = className + "." + methodName;
        String operation = (logOperation != null && !logOperation.value().isEmpty()) ? logOperation.value() : defaultOperation;

        String mdcTraceId = org.slf4j.MDC.get("traceId");
        String traceId = (mdcTraceId != null && !mdcTraceId.isEmpty()) ? mdcTraceId : CommonStrategyUtils.generateTraceId();

        boolean logParams = logOperation != null ? logOperation.logParams() : false;
        boolean logResult = logOperation != null ? logOperation.logResult() : false;

        if (logParams) {
            String params = Arrays.toString(joinPoint.getArgs());
            CommonStrategyUtils.logBusinessOperationStart(traceId, operation, params);
        } else {
            CommonStrategyUtils.logBusinessOperationStart(traceId, operation);
        }

        long startTime = System.currentTimeMillis();
        Object result = null;
        Exception exception = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            long executionTime = System.currentTimeMillis() - startTime;
            if (exception != null) {
                CommonStrategyUtils.logBusinessOperationError(traceId, operation, executionTime, exception.getMessage());
            } else {
                if (logResult) {
                    CommonStrategyUtils.logBusinessOperationSuccess(traceId, operation, executionTime, result);
                } else {
                    CommonStrategyUtils.logBusinessOperationSuccess(traceId, operation, executionTime, null);
                }
            }
        }
    }
}

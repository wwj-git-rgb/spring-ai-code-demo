package com.wwj.code.common.aspect;

import com.wwj.code.common.CommonStrategyUtils;
import com.wwj.code.common.annotation.MonitorPerformance;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 性能监控切面
 * 支持两种触发方式：
 * 1) 方法标注 @MonitorPerformance
 * 2) 包路径扫描（service/client 包下的公共方法）
 */
@Slf4j
@Aspect
@Component
public class PerformanceAspect {

    @Pointcut("@annotation(com.wwj.code.common.annotation.MonitorPerformance)")
    public void annotatedPerformance() {}

    @Pointcut("execution(public * com.wwj.code..service..*.*(..)) || execution(public * com.wwj.code..client..*.*(..))")
    public void packageTargets() {}

    @Around("annotatedPerformance() || packageTargets()")
    public Object monitorMethodPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        MonitorPerformance monitorPerformance = method.getAnnotation(MonitorPerformance.class);

        String methodName = method.getName();
        String className = method.getDeclaringClass().getSimpleName();
        String defaultDescription = className + "." + methodName;
        long defaultThreshold = 1000L;

        String description = (monitorPerformance != null && !monitorPerformance.description().isEmpty())
                ? monitorPerformance.description() : defaultDescription;
        long threshold = (monitorPerformance != null) ? monitorPerformance.threshold() : defaultThreshold;
        boolean detailed = (monitorPerformance != null) && monitorPerformance.detailed();

        String traceId = CommonStrategyUtils.generateTraceId();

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

            CommonStrategyUtils.logPerformance(traceId, description, executionTime, threshold);

            if (detailed) {
                String operation = String.format("%s.%s", className, methodName);
                CommonStrategyUtils.logMethodStep(traceId, operation, "性能监控",
                        String.format("执行时间: %dms, 阈值: %dms", executionTime, threshold));
            }
        }
    }
}

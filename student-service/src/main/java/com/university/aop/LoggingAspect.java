package com.university.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Pointcut("execution(* com.university.service.*.*(..))")
    public void serviceMethods() {}

    @Pointcut("execution(* com.university.controller.*.*(..))")
    public void controllerMethods() {}

    @Before("controllerMethods()")
    public void logRequest(JoinPoint jp) {
        log.info("→ [{}] called", jp.getSignature().toShortString());
    }

    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void logSuccess(JoinPoint jp, Object result) {
        log.info("✓ [{}] completed successfully", jp.getSignature().getName());
    }

    @AfterThrowing(pointcut = "serviceMethods()", throwing = "ex")
    public void logError(JoinPoint jp, Throwable ex) {
        log.error("✗ [{}] threw: {}", jp.getSignature().getName(), ex.getMessage());
    }

    @Around("serviceMethods()")
    public Object measureTime(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = pjp.proceed();
        log.info("⏱ [{}] in {}ms", pjp.getSignature().getName(), System.currentTimeMillis() - start);
        return result;
    }
}

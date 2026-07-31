package com.fintrack.customer.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.After;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * AOP Logging Aspect for cross-cutting logging concerns.
 * Mirrors the LoggingAspect from Week 2 LibraryManagement exercise.
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    @Before("execution(* com.fintrack.customer.service.*.*(..))")
    public void logBefore() {
        log.info("[AOP] Service method execution started");
    }

    @After("execution(* com.fintrack.customer.service.*.*(..))")
    public void logAfter() {
        log.info("[AOP] Service method execution completed");
    }

    @Around("execution(* com.fintrack.customer.service.*.*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long duration = System.currentTimeMillis() - start;
        log.info("[AOP] {} executed in {}ms", joinPoint.getSignature().toShortString(), duration);
        return result;
    }
}

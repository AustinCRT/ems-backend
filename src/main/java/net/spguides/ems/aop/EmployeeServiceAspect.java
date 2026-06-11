package net.spguides.ems.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class EmployeeServiceAspect {

    @Pointcut("execution(* net.spguides.ems.service.impl.EmployeeServiceImpl.*(..))")
    public void employeeServiceMethods() {}

    @Before("employeeServiceMethods()")
    public void logBefore(JoinPoint joinPoint) {
        log.info("Before method: {} with args: {}",
                joinPoint.getSignature().toShortString(),
                joinPoint.getArgs());
    }

    @AfterReturning(pointcut = "employeeServiceMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.info("AfterReturning method: {} returned: {}",
                joinPoint.getSignature().toShortString(), result);
    }

    @AfterThrowing(pointcut = "employeeServiceMethods()", throwing = "ex")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable ex) {
        log.error("AfterThrowing method: {} threw: {}",
                joinPoint.getSignature().toShortString(), ex.getMessage());
    }

    @After("employeeServiceMethods()")
    public void logAfter(JoinPoint joinPoint) {
        log.info("After (finally) method: {}", joinPoint.getSignature().toShortString());
    }

    @Around("employeeServiceMethods()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().toShortString();
        long start = System.currentTimeMillis();
        log.info("Around-before method: {}", method);
        try {
            Object result = joinPoint.proceed();
            long elapsed = System.currentTimeMillis() - start;
            log.info("Around-after method: {} executed in {} ms", method, elapsed);
            return result;
        } catch (Throwable t) {
            long elapsed = System.currentTimeMillis() - start;
            log.error("Around-exception method: {} failed after {} ms: {}", method, elapsed, t.getMessage());
            throw t;
        }
    }
}


package com.twg.springbootpractise.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log =
            LoggerFactory.getLogger(LoggingAspect.class);

    @Before("execution(* *..service..*.*(..))")
    public void logBefore() {
        log.info("Method execution started");
    }

    @After("execution(* *..service..*.*(..))")
    public void logAfter() {
        log.info("Method execution completed");
    }

    @Around("execution(* *..service..*.*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint)
            throws Throwable {

        long startTime = System.currentTimeMillis();

        log.info("Method started: {}", joinPoint.getSignature());

        try {
            return joinPoint.proceed();
        } finally {
            long endTime = System.currentTimeMillis();

            log.info(
                    "Execution time: {} ms",
                    endTime - startTime
            );
        }
    }

    @AfterThrowing(
        pointcut = "execution(* *..service..*.*(..))",
        throwing = "exception"
    )
    public void logException(Exception exception) {
        log.error("Exception occurred: ", exception);
    }
}

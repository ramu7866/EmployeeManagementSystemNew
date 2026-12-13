
package com.twg.springbootpractise.aspect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.Test;

class LoggingAspectTest {

    private final LoggingAspect loggingAspect = new LoggingAspect();

    @Test
    void testLogBefore() {
        loggingAspect.logBefore();
    }

    @Test
    void testLogAfter() {
        loggingAspect.logAfter();
    }

    @Test
    void testLogExecutionTime() throws Throwable {

        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);

        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.proceed()).thenReturn("Success");

        Object result = loggingAspect.logExecutionTime(joinPoint);

        assertEquals("Success", result);

        verify(joinPoint, times(1)).getSignature();
        verify(joinPoint, times(1)).proceed();
        verifyNoMoreInteractions(joinPoint);
    }

    @Test
    void testLogExecutionTimeWhenExceptionOccurs() throws Throwable {

        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);

        RuntimeException exception =
                new RuntimeException("Test exception");

        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.proceed()).thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> loggingAspect.logExecutionTime(joinPoint)
        );

        assertEquals("Test exception", thrown.getMessage());

        verify(joinPoint, times(1)).getSignature();
        verify(joinPoint, times(1)).proceed();
        verifyNoMoreInteractions(joinPoint);
    }

    @Test
    void testLogException() {

        Exception exception = new RuntimeException("Test exception");

        loggingAspect.logException(exception);
    }
}

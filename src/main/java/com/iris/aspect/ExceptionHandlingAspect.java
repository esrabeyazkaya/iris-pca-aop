
package com.iris.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;

@Order(1)
@Aspect
public class ExceptionHandlingAspect {

        private static final Logger logger = LoggerFactory.getLogger(ExceptionHandlingAspect.class);

        @AfterThrowing(pointcut = "execution(* com.iris..*(..))", throwing = "exception")
        public void handleException(
                        JoinPoint joinPoint,
                        Throwable exception) {

                String methodName = joinPoint.getSignature().toShortString();

                String exceptionType = exception.getClass().getSimpleName();

                String message = exception.getMessage() != null
                                ? exception.getMessage()
                                : "No error message available.";

                logger.error(
                                "EXCEPTION OCCURRED | Method: {} | Type: {} | Message: {}",
                                methodName,
                                exceptionType,
                                message,
                                exception);
        }
}

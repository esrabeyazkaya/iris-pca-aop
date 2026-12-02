
package com.iris.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Collection;
import org.springframework.core.annotation.Order;

@Order(2)
@Aspect
public class LoggingAspect {

        private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

        private static final String TARGET_METHODS = "execution(* com.iris.data..*(..)) || " +
                        "execution(* com.iris.pca..*(..)) || " +
                        "execution(* com.iris.visualization..*(..))";

        @Before(TARGET_METHODS)
        public void logBefore(JoinPoint joinPoint) {

                logger.info(
                                "STARTED: {} | args: {}",
                                joinPoint.getSignature().toShortString(),
                                summarizeArguments(joinPoint.getArgs()));
        }

        @AfterReturning(TARGET_METHODS)
        public void logAfter(JoinPoint joinPoint) {

                logger.info(
                                "COMPLETED: {}",
                                joinPoint.getSignature().toShortString());
        }

        private String summarizeArguments(Object[] args) {

        if (args == null || args.length == 0) {
            return "[]";
        }

        StringBuilder summary = new StringBuilder("[");

        for (int i = 0; i < args.length; i++) {

            if (i > 0) {
                summary.append(", ");
            }

            Object arg = args[i];

            if (arg == null) {
                summary.append("null");
            } else if (arg instanceof double[][] matrix) {
                int columns = matrix.length > 0 && matrix[0] != null
                        ? matrix[0].length : 0;
                summary.append(matrix.length)
                        .append("x")
                        .append(columns);
            } else if (arg instanceof Collection<?> collection) {
                summary.append(collection.size())
                        .append(" items");
            } else if (arg instanceof Number || arg instanceof String) {
                summary.append(arg);
            } else {
                summary.append(arg.getClass().getSimpleName());
            }
        }

        return summary.append("]").toString();
    }
}
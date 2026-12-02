
package com.iris.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAccumulator;
import java.util.concurrent.atomic.LongAdder;
import org.springframework.core.annotation.Order;
@Order(3)
@Aspect
public class PerformanceMetricsAspect {

    private static final Logger logger =
            LoggerFactory.getLogger(PerformanceMetricsAspect.class);

    private final ConcurrentHashMap<String, MethodMetrics> metricsMap =
            new ConcurrentHashMap<>();

    @Around("execution(* com.iris.pca..*(..)) || " +
            "execution(* com.iris.data..*(..)) || " +
            "execution(* com.iris.visualization..*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint)
            throws Throwable {

        String methodName =
                joinPoint.getSignature().toShortString();

        MethodMetrics metrics = metricsMap.computeIfAbsent(
                methodName,
                key -> new MethodMetrics()
        );

        long startTime = System.nanoTime();

        try {
            Object result = joinPoint.proceed();

            metrics.successCount.increment();

            return result;

        } catch (Throwable exception) {

            metrics.failureCount.increment();

            throw exception;

        } finally {

            long elapsedTime = System.nanoTime() - startTime;

            metrics.totalTime.add(elapsedTime);
            metrics.callCount.increment();
            metrics.minTime.accumulate(elapsedTime);
            metrics.maxTime.accumulate(elapsedTime);

            logger.info(
                    "PERFORMANCE: {} took {} ms",
                    methodName,
                    elapsedTime / 1_000_000.0
            );
        }
    }

    public void printPerformanceReport() {

        logger.info("========== PERFORMANCE REPORT ==========");

        metricsMap.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {

                    String method = entry.getKey();
                    MethodMetrics metrics = entry.getValue();

                    long calls = metrics.callCount.sum();

                    double totalMs =
                            metrics.totalTime.sum() / 1_000_000.0;

                    double averageMs =
                            totalMs / calls;

                    double minMs =
                            metrics.minTime.get() / 1_000_000.0;

                    double maxMs =
                            metrics.maxTime.get() / 1_000_000.0;

                    logger.info(
                            "{} | Calls: {} | Success: {} | Failures: {} | " +
                            "Total: {} ms | Average: {} ms | Min: {} ms | Max: {} ms",
                            method,
                            calls,
                            metrics.successCount.sum(),
                            metrics.failureCount.sum(),
                            totalMs,
                            averageMs,
                            minMs,
                            maxMs
                    );
                });

        logger.info("=========================================");
    }

    private static class MethodMetrics {

        private final LongAdder totalTime = new LongAdder();

        private final LongAdder callCount = new LongAdder();

        private final LongAdder successCount = new LongAdder();

        private final LongAdder failureCount = new LongAdder();

        private final LongAccumulator minTime =
                new LongAccumulator(Long::min, Long.MAX_VALUE);

        private final LongAccumulator maxTime =
                new LongAccumulator(Long::max, Long.MIN_VALUE);
    }
}

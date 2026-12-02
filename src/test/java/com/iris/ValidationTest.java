
package com.iris;

import com.iris.config.SpringConfig;
import com.iris.pca.PCAProcessor;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.slf4j.LoggerFactory;
import com.iris.exception.PCAException;
import com.iris.exception.DataValidationException;

import static org.junit.jupiter.api.Assertions.*;

class ValidationTest {

    @Test
    void shouldRejectNullData() {
        PCAProcessor processor = new PCAProcessor();

        assertThrows(
                IllegalArgumentException.class,
                () -> processor.applyPCA(null, 2)
        );
    }

    @Test
    void shouldRejectEmptyData() {
        PCAProcessor processor = new PCAProcessor();

        assertThrows(
                IllegalArgumentException.class,
                () -> processor.applyPCA(new double[0][0], 2)
        );
    }

    @Test
    void shouldRejectInsufficientRows() {
        PCAProcessor processor = new PCAProcessor();

        double[][] data = {
                {1.0, 2.0, 3.0}
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> processor.applyPCA(data, 2)
        );
    }

    @Test
    void shouldRejectInconsistentColumns() {
        PCAProcessor processor = new PCAProcessor();

        double[][] data = {
                {1.0, 2.0, 3.0},
                {4.0, 5.0}
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> processor.applyPCA(data, 2)
        );
    }

    @Test
    void shouldRejectInfiniteValues() {
        PCAProcessor processor = new PCAProcessor();

        double[][] data = {
                {1.0, 2.0},
                {3.0, Double.POSITIVE_INFINITY},
                {4.0, 5.0}
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> processor.applyPCA(data, 2)
        );
    }

    @Test
    void shouldUseSpringAopProxy() {

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(SpringConfig.class)) {

            PCAProcessor processor =
                    context.getBean(PCAProcessor.class);

            assertTrue(
                    AopUtils.isAopProxy(processor),
                    "PCAProcessor should be managed by Spring AOP."
            );
        }
    }

    @Test
void shouldValidateDataThroughSpringAop() {

    try (AnnotationConfigApplicationContext context =
                 new AnnotationConfigApplicationContext(SpringConfig.class)) {

        PCAProcessor processor =
                context.getBean(PCAProcessor.class);

        double[][] invalidData = {
                {1.0, 2.0},
                null,
                {3.0, 4.0}
        };

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> processor.applyPCA(invalidData, 2)
        );

        assertEquals(
                "PCA input contains a null row at index 1",
                exception.getMessage(),
                "ValidationAspect should reject the invalid input before PCAProcessor."
        );
    }
}
   @Test
void shouldLogExceptionThroughSpringAop() {

    Logger logger = (Logger) LoggerFactory.getLogger(
            "com.iris.aspect.ExceptionHandlingAspect"
    );

    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();

    logger.addAppender(appender);

    try (AnnotationConfigApplicationContext context =
                 new AnnotationConfigApplicationContext(SpringConfig.class)) {

        PCAProcessor processor =
                context.getBean(PCAProcessor.class);

        double[][] invalidData = {
                {1.0, 1.0},
                {1.0, 1.0},
                {1.0, 1.0}
        };

        assertThrows(
        PCAException.class,
        () -> processor.applyPCA(invalidData, 2)
        );

        assertTrue(
                appender.list.stream().anyMatch(event ->
                        event.getFormattedMessage().contains("EXCEPTION OCCURRED")
                ),
                "ExceptionHandlingAspect should log the exception."
        );

    } finally {
        logger.detachAppender(appender);
        appender.stop();
    }
}
    @Test
    void shouldRejectComponentCountGreaterThanFeatureCount() {

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(SpringConfig.class)) {

            PCAProcessor processor =
                    context.getBean(PCAProcessor.class);

            double[][] data = {
                    {1.0, 2.0, 1.5, 3.0},
                    {2.0, 1.0, 2.5, 4.0},
                    {3.0, 4.0, 3.5, 2.0},
                    {4.0, 3.0, 4.5, 5.0},
                    {5.0, 6.0, 5.5, 1.0}
            };

            DataValidationException exception = assertThrows(
                    DataValidationException.class,
                    () -> processor.applyPCA(data, 10)
            );

            assertTrue(
                    exception.getMessage().contains("between 1 and 4"),
                    "Message should show the valid range."
            );
        }
    }

    @Test
    void shouldRejectZeroComponentCount() {

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(SpringConfig.class)) {

            PCAProcessor processor =
                    context.getBean(PCAProcessor.class);

            double[][] data = {
                    {1.0, 2.0, 1.5, 3.0},
                    {2.0, 1.0, 2.5, 4.0},
                    {3.0, 4.0, 3.5, 2.0},
                    {4.0, 3.0, 4.5, 5.0},
                    {5.0, 6.0, 5.5, 1.0}
            };

            DataValidationException exception = assertThrows(
                    DataValidationException.class,
                    () -> processor.applyPCA(data, 0)
            );

            assertTrue(
                    exception.getMessage().contains("between 1 and 4"),
                    "Message should show the valid range."
            );
        }
    }
}


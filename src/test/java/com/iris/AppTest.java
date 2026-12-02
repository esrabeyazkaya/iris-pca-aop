
package com.iris;

import com.iris.aspect.ExceptionHandlingAspect;
import com.iris.aspect.LoggingAspect;
import com.iris.aspect.PerformanceMetricsAspect;
import com.iris.aspect.ValidationAspect;
import com.iris.config.SpringConfig;
import com.iris.data.IrisDataLoader;
import com.iris.data.Standardizer;
import com.iris.pca.PCAProcessor;
import com.iris.visualization.PCAVisualizer;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class AppTest {

    @Test
    void shouldLoadApplicationContextAndRegisterBeans() {

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(SpringConfig.class)) {

            assertNotNull(context.getBean(IrisDataLoader.class));
            assertNotNull(context.getBean(Standardizer.class));
            assertNotNull(context.getBean(PCAProcessor.class));
            assertNotNull(context.getBean(PCAVisualizer.class));

            assertNotNull(context.getBean(LoggingAspect.class));
            assertNotNull(context.getBean(PerformanceMetricsAspect.class));
            assertNotNull(context.getBean(ValidationAspect.class));
            assertNotNull(context.getBean(ExceptionHandlingAspect.class));
        }
    }
}

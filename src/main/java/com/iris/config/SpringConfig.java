
package com.iris.config;

import com.iris.aspect.ExceptionHandlingAspect;
import com.iris.aspect.LoggingAspect;
import com.iris.aspect.PerformanceMetricsAspect;
import com.iris.aspect.ValidationAspect;
import com.iris.data.IrisDataLoader;
import com.iris.data.Standardizer;
import com.iris.pca.PCAProcessor;
import com.iris.visualization.PCAVisualizer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@Configuration
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class SpringConfig {

    @Bean
    public IrisDataLoader irisDataLoader() {
        return new IrisDataLoader();
    }

    @Bean
    public Standardizer standardizer() {
        return new Standardizer();
    }

    @Bean
    public PCAProcessor pcaProcessor() {
        return new PCAProcessor();
    }

    @Bean
    public PCAVisualizer pcaVisualizer() {
        return new PCAVisualizer();
    }

    @Bean
    public LoggingAspect loggingAspect() {
        return new LoggingAspect();
    }

    @Bean
    public PerformanceMetricsAspect performanceMetricsAspect() {
        return new PerformanceMetricsAspect();
    }

    @Bean
    public ValidationAspect validationAspect() {
        return new ValidationAspect();
    }

    @Bean
    public ExceptionHandlingAspect exceptionHandlingAspect() {
        return new ExceptionHandlingAspect();
    }
}

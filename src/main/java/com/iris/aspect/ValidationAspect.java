
package com.iris.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.iris.exception.DataValidationException;
import org.springframework.core.annotation.Order;
@Order(4)

@Aspect
public class ValidationAspect {

    private static final Logger logger =
            LoggerFactory.getLogger(ValidationAspect.class);

    @Before("execution(* com.iris.pca.PCAProcessor.applyPCA(..))")
    public void validatePCAInput(JoinPoint joinPoint) {

        Object[] arguments = joinPoint.getArgs();

        if (arguments.length == 0 ||
                !(arguments[0] instanceof double[][] data)) {

            throw new DataValidationException(
                    "PCA input must be a non-null two-dimensional double array."
            );
        }

        if (data.length < 2) {
            throw new DataValidationException(
                    "PCA requires at least two records."
            );
        }

        if (data[0] == null) {
            throw new DataValidationException(
                    "PCA input contains a null row at index 0."
            );
        }

        int featureCount = data[0].length;

        if (featureCount < 2) {
            throw new DataValidationException(
                    "PCA requires at least two features."
            );
        }

        for (int i = 0; i < data.length; i++) {

            if (data[i] == null) {
                throw new DataValidationException(
                        "PCA input contains a null row at index " + i
                );
            }

            if (data[i].length != featureCount) {
                throw new DataValidationException(
                        "Invalid data dimensions at row " + i
                );
            }

            for (int j = 0; j < featureCount; j++) {

                if (!Double.isFinite(data[i][j])) {
                    throw new DataValidationException(
                            "Invalid numeric value at row " + i +
                                    ", feature " + j
                    );
                }
            }
        }
        if (arguments.length < 2 ||
                !(arguments[1] instanceof Integer k)) {

            throw new DataValidationException(
                    "PCA requires the component count as an integer."
            );
        }

        if (k < 1 || k > featureCount) {
            throw new DataValidationException(
                    "Component count must be between 1 and " +
                            featureCount + " but was " + k + "."
            );
        }
                logger.info(
                "VALIDATION SUCCESS: {} records, {} features, k={} checked.",
                data.length,
                featureCount,
                k
        );
    }
}



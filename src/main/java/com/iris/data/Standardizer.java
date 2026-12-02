
package com.iris.data;
import com.iris.exception.DataValidationException;
public class Standardizer {

    private double[] means;
    private double[] standardDeviations;

    public double[][] fitTransform(double[][] data) {

        if (data == null || data.length < 2) {
            throw new DataValidationException(
                    "At least two records are required."
            );
        }

        if (data[0] == null) {
            throw new DataValidationException(
                    "Data contains a null row."
            );
        }

        int featureCount = data[0].length;

        if (featureCount == 0) {
            throw new DataValidationException(
                    "Features cannot be empty."
            );
        }

        means = new double[featureCount];
        standardDeviations = new double[featureCount];

        for (int i = 0; i < data.length; i++) {

            if (data[i] == null || data[i].length != featureCount) {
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

                means[j] += data[i][j];
            }
        }

        for (int j = 0; j < featureCount; j++) {
            means[j] /= data.length;
        }

        for (double[] row : data) {

            for (int j = 0; j < featureCount; j++) {

                double difference = row[j] - means[j];

                standardDeviations[j] += difference * difference;
            }
        }

        for (int j = 0; j < featureCount; j++) {

            standardDeviations[j] =
                    Math.sqrt(standardDeviations[j] / data.length);

            if (!Double.isFinite(standardDeviations[j]) ||
                    standardDeviations[j] == 0.0) {

                throw new DataValidationException(
                        "Feature " + j +
                                " has zero or invalid standard deviation."
                );
            }
        }

        double[][] standardized =
                new double[data.length][featureCount];

        for (int i = 0; i < data.length; i++) {

            for (int j = 0; j < featureCount; j++) {

                standardized[i][j] =
                        (data[i][j] - means[j]) /
                                standardDeviations[j];
            }
        }

        return standardized;
    }
}



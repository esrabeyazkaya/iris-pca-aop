
package com.iris.pca;

import java.util.Arrays;
import java.util.Comparator;
import com.iris.exception.DataValidationException;
import com.iris.exception.PCAException;


public class PCAProcessor {

    private static final int k = 2;
    private static final double EPSILON = 1e-12;

    public PCAResult applyPCA(double[][] data, int k) {

        validateData(data);

        int rowCount = data.length;
        int featureCount = data[0].length;

        // 1. Her özelliğin ortalamasını hesapla.
        double[] means = calculateMeans(data);

        // 2. Veriyi ortalamadan arındır.
        double[][] centeredData = centerData(data, means);

        // 3. Kovaryans matrisini hesapla.
        double[][] covarianceMatrix =
                calculateCovariance(centeredData);

        // 4. Jacobi yöntemiyle özdeğerleri ve özvektörleri hesapla.
        EigenResult eigenResult =
                calculateEigen(covarianceMatrix);

        // 5. Özdeğerleri büyükten küçüğe sırala.
        Integer[] indices = new Integer[featureCount];

        for (int i = 0; i < featureCount; i++) {
            indices[i] = i;
        }

        Arrays.sort(indices,
                Comparator.comparingDouble(
                        (Integer index) -> eigenResult.eigenvalues()[index]
                ).reversed()
        );

        // 6. Açıklanan varyans oranlarını hesapla.
        double totalVariance = 0.0;

        for (double eigenvalue : eigenResult.eigenvalues()) {
            totalVariance += Math.max(0.0, eigenvalue);
        }

        if (totalVariance <= EPSILON) {
            throw new PCAException(
                    "Total variance must be greater than zero."
            );
        }

        double[] varianceProportions =
                new double[k];

        for (int i = 0; i < k; i++) {
            double eigenvalue = Math.max(
                    0.0,
                    eigenResult.eigenvalues()[indices[i]]
            );

            varianceProportions[i] =
                    eigenvalue / totalVariance;
        }

        double totalExplainedVariance = 0.0;

        for (int i = 0; i < k; i++) {
        totalExplainedVariance += varianceProportions[i];
}

        // 7. Veriyi ilk iki temel bileşene yansıt.
        double[][] transformedData =
                new double[rowCount][k];

        for (int i = 0; i < rowCount; i++) {

            for (int component = 0;
                 component < k;
                 component++) {

                int eigenIndex = indices[component];

                for (int feature = 0;
                     feature < featureCount;
                     feature++) {

                    transformedData[i][component] +=
                            centeredData[i][feature]
                                    * eigenResult.eigenvectors()[feature][eigenIndex];
                }
            }
        }

        return new PCAResult(
                transformedData,
                varianceProportions,
                totalExplainedVariance
        );
    }

    private void validateData(double[][] data) {

        if (data == null || data.length < 2) {
            throw new DataValidationException(
                    "PCA requires at least two records."
            );
        }

        if (data[0] == null || data[0].length < k) {
            throw new DataValidationException(
                    "PCA requires at least two features."
            );
        }

        int featureCount = data[0].length;

        for (int i = 0; i < data.length; i++) {

            if (data[i] == null || data[i].length != featureCount) {
                throw new DataValidationException(
                        "Invalid data dimensions at row " + i
                );
            }

            for (int j = 0; j < featureCount; j++) {

                if (!Double.isFinite(data[i][j])) {
                    throw new DataValidationException(
                            "Invalid numeric value at row " + i
                    );
                }
            }
        }
    }

    private double[] calculateMeans(double[][] data) {

        int featureCount = data[0].length;
        double[] means = new double[featureCount];

        for (double[] row : data) {
            for (int j = 0; j < featureCount; j++) {
                means[j] += row[j];
            }
        }

        for (int j = 0; j < featureCount; j++) {
            means[j] /= data.length;
        }

        return means;
    }

    private double[][] centerData(
            double[][] data,
            double[] means
    ) {

        double[][] centeredData =
                new double[data.length][means.length];

        for (int i = 0; i < data.length; i++) {
            for (int j = 0; j < means.length; j++) {
                centeredData[i][j] = data[i][j] - means[j];
            }
        }

        return centeredData;
    }

    private double[][] calculateCovariance(
            double[][] centeredData
    ) {

        int rowCount = centeredData.length;
        int featureCount = centeredData[0].length;

        double[][] covariance =
                new double[featureCount][featureCount];

        for (int i = 0; i < featureCount; i++) {

            for (int j = 0; j < featureCount; j++) {

                double sum = 0.0;

                for (int k = 0; k < rowCount; k++) {
                    sum += centeredData[k][i] * centeredData[k][j];
                }

                covariance[i][j] = sum / (rowCount - 1);
            }
        }

        return covariance;
    }

    private EigenResult calculateEigen(double[][] matrix) {

        int n = matrix.length;

        double[][] a = new double[n][n];
        double[][] eigenvectors = new double[n][n];

        for (int i = 0; i < n; i++) {
            a[i] = matrix[i].clone();
            eigenvectors[i][i] = 1.0;
        }

        int maxIterations = 100 * n * n;

        for (int iteration = 0;
             iteration < maxIterations;
             iteration++) {

            int p = 0;
            int q = 1;
            double maxValue = 0.0;

            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {

                    if (Math.abs(a[i][j]) > maxValue) {
                        maxValue = Math.abs(a[i][j]);
                        p = i;
                        q = j;
                    }
                }
            }

            if (maxValue < EPSILON) {
                break;
            }

            double angle = 0.5 * Math.atan2(
                    2.0 * a[p][q],
                    a[q][q] - a[p][p]
            );

            double c = Math.cos(angle);
            double s = Math.sin(angle);

            double app = a[p][p];
            double aqq = a[q][q];
            double apq = a[p][q];

            a[p][p] = c * c * app
                    - 2.0 * s * c * apq
                    + s * s * aqq;

            a[q][q] = s * s * app
                    + 2.0 * s * c * apq
                    + c * c * aqq;

            a[p][q] = 0.0;
            a[q][p] = 0.0;

            for (int i = 0; i < n; i++) {

                if (i != p && i != q) {

                    double aip = a[i][p];
                    double aiq = a[i][q];

                    a[i][p] = c * aip - s * aiq;
                    a[p][i] = a[i][p];

                    a[i][q] = s * aip + c * aiq;
                    a[q][i] = a[i][q];
                }
            }

            for (int i = 0; i < n; i++) {

                double vip = eigenvectors[i][p];
                double viq = eigenvectors[i][q];

                eigenvectors[i][p] = c * vip - s * viq;
                eigenvectors[i][q] = s * vip + c * viq;
            }
        }

        double[] eigenvalues = new double[n];

        for (int i = 0; i < n; i++) {
            eigenvalues[i] = a[i][i];
        }

        return new EigenResult(eigenvalues, eigenvectors);
    }

    private record EigenResult(
            double[] eigenvalues,
            double[][] eigenvectors
    ) {
    }
}




package com.iris.pca;

public record PCAResult(
        double[][] transformedData,
        double[] varianceProportions,
        double totalExplainedVariance
) {

    public PCAResult {
        if (transformedData == null ||
                varianceProportions == null) {
            throw new IllegalArgumentException(
                    "PCA result data cannot be null."
            );
        }

        transformedData = copyMatrix(transformedData);
        varianceProportions = varianceProportions.clone();
    }

    @Override
    public double[][] transformedData() {
        return copyMatrix(transformedData);
    }

    @Override
    public double[] varianceProportions() {
        return varianceProportions.clone();
    }

    private static double[][] copyMatrix(double[][] matrix) {
        double[][] copy = new double[matrix.length][];

        for (int i = 0; i < matrix.length; i++) {
            copy[i] = matrix[i] == null
                    ? null
                    : matrix[i].clone();
        }

        return copy;
    }
}


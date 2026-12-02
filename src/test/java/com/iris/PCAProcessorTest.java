
package com.iris;

import com.iris.data.IrisDataLoader;
import com.iris.data.Standardizer;
import com.iris.pca.PCAProcessor;
import com.iris.pca.PCAResult;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PCAProcessorTest {

    @Test
    void shouldReturnTwoPrincipalComponents() {

        PCAProcessor processor = new PCAProcessor();

        double[][] data = {
                {1.0, 2.0, 3.0, 4.0},
                {2.0, 3.0, 4.0, 5.0},
                {3.0, 4.0, 5.0, 6.0},
                {4.0, 5.0, 6.0, 7.0},
                {5.0, 6.0, 7.0, 8.0}
        };

        PCAResult result = processor.applyPCA(data, 2);

        assertEquals(5, result.transformedData().length);
        assertEquals(2, result.transformedData()[0].length);
    }

    @Test
    void shouldCalculateValidVarianceProportions() {

        PCAProcessor processor = new PCAProcessor();

        double[][] data = {
                {1.0, 2.0, 1.5, 3.0},
                {2.0, 1.0, 2.5, 4.0},
                {3.0, 4.0, 3.5, 2.0},
                {4.0, 3.0, 4.5, 5.0},
                {5.0, 6.0, 5.5, 1.0}
        };

        PCAResult result = processor.applyPCA(data, 2);

        double[] proportions = result.varianceProportions();

        assertEquals(2, proportions.length);
        assertTrue(proportions[0] >= 0.0);
        assertTrue(proportions[1] >= 0.0);
        assertTrue(proportions[0] <= 1.0);
        assertTrue(proportions[1] <= 1.0);
    }

    @Test
    void shouldCalculateTotalExplainedVariance() {

        PCAProcessor processor = new PCAProcessor();

        double[][] data = {
                {1.0, 2.0, 1.5, 3.0},
                {2.0, 1.0, 2.5, 4.0},
                {3.0, 4.0, 3.5, 2.0},
                {4.0, 3.0, 4.5, 5.0},
                {5.0, 6.0, 5.5, 1.0}
        };

        PCAResult result = processor.applyPCA(data, 2);

        double total = result.totalExplainedVariance();

        assertTrue(total > 0.0);
        assertTrue(total <= 1.0);
    }

    @Test
    void shouldCalculateExpectedVarianceForIrisDataset()
            throws IOException {

        IrisDataLoader loader = new IrisDataLoader();
        Standardizer standardizer = new Standardizer();
        PCAProcessor processor = new PCAProcessor();

        List<IrisDataLoader.IrisRecord> records = loader.load();

        double[][] originalData = records.stream()
                .map(IrisDataLoader.IrisRecord::features)
                .toArray(double[][]::new);

        double[][] standardizedData =
                standardizer.fitTransform(originalData);

        PCAResult result = processor.applyPCA(standardizedData, 2);

        double[] proportions = result.varianceProportions();

        assertEquals(0.7296, proportions[0], 0.001);
        assertEquals(0.2285, proportions[1], 0.001);
        assertEquals(
                0.9581,
                result.totalExplainedVariance(),
                0.001
        );
    }

    @Test
    void shouldProtectVarianceProportionsFromExternalModification() {

        PCAProcessor processor = new PCAProcessor();

        double[][] data = {
                {1.0, 2.0, 1.5, 3.0},
                {2.0, 1.0, 2.5, 4.0},
                {3.0, 4.0, 3.5, 2.0},
                {4.0, 3.0, 4.5, 5.0},
                {5.0, 6.0, 5.5, 1.0}
        };

        PCAResult result = processor.applyPCA(data, 2);

        double originalValue = result.varianceProportions()[0];

        double[] proportions = result.varianceProportions();
        proportions[0] = 999.0;

        assertEquals(
                originalValue,
                result.varianceProportions()[0],
                0.0
        );
    }

    @Test
    void shouldProtectTransformedDataFromExternalModification() {

        PCAProcessor processor = new PCAProcessor();

        double[][] data = {
                {1.0, 2.0, 3.0, 4.0},
                {2.0, 3.0, 4.0, 5.0},
                {3.0, 4.0, 5.0, 6.0},
                {4.0, 5.0, 6.0, 7.0},
                {5.0, 6.0, 7.0, 8.0}
        };

        PCAResult result = processor.applyPCA(data, 2);

        double originalValue = result.transformedData()[0][0];

        double[][] transformedData = result.transformedData();
        transformedData[0][0] = 999.0;

        assertEquals(
                originalValue,
                result.transformedData()[0][0],
                0.0
        );
    }

    @Test
    void shouldKeepPreviousResultsWhenProcessorIsReused() {

        PCAProcessor processor = new PCAProcessor();

        double[][] firstData = {
                {1.0, 2.0, 1.5, 3.0},
                {2.0, 1.0, 2.5, 4.0},
                {3.0, 4.0, 3.5, 2.0},
                {4.0, 3.0, 4.5, 5.0},
                {5.0, 6.0, 5.5, 1.0}
        };

        double[][] secondData = {
                {2.0, 5.0, 1.0, 7.0},
                {3.0, 2.0, 4.0, 1.0},
                {5.0, 7.0, 3.0, 6.0},
                {8.0, 1.0, 6.0, 2.0},
                {9.0, 4.0, 2.0, 8.0}
        };

        PCAResult firstResult = processor.applyPCA(firstData, 2);

        double[] firstVariance =
                firstResult.varianceProportions();

        processor.applyPCA(secondData, 2);

        assertArrayEquals(
                firstVariance,
                firstResult.varianceProportions(),
                0.0
        );
    }
}

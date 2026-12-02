
package com.iris;

import com.iris.data.Standardizer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StandardizerTest {

    @Test
    void shouldKeepSameNumberOfRowsAndColumns() {
        Standardizer standardizer = new Standardizer();

        double[][] data = {
                {1.0, 10.0},
                {2.0, 20.0},
                {3.0, 30.0}
        };

        double[][] result = standardizer.fitTransform(data);

        assertEquals(3, result.length);
        assertEquals(2, result[0].length);
    }

    @Test
    void shouldProduceApproximatelyZeroMean() {
        Standardizer standardizer = new Standardizer();

        double[][] data = {
                {1.0, 10.0},
                {2.0, 20.0},
                {3.0, 30.0}
        };

        double[][] result = standardizer.fitTransform(data);

        for (int column = 0; column < result[0].length; column++) {
            double sum = 0.0;

            for (double[] row : result) {
                sum += row[column];
            }

            double mean = sum / result.length;

            assertEquals(0.0, mean, 0.000001);
        }
    }

    @Test
    void shouldRejectNullInput() {
        Standardizer standardizer = new Standardizer();

        assertThrows(
                IllegalArgumentException.class,
                () -> standardizer.fitTransform(null)
        );
    }

    @Test
    void shouldRejectEmptyInput() {
        Standardizer standardizer = new Standardizer();

        assertThrows(
                IllegalArgumentException.class,
                () -> standardizer.fitTransform(new double[0][0])
        );
    }

    @Test
    void shouldRejectSingleRecord() {
        Standardizer standardizer = new Standardizer();

        double[][] data = {
                {1.0, 2.0}
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> standardizer.fitTransform(data)
        );
    }

    @Test
    void shouldRejectZeroStandardDeviation() {
        Standardizer standardizer = new Standardizer();

        double[][] data = {
                {1.0, 5.0},
                {2.0, 5.0},
                {3.0, 5.0}
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> standardizer.fitTransform(data)
        );
    }

    @Test
    void shouldRejectInfiniteValues() {
        Standardizer standardizer = new Standardizer();

        double[][] data = {
                {1.0, 2.0},
                {3.0, Double.POSITIVE_INFINITY}
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> standardizer.fitTransform(data)
        );
    }

    @Test
    void shouldRejectNaNValues() {
        Standardizer standardizer = new Standardizer();

        double[][] data = {
                {1.0, 2.0},
                {3.0, Double.NaN}
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> standardizer.fitTransform(data)
        );
    }

    @Test
    void shouldRejectInconsistentRows() {
        Standardizer standardizer = new Standardizer();

        double[][] data = {
                {1.0, 2.0},
                {3.0},
                {4.0, 5.0}
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> standardizer.fitTransform(data)
        );
    }

    @Test
    void shouldRejectNullRow() {
        Standardizer standardizer = new Standardizer();

        double[][] data = {
                {1.0, 2.0},
                null,
                {3.0, 4.0}
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> standardizer.fitTransform(data)
        );
    }
}

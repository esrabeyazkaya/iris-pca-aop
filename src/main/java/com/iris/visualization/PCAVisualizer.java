
package com.iris.visualization;

import com.iris.pca.PCAResult;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import com.iris.exception.DataValidationException;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class PCAVisualizer {

    public void createChart(
            PCAResult pcaResult,
            List<String> species
    ) throws IOException {

        if (pcaResult == null || species == null) {
            throw new DataValidationException(
                    "PCA result and species labels must be valid."
            );
        }

        double[][] transformedData =
                pcaResult.transformedData();

        double[] variance =
                pcaResult.varianceProportions();

        if (transformedData.length != species.size()) {
            throw new DataValidationException(
                    "PCA data and species labels must have the same size."
            );
        }

        if (variance.length < 2 ||
                !Double.isFinite(variance[0]) ||
                !Double.isFinite(variance[1]) ||
                variance[0] < 0 ||
                variance[1] < 0) {

            throw new DataValidationException(
                    "Two valid explained variance values are required."
            );
        }

        XYSeries setosa = new XYSeries("Setosa");
        XYSeries versicolor = new XYSeries("Versicolor");
        XYSeries virginica = new XYSeries("Virginica");

        for (int i = 0; i < transformedData.length; i++) {

            if (transformedData[i] == null ||
                    transformedData[i].length < 2) {

                throw new DataValidationException(
                        "Each PCA record must have two components."
                );
            }

            double x = transformedData[i][0];
            double y = transformedData[i][1];

            if (!Double.isFinite(x) || !Double.isFinite(y)) {
                throw new DataValidationException(
                        "PCA data contains an invalid numeric value at row " + i
                );
            }

            if (species.get(i) == null ||
                    species.get(i).isBlank()) {

                throw new DataValidationException(
                        "Species label cannot be empty at row " + i
                );
            }

            switch (species.get(i).toLowerCase()) {
                case "setosa" -> setosa.add(x, y);
                case "versicolor" -> versicolor.add(x, y);
                case "virginica" -> virginica.add(x, y);
                default -> throw new DataValidationException(
                        "Unknown species: " + species.get(i)
                );
            }
        }

        XYSeriesCollection dataset = new XYSeriesCollection();

        dataset.addSeries(setosa);
        dataset.addSeries(versicolor);
        dataset.addSeries(virginica);

        double pc1Percentage = variance[0] * 100;
        double pc2Percentage = variance[1] * 100;
        double totalPercentage =
                pcaResult.totalExplainedVariance() * 100;

        JFreeChart chart = ChartFactory.createScatterPlot(
                String.format(
                        "Iris Dataset - PCA Visualization (%.2f%% Explained)",
                        totalPercentage
                ),
                String.format(
                        "Principal Component 1 (%.2f%%)",
                        pc1Percentage
                ),
                String.format(
                        "Principal Component 2 (%.2f%%)",
                        pc2Percentage
                ),
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        XYPlot plot = chart.getXYPlot();

        XYLineAndShapeRenderer renderer =
                new XYLineAndShapeRenderer(false, true);

        renderer.setSeriesPaint(0, java.awt.Color.RED);
        renderer.setSeriesPaint(1, java.awt.Color.BLUE);
        renderer.setSeriesPaint(2, java.awt.Color.GREEN);

        plot.setRenderer(renderer);

        File outputDirectory = new File("output");

        if (!outputDirectory.exists() &&
                !outputDirectory.mkdirs()) {

            throw new IOException(
                    "Could not create output directory."
            );
        }

        File outputFile = new File(
                outputDirectory,
                "iris-pca-chart.png"
        );

        ChartUtils.saveChartAsPNG(
                outputFile,
                chart,
                1200,
                800
        );

        System.out.println(
                "PCA chart saved to: " + outputFile.getAbsolutePath()
        );
    }
}

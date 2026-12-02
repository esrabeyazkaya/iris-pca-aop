package com.iris;

import com.iris.aspect.PerformanceMetricsAspect;
import com.iris.config.SpringConfig;
import com.iris.data.IrisDataLoader;
import com.iris.data.IrisDataLoader.IrisRecord;
import com.iris.data.Standardizer;
import com.iris.exception.DataLoadException;
import com.iris.exception.DataValidationException;
import com.iris.exception.PCAException;
import com.iris.pca.PCAProcessor;
import com.iris.pca.PCAResult;
import com.iris.visualization.PCAVisualizer;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class App {

    public static void main(String[] args) {

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(SpringConfig.class)) {

            System.out.println("==================================");
            System.out.println("       IRIS PCA - AOP PROJECT");
            System.out.println("==================================");

            // Get the Spring beans.
            IrisDataLoader dataLoader =
                    context.getBean(IrisDataLoader.class);

            Standardizer standardizer =
                    context.getBean(Standardizer.class);

            PCAProcessor pcaProcessor =
                    context.getBean(PCAProcessor.class);

            PCAVisualizer visualizer =
                    context.getBean(PCAVisualizer.class);

            // Error scenarios: run with an argument to trigger one.
            String scenario = args.length > 0 ? args[0] : "normal";

            double[][] sampleData = {
                    {1.0, 2.0, 3.0, 4.0},
                    {2.0, 3.0, 4.0, 5.0},
                    {3.0, 4.0, 5.0, 6.0},
                    {4.0, 5.0, 6.0, 7.5},
                    {5.0, 6.0, 7.5, 8.0}
            };

            if (!scenario.equals("normal")) {
                System.out.println("Running error scenario: " + scenario);
            }

            switch (scenario) {
                case "missing-file" ->
                        dataLoader.loadResource("/olmayan.csv");
                case "bad-csv" ->
                        dataLoader.load(new ByteArrayInputStream(
                                "1.0,2.0,3.0,setosa"
                                        .getBytes(StandardCharsets.UTF_8)));
                case "nan" -> {
                    sampleData[2][1] = Double.NaN;
                    pcaProcessor.applyPCA(sampleData, 2);
                }
                case "k10" ->
                        pcaProcessor.applyPCA(sampleData, 10);
                default -> { }
            }

            // 1. Load Iris dataset.
            List<IrisRecord> records = dataLoader.load();

            System.out.println(dataLoader.getDatasetDescription(records));

            System.out.println(
                    "Loaded records: " + records.size()
            );

            // 2. Separate features and species labels.
            double[][] features = new double[records.size()][4];

            List<String> species = records.stream()
                    .map(IrisRecord::species)
                    .toList();

            for (int i = 0; i < records.size(); i++) {
                features[i] = records.get(i).features();
            }

            // 3. Standardize the dataset.
            double[][] standardizedData =
                    standardizer.fitTransform(features);

            System.out.println(
                    "Data standardization completed."
            );

            // 4. Apply PCA.
            PCAResult pcaResult =
                    pcaProcessor.applyPCA(standardizedData, 2);

            System.out.println("PCA completed successfully.");

            // 5. Display explained variance.
            double[] variance =
                    pcaResult.varianceProportions();

            System.out.printf(
                    "PC1 explained variance: %.2f%%%n",
                    variance[0] * 100
            );

            System.out.printf(
                    "PC2 explained variance: %.2f%%%n",
                    variance[1] * 100
            );

            System.out.printf(
                    "Total explained variance: %.2f%%%n",
                    pcaResult.totalExplainedVariance() * 100
            );

            // 6. Create PCA visualization.
            visualizer.createChart(
                    pcaResult,
                    species
            );

            System.out.println(
                    "PCA visualization completed."
            );

            // 7. Print performance metrics.
            PerformanceMetricsAspect metrics =
                    context.getBean(PerformanceMetricsAspect.class);

            metrics.printPerformanceReport();

            System.out.println("==================================");
            System.out.println("       PROJECT COMPLETED");
            System.out.println("==================================");

        } catch (DataLoadException
                 | DataValidationException
                 | PCAException e) {

            System.err.println("ERROR: " + e.getMessage());
            System.exit(1);

        } catch (IOException e) {

            System.err.println("I/O ERROR: " + e.getMessage());
            System.exit(1);
        }
    }
}
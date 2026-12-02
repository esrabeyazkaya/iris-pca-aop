
package com.iris.data;

import org.springframework.stereotype.Component;

import com.iris.exception.DataLoadException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@Component
public class IrisDataLoader {

    private static final String DATASET_PATH = "/iris.csv";
    private static final int EXPECTED_RECORD_COUNT = 150;
    private static final int FEATURE_COUNT = 4;

    private static final Set<String> VALID_SPECIES = Set.of(
            "setosa",
            "versicolor",
            "virginica"
    );

    public record IrisRecord(double[] features, String species) {

        public IrisRecord {
            if (features == null || features.length != FEATURE_COUNT) {
                throw new IllegalArgumentException(
                        "Each Iris record must contain exactly four features."
                );
            }

            features = features.clone();

            if (species == null || species.isBlank()) {
                throw new IllegalArgumentException(
                        "Species cannot be empty."
                );
            }
        }

        @Override
        public double[] features() {
            return features.clone();
        }
    }

   public List<IrisRecord> load() throws IOException {
    return loadResource(DATASET_PATH);
}

public List<IrisRecord> loadResource(String resourcePath)
        throws IOException {

    if (resourcePath == null || resourcePath.isBlank()) {
        throw new DataLoadException("Dataset resource path cannot be empty.");
    }

    InputStream inputStream =
            getClass().getResourceAsStream(resourcePath);

    if (inputStream == null) {
        throw new DataLoadException(
                "Iris dataset could not be found: " + resourcePath
        );
    }

    return load(inputStream);
}

    public List<IrisRecord> load(InputStream inputStream)
            throws IOException {

        if (inputStream == null) {
            throw new DataLoadException("Dataset input stream cannot be null.");
        }

        List<IrisRecord> records = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {

                lineNumber++;
                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                if (lineNumber == 1 &&
                        line.toLowerCase(Locale.ROOT).startsWith("sepal_length")) {
                    continue;
                }

                String[] columns = line.split(",", -1);

                if (columns.length != 5) {
                    throw new DataLoadException(
                            "Invalid column count at line " + lineNumber
                    );
                }

                try {
                    double[] features = new double[FEATURE_COUNT];

                    for (int i = 0; i < FEATURE_COUNT; i++) {

                        features[i] = Double.parseDouble(
                                columns[i].trim()
                        );

                        if (!Double.isFinite(features[i]) ||
                                features[i] <= 0) {
                            throw new DataLoadException(
                                    "Invalid measurement at line " + lineNumber
                            );
                        }
                    }

                    String species = columns[4]
                            .trim()
                            .toLowerCase(Locale.ROOT);

                    if (!VALID_SPECIES.contains(species)) {
                        throw new DataLoadException(
                                "Unknown species at line " + lineNumber
                        );
                    }

                    records.add(new IrisRecord(features, species));

                } catch (NumberFormatException exception) {
                    throw new DataLoadException(
                            "Invalid number at line " + lineNumber,
                            exception
                    );
                }
            }
        }

        if (records.size() != EXPECTED_RECORD_COUNT) {
            throw new DataLoadException(
                    "Expected 150 records, but found " + records.size()
            );
        }

        validateSpeciesCounts(records);

        return List.copyOf(records);
    }

    private void validateSpeciesCounts(List<IrisRecord> records)
            throws IOException {

        for (String species : VALID_SPECIES) {

            long count = records.stream()
                    .filter(record -> record.species().equals(species))
                    .count();

            if (count != 50) {
                throw new DataLoadException(
                        "Expected 50 records for " + species +
                                ", but found " + count
                );
            }
        }
    }

    public String getDatasetDescription(List<IrisRecord> records) {

        if (records == null || records.isEmpty()) {
            throw new IllegalArgumentException(
                    "Dataset records cannot be null or empty."
            );
        }

        Map<String, Long> speciesCounts = new TreeMap<>();

        for (IrisRecord record : records) {
            speciesCounts.merge(record.species(), 1L, Long::sum);
        }

        StringBuilder description = new StringBuilder();

        description.append("IRIS DATASET DESCRIPTION\n");
        description.append("------------------------\n");
        description.append("Total records: ")
                .append(records.size())
                .append("\n");

        description.append("Number of species: ")
                .append(speciesCounts.size())
                .append("\n");

        description.append("Number of features: ")
                .append(FEATURE_COUNT)
                .append("\n\n");

        description.append("Features:\n");
        description.append("1. Sepal length (cm)\n");
        description.append("2. Sepal width (cm)\n");
        description.append("3. Petal length (cm)\n");
        description.append("4. Petal width (cm)\n\n");

        description.append("Species distribution:\n");

        speciesCounts.forEach((species, count) ->
                description.append("- ")
                        .append(species)
                        .append(": ")
                        .append(count)
                        .append(" records\n")
        );
        String[] featureNames = {
                "Sepal length", "Sepal width",
                "Petal length", "Petal width"
        };

        description.append("\nFeature statistics (cm):\n");

        for (int j = 0; j < FEATURE_COUNT; j++) {

            double min = Double.MAX_VALUE;
            double max = -Double.MAX_VALUE;
            double sum = 0.0;

            for (IrisRecord record : records) {
                double value = record.features()[j];
                min = Math.min(min, value);
                max = Math.max(max, value);
                sum += value;
            }

            double mean = sum / records.size();

            double squaredDifferences = 0.0;

            for (IrisRecord record : records) {
                double difference = record.features()[j] - mean;
                squaredDifferences += difference * difference;
            }

            double standardDeviation =
                    Math.sqrt(squaredDifferences / (records.size() - 1));

            description.append(String.format(
                    java.util.Locale.US,
                    "%-13s min=%.1f max=%.1f mean=%.2f std=%.2f%n",
                    featureNames[j], min, max, mean, standardDeviation
            ));
        }
        return description.toString();
    }
}





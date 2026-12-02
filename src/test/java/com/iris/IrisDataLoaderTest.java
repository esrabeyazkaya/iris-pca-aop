
package com.iris;

import com.iris.data.IrisDataLoader;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class IrisDataLoaderTest {

    @Test
    void shouldLoad150Records() throws Exception {
        IrisDataLoader loader = new IrisDataLoader();

        List<IrisDataLoader.IrisRecord> records = loader.load();

        assertEquals(150, records.size());
    }

    @Test
    void shouldContainThreeSpecies() throws Exception {
        IrisDataLoader loader = new IrisDataLoader();

        List<IrisDataLoader.IrisRecord> records = loader.load();

        long speciesCount = records.stream()
                .map(IrisDataLoader.IrisRecord::species)
                .distinct()
                .count();

        assertEquals(3, speciesCount);
    }

    @Test
    void shouldContain50RecordsForEachSpecies() throws Exception {
        IrisDataLoader loader = new IrisDataLoader();

        List<IrisDataLoader.IrisRecord> records = loader.load();

        Map<String, Long> speciesCounts = records.stream()
                .collect(Collectors.groupingBy(
                        IrisDataLoader.IrisRecord::species,
                        Collectors.counting()
                ));

        assertEquals(50, speciesCounts.get("setosa"));
        assertEquals(50, speciesCounts.get("versicolor"));
        assertEquals(50, speciesCounts.get("virginica"));
    }

    @Test
    void shouldReturnDatasetDescription() throws Exception {
        IrisDataLoader loader = new IrisDataLoader();

        List<IrisDataLoader.IrisRecord> records = loader.load();

        String description = loader.getDatasetDescription(records);

        assertNotNull(description);
        assertTrue(description.contains("Total records: 150"));
        assertTrue(description.contains("Number of species: 3"));
        assertTrue(description.contains("Number of features: 4"));
        assertTrue(description.contains("Species distribution:"));

        assertTrue(description.contains("Feature statistics"));
        assertTrue(description.contains("Sepal length"));
        assertTrue(description.contains("mean=5.84"));
    }

    @Test
    void shouldRejectNullInputStream() {
        IrisDataLoader loader = new IrisDataLoader();

        IOException exception = assertThrows(
                IOException.class,
                () -> loader.load(null)
        );

        assertTrue(exception.getMessage().contains("cannot be null"));
    }

    @Test
    void shouldRejectInvalidColumnCount() {
        IrisDataLoader loader = new IrisDataLoader();

        String csv = "1.0,2.0,3.0,setosa";

        IOException exception = assertThrows(
                IOException.class,
                () -> loader.load(createInputStream(csv))
        );

        assertTrue(exception.getMessage().contains("Invalid column count"));
    }

    @Test
    void shouldRejectNonNumericValues() {
        IrisDataLoader loader = new IrisDataLoader();

        String csv = "abc,2.0,3.0,4.0,setosa";

        IOException exception = assertThrows(
                IOException.class,
                () -> loader.load(createInputStream(csv))
        );

        assertTrue(exception.getMessage().contains("Invalid number"));
    }

    @Test
    void shouldRejectUnknownSpecies() {
        IrisDataLoader loader = new IrisDataLoader();

        String csv = "1.0,2.0,3.0,4.0,unknown";

        IOException exception = assertThrows(
                IOException.class,
                () -> loader.load(createInputStream(csv))
        );

        assertTrue(exception.getMessage().contains("Unknown species"));
    }

    @Test
    void shouldRejectInvalidMeasurements() {
        IrisDataLoader loader = new IrisDataLoader();

        String csv = "0.0,2.0,3.0,4.0,setosa";

        IOException exception = assertThrows(
                IOException.class,
                () -> loader.load(createInputStream(csv))
        );

        assertTrue(exception.getMessage().contains("Invalid measurement"));
    }

    @Test
    void shouldRejectDatasetWithFewerThan150Records() {
        IrisDataLoader loader = new IrisDataLoader();

        String csv = "1.0,2.0,3.0,4.0,setosa";

        IOException exception = assertThrows(
                IOException.class,
                () -> loader.load(createInputStream(csv))
        );

        assertTrue(exception.getMessage().contains("Expected 150 records"));
    }

    @Test
void shouldRejectMissingDatasetResource() {
    IrisDataLoader loader = new IrisDataLoader();

    IOException exception = assertThrows(
            IOException.class,
            () -> loader.loadResource("/missing-iris.csv")
    );

    assertTrue(
            exception.getMessage().contains("could not be found")
    );
}

    private ByteArrayInputStream createInputStream(String csv) {
        return new ByteArrayInputStream(
                csv.getBytes(StandardCharsets.UTF_8)
        );
    }
}


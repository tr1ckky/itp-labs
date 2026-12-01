package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SampleFileLoaderTest {

    private static final String HEADER = "id;label;source;featureCount;status";

    @Test
    void shouldLoadValidFile(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("valid.txt");
        Files.write(
                file,
                List.of(
                        HEADER,
                        "S-101;cat;camera-1;128;READY",
                        "S-102;dog;camera-2;64;PENDING"
                ),
                StandardCharsets.UTF_8
        );

        SampleFileLoader loader = new SampleFileLoader();
        LoadResult<SampleItem> result = loader.load(file);

        assertEquals(2, result.getItems().size());
        assertEquals(0, result.getErrors().size());
        assertEquals("S-101", result.getItems().get(0).getId());
        assertEquals(128, result.getItems().get(0).getFeatureCount());
        assertEquals(SampleStatus.READY, result.getItems().get(0).getStatus());
    }

    @Test
    void shouldSupportCyrillicAndUnicodeText(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("cyrillic.txt");
        Files.write(
                file,
                List.of(
                        HEADER,
                        "S-201;кот-полосатый;датчик-север;256;READY",
                        "S-202;α-метка;камера_восток;32;READY"
                ),
                StandardCharsets.UTF_8
        );

        SampleFileLoader loader = new SampleFileLoader();
        LoadResult<SampleItem> result = loader.load(file);

        assertEquals(2, result.getItems().size());
        assertEquals(0, result.getErrors().size());
        assertEquals("кот-полосатый", result.getItems().get(0).getLabel());
        assertEquals("α-метка", result.getItems().get(1).getLabel());
    }

    @Test
    void shouldRecordErrorWhenFieldIsEmpty(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("empty_field.txt");
        Files.write(
                file,
                List.of(
                        HEADER,
                        "S-301;;camera-1;128;READY"
                ),
                StandardCharsets.UTF_8
        );

        SampleFileLoader loader = new SampleFileLoader();
        LoadResult<SampleItem> result = loader.load(file);

        assertEquals(0, result.getItems().size());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("label", result.getErrors().get(0).getField());
    }

    @Test
    void shouldRecordErrorWhenNumberIsInvalid(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("bad_number.txt");
        Files.write(
                file,
                List.of(
                        HEADER,
                        "S-401;cat;camera-1;notANumber;READY"
                ),
                StandardCharsets.UTF_8
        );

        SampleFileLoader loader = new SampleFileLoader();
        LoadResult<SampleItem> result = loader.load(file);

        assertEquals(0, result.getItems().size());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("featureCount", result.getErrors().get(0).getField());
    }

    @Test
    void shouldRecordErrorWhenStatusIsUnknown(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("bad_status.txt");
        Files.write(
                file,
                List.of(
                        HEADER,
                        "S-501;cat;camera-1;128;UNKNOWN_STATUS"
                ),
                StandardCharsets.UTF_8
        );

        SampleFileLoader loader = new SampleFileLoader();
        LoadResult<SampleItem> result = loader.load(file);

        assertEquals(0, result.getItems().size());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("status", result.getErrors().get(0).getField());
    }

    @Test
    void shouldRecordErrorWhenColumnCountIsWrong(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("wrong_columns.txt");
        Files.write(
                file,
                List.of(
                        HEADER,
                        "S-601;cat;camera-1;128"
                ),
                StandardCharsets.UTF_8
        );

        SampleFileLoader loader = new SampleFileLoader();
        LoadResult<SampleItem> result = loader.load(file);

        assertEquals(0, result.getItems().size());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
    }

    @Test
    void shouldLoadValidRowsAndCollectErrorsForInvalidRows(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("mixed.txt");
        Files.write(
                file,
                List.of(
                        HEADER,
                        "S-701;cat;camera-1;128;READY",
                        "S-702;;camera-2;64;READY",
                        "S-703;bird;camera-3;bad;READY",
                        "S-704;fish;camera-4;16;WRONG",
                        "S-705;fox;camera-5;256;REJECTED"
                ),
                StandardCharsets.UTF_8
        );

        SampleFileLoader loader = new SampleFileLoader();
        LoadResult<SampleItem> result = loader.load(file);

        assertEquals(2, result.getItems().size());
        assertEquals("S-701", result.getItems().get(0).getId());
        assertEquals("S-705", result.getItems().get(1).getId());

        assertEquals(3, result.getErrors().size());
        assertEquals(3, result.getErrors().get(0).getLineNumber());
        assertEquals(4, result.getErrors().get(1).getLineNumber());
        assertEquals(5, result.getErrors().get(2).getLineNumber());
    }

    @Test
    void shouldThrowDataLoadingExceptionWithCauseWhenFileIsMissing(@TempDir Path tempDir) {
        Path missingFile = tempDir.resolve("missing.txt");
        SampleFileLoader loader = new SampleFileLoader();

        DataLoadingException exception = assertThrows(
                DataLoadingException.class,
                () -> loader.load(missingFile)
        );
        assertNotNull(exception.getCause());
    }

    @Test
    void shouldSupportQuotedFieldsWithSemicolonInside(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("quoted.txt");
        Files.write(
                file,
                List.of(
                        HEADER,
                        "S-801;\"cat;dog\";\"cam-1;cam-2\";128;READY"
                ),
                StandardCharsets.UTF_8
        );

        SampleFileLoader loader = new SampleFileLoader();
        LoadResult<SampleItem> result = loader.load(file);

        assertEquals(1, result.getItems().size());
        assertEquals(0, result.getErrors().size());
        assertEquals("cat;dog", result.getItems().get(0).getLabel());
        assertEquals("cam-1;cam-2", result.getItems().get(0).getSource());
    }
}
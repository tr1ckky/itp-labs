package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PrepNumbersTest {

    @Test
    void shouldWriteAndReadUtf8LinesInTempDir(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        List<String> linesToWrite = List.of("10", "bad", "20");

        Files.write(file, linesToWrite, StandardCharsets.UTF_8);
        List<String> actualLines = Files.readAllLines(file, StandardCharsets.UTF_8);

        assertEquals(List.of("10", "bad", "20"), actualLines);
    }

    @Test
    void shouldThrowNumberFormatExceptionOnBadLine(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        assertThrows(NumberFormatException.class, () -> {
            for (String line : lines) {
                Integer.parseInt(line);
            }
        });
    }
}
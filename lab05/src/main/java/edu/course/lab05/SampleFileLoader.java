package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class SampleFileLoader {
    private static final String EXPECTED_HEADER = "id;label;source;featureCount;status";
    private static final int EXPECTED_COLUMNS = 5;

    public LoadResult<SampleItem> load(Path path) {
        Objects.requireNonNull(path, "path must not be null");

        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataLoadingException("Cannot read " + path, e);
        }

        List<SampleItem> items = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        if (lines.isEmpty()) {
            errors.add(new ValidationError(1, "header", "Файл пуст; ожидался заголовок: " + EXPECTED_HEADER));
            return new LoadResult<>(items, errors);
        }

        String actualHeader = lines.get(0);
        if (!EXPECTED_HEADER.equals(actualHeader)) {
            errors.add(new ValidationError(1, "header", "Неожиданный заголовок: " + actualHeader));
            return new LoadResult<>(items, errors);
        }

        for (int i = 1; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }

            String[] parts = line.split(";", -1);
            if (parts.length != EXPECTED_COLUMNS) {
                continue;
            }

            String id = parts[0].trim();
            String label = parts[1].trim();
            String source = parts[2].trim();
            int featureCount = Integer.parseInt(parts[3].trim());
            SampleStatus status = SampleStatus.valueOf(parts[4].trim());

            SampleItem item = new SampleItem(id, label, source, featureCount, status);
            items.add(item);
        }

        return new LoadResult<>(items, errors);
    }
}
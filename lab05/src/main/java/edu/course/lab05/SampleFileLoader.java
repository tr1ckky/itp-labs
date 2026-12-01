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

            List<String> parsedFields;
            try {
                parsedFields = parseLine(line);
            } catch (IllegalArgumentException e) {
                errors.add(new ValidationError(lineNumber, "line", e.getMessage()));
                continue;
            }

            if (parsedFields.size() != EXPECTED_COLUMNS) {
                errors.add(new ValidationError(
                        lineNumber,
                        "line",
                        "Ожидалось полей: " + EXPECTED_COLUMNS + ", получено: " + parsedFields.size()
                ));
                continue;
            }

            String id = parsedFields.get(0).trim();
            String label = parsedFields.get(1).trim();
            String source = parsedFields.get(2).trim();
            String featureCountRaw = parsedFields.get(3).trim();
            String statusRaw = parsedFields.get(4).trim();

            boolean rowInvalid = false;

            if (id.isEmpty()) {
                errors.add(new ValidationError(lineNumber, "id", "Поле id не должно быть пустым"));
                rowInvalid = true;
            }
            if (label.isEmpty()) {
                errors.add(new ValidationError(lineNumber, "label", "Поле label не должно быть пустым"));
                rowInvalid = true;
            }
            if (source.isEmpty()) {
                errors.add(new ValidationError(lineNumber, "source", "Поле source не должно быть пустым"));
                rowInvalid = true;
            }

            int featureCount = 0;
            if (featureCountRaw.isEmpty()) {
                errors.add(new ValidationError(lineNumber, "featureCount", "Поле featureCount не должно быть пустым"));
                rowInvalid = true;
            } else {
                try {
                    featureCount = Integer.parseInt(featureCountRaw);
                } catch (NumberFormatException e) {
                    errors.add(new ValidationError(
                            lineNumber,
                            "featureCount",
                            "Некорректное целое число: " + featureCountRaw
                    ));
                    rowInvalid = true;
                }
            }

            SampleStatus status = null;
            if (statusRaw.isEmpty()) {
                errors.add(new ValidationError(lineNumber, "status", "Поле status не должно быть пустым"));
                rowInvalid = true;
            } else {
                try {
                    status = SampleStatus.valueOf(statusRaw);
                } catch (IllegalArgumentException e) {
                    errors.add(new ValidationError(
                            lineNumber,
                            "status",
                            "Неизвестный статус: " + statusRaw
                    ));
                    rowInvalid = true;
                }
            }

            if (rowInvalid) {
                continue;
            }

            try {
                SampleItem item = new SampleItem(id, label, source, featureCount, status);
                items.add(item);
            } catch (IllegalArgumentException e) {
                errors.add(new ValidationError(lineNumber, "item", e.getMessage()));
            }
        }

        return new LoadResult<>(items, errors);
    }

    private List<String> parseLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int idx = 0; idx < line.length(); idx++) {
            char ch = line.charAt(idx);
            if (ch == '"') {
                if (inQuotes && idx + 1 < line.length() && line.charAt(idx + 1) == '"') {
                    current.append('"');
                    idx++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ';' && !inQuotes) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }

        if (inQuotes) {
            throw new IllegalArgumentException("Незакрытые двойные кавычки в строке");
        }

        fields.add(current.toString());
        return fields;
    }
}
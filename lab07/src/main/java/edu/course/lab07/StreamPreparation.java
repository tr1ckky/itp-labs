package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class StreamPreparation {

    private StreamPreparation() {
    }

    public static List<String> normalizeAndSortNonBlank(List<String> source) {
        Objects.requireNonNull(source, "source must not be null");
        return source.stream()
                .filter(s -> s != null && !s.isEmpty())
                .map(String::toUpperCase)
                .sorted(Comparator.comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}
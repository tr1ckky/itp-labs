package edu.course.lab07;

import java.util.Objects;

public record ObservationSample(
        String status,
        String source,
        String label,
        int featureCount
) {
    public ObservationSample {
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(label, "label must not be null");
        if (featureCount < 0) {
            throw new IllegalArgumentException("featureCount must not be negative");
        }
    }
}
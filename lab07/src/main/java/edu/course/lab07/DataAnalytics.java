package edu.course.lab07;

import java.util.List;
import java.util.Objects;

public class DataAnalytics {

    public List<ObservationSample> filterByStatus(List<ObservationSample> samples, String status) {
        Objects.requireNonNull(samples, "samples must not be null");
        Objects.requireNonNull(status, "status must not be null");

        return samples.stream()
                .filter(sample -> sample.status().equals(status))
                .toList();
    }
}
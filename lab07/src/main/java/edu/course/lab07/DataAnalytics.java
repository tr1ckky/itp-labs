package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class DataAnalytics {

    public List<ObservationSample> filterByStatus(List<ObservationSample> samples, String status) {
        Objects.requireNonNull(samples, "samples must not be null");
        Objects.requireNonNull(status, "status must not be null");

        return samples.stream()
                .filter(sample -> sample.status().equals(status))
                .toList();
    }

    public List<String> sortedNormalizedLabels(List<ObservationSample> samples) {
        Objects.requireNonNull(samples, "samples must not be null");

        return samples.stream()
                .map(ObservationSample::label)
                .map(String::trim)
                .filter(label -> !label.isEmpty())
                .map(String::toUpperCase)
                .sorted(Comparator.naturalOrder())
                .toList();
    }

    public Map<String, Long> countByLabel(List<ObservationSample> samples) {
        Objects.requireNonNull(samples, "samples must not be null");

        return samples.stream()
                .collect(Collectors.groupingBy(
                        ObservationSample::label,
                        Collectors.counting()
                ));
    }

    public Optional<ObservationSample> findMaxFeatureSample(List<ObservationSample> samples) {
        Objects.requireNonNull(samples, "samples must not be null");

        return samples.stream()
                .max(Comparator.comparingInt(ObservationSample::featureCount));
    }

    public List<ObservationSample> sortByFeatureCountDescThenSource(List<ObservationSample> samples) {
        Objects.requireNonNull(samples, "samples must not be null");

        Comparator<ObservationSample> byTwoKeys = Comparator
                .comparingInt(ObservationSample::featureCount)
                .reversed()
                .thenComparing(ObservationSample::source);

        return samples.stream()
                .sorted(byTwoKeys)
                .toList();
    }
}
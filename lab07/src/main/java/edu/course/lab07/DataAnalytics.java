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

    public List<String> topLabels(List<ObservationSample> samples, int n) {
        Objects.requireNonNull(samples, "samples must not be null");
        if (n < 0) {
            throw new IllegalArgumentException("n must not be negative");
        }
        if (n == 0) {
            return List.of();
        }

        Map<String, Long> frequencies = samples.stream()
                .map(ObservationSample::label)
                .map(String::trim)
                .filter(label -> !label.isEmpty())
                .map(String::toUpperCase)
                .collect(Collectors.groupingBy(
                        label -> label,
                        Collectors.counting()
                ));

        return frequencies.entrySet().stream()
                .sorted(this::compareEntries)
                .limit(n)
                .map(Map.Entry::getKey)
                .toList();
    }

    private int compareEntries(Map.Entry<String, Long> first, Map.Entry<String, Long> second) {
        int byFrequencyDesc = Long.compare(second.getValue(), first.getValue());
        if (byFrequencyDesc != 0) {
            return byFrequencyDesc;
        }
        return first.getKey().compareTo(second.getKey());
    }
}
package edu.course.lab07;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    @Test
    void shouldFilterByStatusWithoutMutatingInput() {
        List<ObservationSample> input = new ArrayList<>(List.of(
                new ObservationSample("VALID", "cam-1", "normal", 16),
                new ObservationSample("RAW", "cam-2", "anomaly", 32),
                new ObservationSample("VALID", "lidar-1", "anomaly", 64)
        ));
        List<ObservationSample> snapshot = List.copyOf(input);

        List<ObservationSample> validSamples = analytics.filterByStatus(input, "VALID");

        assertEquals(List.of(
                new ObservationSample("VALID", "cam-1", "normal", 16),
                new ObservationSample("VALID", "lidar-1", "anomaly", 64)
        ), validSamples);
        assertEquals(snapshot, input);
    }

    @Test
    void shouldReturnEmptyListWhenNoSamplesMatchStatus() {
        List<ObservationSample> input = List.of(
                new ObservationSample("VALID", "cam-1", "normal", 16)
        );

        List<ObservationSample> result = analytics.filterByStatus(input, "UNKNOWN");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyListForEmptyInput() {
        List<ObservationSample> result = analytics.filterByStatus(List.of(), "VALID");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnSortedNormalizedLabelsWithoutMutatingInput() {
        List<ObservationSample> input = new ArrayList<>(List.of(
                new ObservationSample("VALID", "cam-1", " anomaly ", 16),
                new ObservationSample("VALID", "cam-2", "normal", 32),
                new ObservationSample("RAW", "lidar-1", "  ", 64),
                new ObservationSample("VALID", "radar-1", "Drift", 24)
        ));
        List<ObservationSample> snapshot = List.copyOf(input);

        List<String> result = analytics.sortedNormalizedLabels(input);

        assertEquals(List.of("ANOMALY", "DRIFT", "NORMAL"), result);
        assertEquals(snapshot, input);
    }

    @Test
    void shouldReturnEmptyLabelsListForEmptyInput() {
        assertTrue(analytics.sortedNormalizedLabels(List.of()).isEmpty());
    }

    @Test
    void shouldCountSamplesByLabelAcrossMultipleGroupsWithoutMutatingInput() {
        List<ObservationSample> input = new ArrayList<>(List.of(
                new ObservationSample("VALID", "cam-1", "normal", 16),
                new ObservationSample("VALID", "cam-2", "anomaly", 32),
                new ObservationSample("RAW", "lidar-1", "normal", 64),
                new ObservationSample("VALID", "radar-1", "drift", 24),
                new ObservationSample("RAW", "cam-3", "normal", 16)
        ));
        List<ObservationSample> snapshot = List.copyOf(input);

        Map<String, Long> counts = analytics.countByLabel(input);

        assertEquals(Map.of(
                "normal", 3L,
                "anomaly", 1L,
                "drift", 1L
        ), counts);
        assertEquals(snapshot, input);
    }

    @Test
    void shouldReturnEmptyMapWhenCountingEmptyInput() {
        assertTrue(analytics.countByLabel(List.of()).isEmpty());
    }

    @Test
    void shouldFindSampleWithMaxFeatureCountWhenPresent() {
        ObservationSample expectedMax = new ObservationSample("VALID", "lidar-1", "anomaly", 128);
        List<ObservationSample> input = new ArrayList<>(List.of(
                new ObservationSample("VALID", "cam-1", "normal", 16),
                expectedMax,
                new ObservationSample("RAW", "cam-2", "drift", 64)
        ));
        List<ObservationSample> snapshot = List.copyOf(input);

        Optional<ObservationSample> maxSample = analytics.findMaxFeatureSample(input);

        assertTrue(maxSample.isPresent());
        assertEquals(expectedMax, maxSample.orElseThrow());
        assertEquals(snapshot, input);
    }

    @Test
    void shouldReturnEmptyOptionalWhenFindingMaxInEmptyInput() {
        Optional<ObservationSample> maxSample = analytics.findMaxFeatureSample(List.of());

        assertTrue(maxSample.isEmpty());
    }
}
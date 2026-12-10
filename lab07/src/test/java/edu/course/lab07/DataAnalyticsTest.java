package edu.course.lab07;

import java.util.ArrayList;
import java.util.List;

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
}
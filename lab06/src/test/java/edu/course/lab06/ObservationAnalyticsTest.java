package edu.course.lab06;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import org.junit.jupiter.api.Test;

class ObservationAnalyticsTest {

    @Test
    void shouldComputeStatusCountsUniqueSourcesAndSortedCopyWithoutMutatingInput() {
        Observation obs1 = new Observation("obs-03", "VALID", "lidar", 64);
        Observation obs2 = new Observation("obs-01", "VALID", "camera", 16);
        Observation obs3 = new Observation("obs-02", "INVALID", "lidar", 16);
        Observation obs4 = new Observation("obs-04", "PENDING", "radar", 128);

        List<Observation> input = List.of(obs1, obs2, obs3, obs4);
        ObservationAnalytics analytics = new ObservationAnalytics();

        Map<String, Integer> counts = analytics.countByStatus(input);
        assertEquals(2, counts.get("VALID"));
        assertEquals(1, counts.get("INVALID"));
        assertEquals(1, counts.get("PENDING"));

        Set<String> sources = analytics.uniqueSources(input);
        assertEquals(Set.of("lidar", "camera", "radar"), sources);
        assertEquals(3, sources.size());

        List<Observation> sorted = analytics.sortByFeatureCountAndId(input);
        assertNotSame(input, sorted);
        assertEquals(List.of(obs2, obs3, obs1, obs4), sorted);
        assertEquals(List.of(obs1, obs2, obs3, obs4), input);
    }
}
package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class ObservationAnalytics {

    public Map<String, Integer> countByStatus(List<Observation> observations) {
        Objects.requireNonNull(observations, "Список наблюдений не может быть null");
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Observation observation : observations) {
            String status = observation.getStatus();
            int current = counts.getOrDefault(status, 0);
            counts.put(status, current + 1);
        }
        return counts;
    }

    public Set<String> uniqueSources(List<Observation> observations) {
        Objects.requireNonNull(observations, "Список наблюдений не может быть null");
        Set<String> sources = new LinkedHashSet<>();
        for (Observation observation : observations) {
            sources.add(observation.getSource());
        }
        return sources;
    }

    public List<Observation> sortByFeatureCountAndId(List<Observation> observations) {
        Objects.requireNonNull(observations, "Список наблюдений не может быть null");
        List<Observation> copy = new ArrayList<>(observations);
        copy.sort(
                Comparator.comparingInt(Observation::getFeatureCount)
                        .thenComparing(Observation::getId)
        );
        return copy;
    }
}
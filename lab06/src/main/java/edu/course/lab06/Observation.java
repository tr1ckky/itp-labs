package edu.course.lab06;

import java.util.Objects;

public class Observation {
    private final String id;
    private final String status;
    private final String source;
    private final int featureCount;

    public Observation(String id, String status, String source, int featureCount) {
        this.id = Objects.requireNonNull(id, "id не может быть null");
        this.status = Objects.requireNonNull(status, "status не может быть null");
        this.source = Objects.requireNonNull(source, "source не может быть null");
        if (featureCount < 0) {
            throw new IllegalArgumentException("Число признаков не может быть отрицательным");
        }
        this.featureCount = featureCount;
    }

    public String getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }

    public String getSource() {
        return source;
    }

    public int getFeatureCount() {
        return featureCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Observation that)) {
            return false;
        }
        return featureCount == that.featureCount
                && Objects.equals(id, that.id)
                && Objects.equals(status, that.status)
                && Objects.equals(source, that.source);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, status, source, featureCount);
    }
}
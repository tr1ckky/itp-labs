package edu.course.lab05;

public final class SampleItem {
    private final String id;
    private final String label;
    private final String source;
    private final int featureCount;
    private final String status;

    public SampleItem(String id, String label, String source, int featureCount, String status) {
        this.id = id;
        this.label = label;
        this.source = source;
        this.featureCount = featureCount;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public String getSource() {
        return source;
    }

    public int getFeatureCount() {
        return featureCount;
    }

    public String getStatus() {
        return status;
    }
}
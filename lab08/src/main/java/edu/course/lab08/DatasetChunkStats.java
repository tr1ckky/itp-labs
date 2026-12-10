package edu.course.lab08;

/** Статистика по одной независимой части числового набора данных. */
public final class DatasetChunkStats {
    private final double sum;
    private final double average;
    private final int count;

    public DatasetChunkStats(double sum, double average, int count) {
        this.sum = sum;
        this.average = average;
        this.count = count;
    }

    public static DatasetChunkStats analyze(double[] chunk) {
        if (chunk == null || chunk.length == 0) {
            throw new IllegalArgumentException("Часть набора данных не должна быть пустой или null");
        }

        double sum = 0.0;
        for (double value : chunk) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Элемент массива должен быть конечным числом: " + value);
            }
            sum += value;
        }

        double average = sum / chunk.length;
        return new DatasetChunkStats(sum, average, chunk.length);
    }

    public double sum() {
        return sum;
    }

    public double average() {
        return average;
    }

    public int count() {
        return count;
    }
}
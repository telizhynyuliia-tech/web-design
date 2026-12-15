package sk.tuke.iot.backend.models;

import java.util.List;

public class MetricWrapper {
    private List<MetricValue> metrics;

    // Getter
    public List<MetricValue> getMetrics() {
        return metrics;
    }

    // Setter
    public void setMetrics(List<MetricValue> metrics) {
        this.metrics = metrics;
    }

    // Helper method to get value
    public double getValue() {
        return metrics != null && !metrics.isEmpty() ?
                metrics.get(0).getValue() : 0.0;
    }
}
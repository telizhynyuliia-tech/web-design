package sk.tuke.iot.backend.models;

public class MetricValue {
    private String unit;
    private String dt;
    private double value;
    private String name;

    // Getters
    public double getValue() {
        return value;
    }

    public String getUnit() {
        return unit;
    }

    public String getDt() {
        return dt;
    }

    public String getName() {
        return name;
    }

    // Setters
    public void setValue(double value) {
        this.value = value;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public void setDt(String dt) {
        this.dt = dt;
    }

    public void setName(String name) {
        this.name = name;
    }
}
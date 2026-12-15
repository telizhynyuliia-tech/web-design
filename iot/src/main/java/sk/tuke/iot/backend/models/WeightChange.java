package sk.tuke.iot.backend.models;

public class WeightChange {
    private String shelfName;
    private double amount;      // Positive = взяли, Negative = добавили
    private String timestamp;
    private String sensor;      // weight_1 или weight_2

    public WeightChange() {}

    public WeightChange(String shelfName, double amount, String timestamp, String sensor) {
        this.shelfName = shelfName;
        this.amount = amount;
        this.timestamp = timestamp;
        this.sensor = sensor;
    }

    // Getters and Setters
    public String getShelfName() { return shelfName; }
    public void setShelfName(String shelfName) { this.shelfName = shelfName; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getSensor() { return sensor; }
    public void setSensor(String sensor) { this.sensor = sensor; }
}
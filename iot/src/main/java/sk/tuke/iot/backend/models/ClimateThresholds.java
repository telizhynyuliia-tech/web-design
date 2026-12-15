package sk.tuke.iot.backend.models;

public class ClimateThresholds {
    private double minTemperature;
    private double maxTemperature;
    private double minHumidity;
    private double maxHumidity;
    private double airQualityThreshold;

    public ClimateThresholds(){}

    public double getMinTemperature() {return minTemperature;}
    public void setMinTemperature(double minTemperature) {this.minTemperature = minTemperature;}
    public double getMaxTemperature() {return maxTemperature;}
    public void setMaxTemperature(double maxTemperature) {this.maxTemperature = maxTemperature;}
    public double getMinHumidity() {return minHumidity;}

    public void setMinHumidity(double minHumidity) {
        this.minHumidity = minHumidity;
    }

    public void setAirQualityThreshold(double airQualityThreshold) {
        this.airQualityThreshold = airQualityThreshold;
    }

    public void setMaxHumidity(double maxHumidity) {
        this.maxHumidity = maxHumidity;
    }

    public double getMaxHumidity() {return maxHumidity;}
    public double getAirQualityThreshold() {return airQualityThreshold;}
}
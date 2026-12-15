package sk.tuke.iot.backend.models;

import java.util.HashMap;
import java.util.Map;

public class SensorData {
    private MetricWrapper temperature;
    private MetricWrapper humidity;
    private MetricWrapper air_quality;
    private MetricWrapper weight_1;
    private MetricWrapper weight_2;
    private String Unit;

    // Конструктор по умолчанию
    public SensorData() {}

    // Геттеры для простого доступа к значениям
    public double getTemperature() {
        return temperature != null ? temperature.getValue() : 0.0;
    }

    public double getHumidity() {
        return humidity != null ? humidity.getValue() : 0.0;
    }

    public double getAirQuality() {
        return air_quality != null ? air_quality.getValue() : 0.0;
    }

    public String getTimestamp() {
        if (temperature != null && temperature.getMetrics() != null
                && !temperature.getMetrics().isEmpty()) {
            return temperature.getMetrics().get(0).getDt();
        }
        return "";
    }

    // Метод для получения weights как Map (для совместимости)
    public Map<String, Double> getWeights() {
        Map<String, Double> weights = new HashMap<>();
        weights.put("weight_1", weight_1 != null ? weight_1.getValue() : 0.0);
        weights.put("weight_2", weight_2 != null ? weight_2.getValue() : 0.0);
        return weights;
    }

    // Метод для получения конкретного веса (для совместимости со старым кодом)
    public double getWeight(String sensorKey) {
        if ("weight_1".equals(sensorKey)) {
            return weight_1 != null ? weight_1.getValue() : 0.0;
        } else if ("weight_2".equals(sensorKey)) {
            return weight_2 != null ? weight_2.getValue() : 0.0;
        }
        return 0.0;
    }

    // Сеттеры (если понадобятся)
    public void setTemperature(MetricWrapper temperature) {
        this.temperature = temperature;
    }

    public void setHumidity(MetricWrapper humidity) {
        this.humidity = humidity;
    }

    public void setAir_quality(MetricWrapper air_quality) {
        this.air_quality = air_quality;
    }

    public void setWeight_1(MetricWrapper weight_1) {
        this.weight_1 = weight_1;
    }

    public void setWeight_2(MetricWrapper weight_2) {
        this.weight_2 = weight_2;
    }

    public String getTemperatureUnit() {
        if (temperature != null && temperature.getMetrics() != null
                && !temperature.getMetrics().isEmpty()) {
            String unit = temperature.getMetrics().get(0).getUnit();

            // Преобразовать в читаемый формат
            if ("fahrenheit".equalsIgnoreCase(unit)) {
                return "fahrenheit";
            } else if ("celsius".equalsIgnoreCase(unit)) {
                return "celsius";
            } else if ("kelvin".equalsIgnoreCase(unit)) {
                return "kelvin";
            }
            return "celsius"; // По умолчанию
        }
        return "celsius";
    }
}
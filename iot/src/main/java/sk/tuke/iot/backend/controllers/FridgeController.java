package sk.tuke.iot.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sk.tuke.iot.backend.models.*;
import sk.tuke.iot.backend.services.DataService;

import java.util.*;

@RestController
@RequestMapping("/api/fridge")
@CrossOrigin(origins = "*")
public class FridgeController {

    @Autowired
    private DataService dataService;

    // GET /api/fridge/shelves - all shelves
    @GetMapping("/shelves")
    public List<Shelf> getAllShelves() {
        UserSettings settings = dataService.loadUserSettings();
        return settings != null ? settings.getShelves() : new ArrayList<>();
    }

    // GET /api/fridge/shelves/{id} - single shelf
    @GetMapping("/shelves/{id}")
    public Map<String, Object> getShelfById(@PathVariable int id) {
        Shelf shelf = dataService.getShelfById(id);
        if (shelf == null) {
            return Map.of("error", "Shelf not found");
        }

        // Get current weight from sensor
        SensorData sensorData = dataService.loadSensorData();
        double currentWeight = sensorData != null ?
                sensorData.getWeight(shelf.getWeightSensor()) : 0.0;

        // Determine status
        String status = "ok";
        if (currentWeight < 0) {
            status = "error";
        } else if (currentWeight < shelf.getTargetWeight()) {
            status = "low";
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", shelf.getId());
        result.put("name", shelf.getName());
        result.put("currentWeight", currentWeight);
        result.put("targetWeight", shelf.getTargetWeight());
        result.put("unit", shelf.getUnit());
        result.put("suggestedProducts", shelf.getSuggestedProducts());
        result.put("status", status);

        return result;
    }

    // GET /api/fridge/climate - climate
    @GetMapping("/climate")
    public Map<String, Object> getClimate() {
        SensorData sensorData = dataService.loadSensorData();
        UserSettings settings = dataService.loadUserSettings();

        if (sensorData == null || settings == null) {
            return Map.of("error", "Data not available");
        }

        ClimateThresholds thresholds = settings.getClimateThresholds();

        // Determine climate status
        String status = "ok";
        if (sensorData.getTemperature() < thresholds.getMinTemperature() ||
                sensorData.getTemperature() > thresholds.getMaxTemperature() ||
                sensorData.getHumidity() < thresholds.getMinHumidity() ||
                sensorData.getHumidity() > thresholds.getMaxHumidity() ||
                sensorData.getAirQuality() > thresholds.getAirQualityThreshold()) {
            status = "warning";
        }

        String tempUnit = sensorData.getTemperatureUnit();

        Map<String, Object> result = new HashMap<>();
        result.put("temperature", sensorData.getTemperature());
        result.put("humidity", sensorData.getHumidity());
        result.put("airQuality", sensorData.getAirQuality());
        result.put("status", status);
        result.put("timestamp", sensorData.getTimestamp());
        result.put("temperatureUnit", tempUnit);

        return result;
    }
}
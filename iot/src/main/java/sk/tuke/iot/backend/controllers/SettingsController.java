package sk.tuke.iot.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sk.tuke.iot.backend.models.*;
import sk.tuke.iot.backend.services.DataService;

import java.util.Map;

@RestController
@RequestMapping("/api/settings")
@CrossOrigin(origins = "*")
public class SettingsController {

    @Autowired
    private DataService dataService;

    // GET /api/settings - all settings
    @GetMapping
    public UserSettings getSettings() {
        return dataService.loadUserSettings();
    }

    // PUT /api/settings - update settings
    @PutMapping
    public Map<String, Object> updateSettings(@RequestBody UserSettings settings) {
        dataService.saveUserSettings(settings);
        return Map.of("success", true);
    }

    // PUT /api/settings/shelves/{id} - rename shelf
    @PutMapping("/shelves/{id}")
    public Map<String, Object> updateShelf(@PathVariable int id,
                                           @RequestBody Map<String, Object> updates) {
        UserSettings settings = dataService.loadUserSettings();
        if (settings == null) {
            return Map.of("success", false, "error", "Settings not found");
        }

        Shelf shelf = settings.getShelves().stream()
                .filter(s -> s.getId() == id)
                .findFirst()
                .orElse(null);

        if (shelf == null) {
            return Map.of("success", false, "error", "Shelf not found");
        }

        // Update fields
        if (updates.containsKey("name")) {
            shelf.setName((String) updates.get("name"));
        }
        if (updates.containsKey("targetWeight")) {
            shelf.setTargetWeight(((Number) updates.get("targetWeight")).doubleValue());
        }

        dataService.saveUserSettings(settings);
        return Map.of("success", true);
    }

    // GET /api/settings/thresholds - climate threshold values
    @GetMapping("/thresholds")
    public ClimateThresholds getThresholds() {
        UserSettings settings = dataService.loadUserSettings();
        return settings != null ? settings.getClimateThresholds() : null;
    }

    // PUT /api/settings/thresholds - update threshold values
    @PutMapping("/thresholds")
    public Map<String, Object> updateThresholds(@RequestBody ClimateThresholds thresholds) {
        UserSettings settings = dataService.loadUserSettings();
        if (settings == null) {
            return Map.of("success", false);
        }

        settings.setClimateThresholds(thresholds);
        dataService.saveUserSettings(settings);
        return Map.of("success", true);
    }
}
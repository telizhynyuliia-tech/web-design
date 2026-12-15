package sk.tuke.iot.backend.models;

import java.util.List;
import java.util.Map;

public class UserSettings {
    private List<Shelf> shelves;
    private ClimateThresholds climateThresholds;
    private Map<String, Boolean> settings;

    public UserSettings() {
    }

    public List<Shelf> getShelves() {
        return shelves;
    }
    public void setShelves(List<Shelf> shelves) {this.shelves = shelves;}
    public ClimateThresholds getClimateThresholds() {return climateThresholds;}

    public Map<String, Boolean> getSettings() {
        return settings;
    }
    public void setSettings(Map<String, Boolean> settings) {this.settings = settings;}
    public void setClimateThresholds(ClimateThresholds climateThresholds) {this.climateThresholds = climateThresholds;}
}
package sk.tuke.iot.backend.services;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.springframework.stereotype.Service;
import sk.tuke.iot.backend.models.*;

import java.io.*;
import java.nio.file.*;
import java.util.*;

@Service
public class DataService {

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final String DATA_PATH = "src/main/java/sk/tuke/iot/backend/json/";

    // ==================== SENSOR DATA ====================

    public SensorData loadSensorData() {
        try {
            String json = Files.readString(Paths.get(DATA_PATH + "sensor_data.json"));
            return gson.fromJson(json, SensorData.class);
        } catch (IOException e) {
            System.err.println("Error loading sensor_data.json: " + e.getMessage());
            return null;
        }
    }

    public void saveSensorData(SensorData data) {
        try {
            String json = gson.toJson(data);
            Files.writeString(Paths.get(DATA_PATH + "sensor_data.json"), json);
        } catch (IOException e) {
            System.err.println("Error saving sensor_data.json: " + e.getMessage());
        }
    }

    // ==================== USER SETTINGS ====================

    public UserSettings loadUserSettings() {
        try {
            String filePath = DATA_PATH + "user_settings.json";
            System.out.println("Trying to read: " + filePath);

            String json = Files.readString(Paths.get(filePath));
            System.out.println("File content: " + json);

            UserSettings settings = gson.fromJson(json, UserSettings.class);
            System.out.println("Shelves count: " + (settings.getShelves() != null ? settings.getShelves().size() : "null"));

            return settings;
        } catch (IOException e) {
            System.err.println("Error loading user_settings.json: " + e.getMessage());
            return null;
        }
    }

    public void saveUserSettings(UserSettings settings) {
        try {
            String json = gson.toJson(settings);
            Files.writeString(Paths.get(DATA_PATH + "user_settings.json"), json);
        } catch (IOException e) {
            System.err.println("Error saving user_settings.json: " + e.getMessage());
        }
    }

    // ==================== SHOPPING LIST ====================

    public Map<String, Object> loadShoppingList() {
        try {
            String json = Files.readString(Paths.get(DATA_PATH + "shopping_list.json"));
            return gson.fromJson(json, Map.class);
        } catch (IOException e) {
            System.err.println("Error loading shopping_list.json: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public void saveShoppingList(Map<String, Object> shoppingList) {
        try {
            String filePath = DATA_PATH + "shopping_list.json";
            System.out.println("💾 Saving shopping list to: " + filePath);
            System.out.println("   Data keys: " + shoppingList.keySet());

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) shoppingList.get("items");
            System.out.println("   Items to save: " + (items != null ? items.size() : "NULL"));

            String json = gson.toJson(shoppingList);
            System.out.println("   JSON string length: " + json.length());
            System.out.println("   JSON preview: " + json.substring(0, Math.min(200, json.length())) + "...");

            Files.writeString(Paths.get(filePath), json);
            System.out.println("✅ File saved successfully!");

            // Проверяем что файл действительно сохранился
            String savedContent = Files.readString(Paths.get(filePath));
            System.out.println("   Verification: File size = " + savedContent.length() + " chars");

        } catch (IOException e) {
            System.err.println("❌ Error saving shopping_list.json: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== RECIPES ====================

    public Map<String, Object> loadRecipes() {
        try {
            String json = Files.readString(Paths.get(DATA_PATH + "recipes.json"));
            return gson.fromJson(json, Map.class);
        } catch (IOException e) {
            System.err.println("Error loading recipes.json: " + e.getMessage());
            return new HashMap<>();
        }
    }

    // ==================== HELPER METHODS ====================

    public Shelf getShelfById(int id) {
        UserSettings settings = loadUserSettings();
        if (settings == null) return null;

        return settings.getShelves().stream()
                .filter(shelf -> shelf.getId() == id)
                .findFirst()
                .orElse(null);
    }


}
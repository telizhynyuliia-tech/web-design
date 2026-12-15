package sk.tuke.iot.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sk.tuke.iot.backend.models.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class NotificationService {

    @Autowired
    private DataService dataService;

    @Autowired
    private ShoppingListService shoppingListService;

    private int notificationIdCounter = 1;

    // Weight tracking
    private Map<String, Double> previousWeights = new HashMap<>();
    private List<WeightChange> recentChanges = new ArrayList<>();

    /**
     * Check weight changes and add to history if change > 10g
     */
    public void checkWeightChanges(SensorData newData, UserSettings settings) {
        if (newData == null || settings == null) {
            return;
        }

        for (Shelf shelf : settings.getShelves()) {
            String sensor = shelf.getWeightSensor();

            // Get old weight (or use current as initial)
            double oldWeight = previousWeights.getOrDefault(sensor, newData.getWeight(sensor));
            double newWeight = newData.getWeight(sensor);

            // Calculate difference (positive = took, negative = added)
            double diff = oldWeight - newWeight;

            // If change is significant (> 10g)
            if (Math.abs(diff) > 10) {
                System.out.println("🔔 Weight change detected: " + shelf.getName() +
                        " | Old: " + oldWeight + " | New: " + newWeight + " | Diff: " + diff);

                // Create weight change record
                WeightChange change = new WeightChange(
                        shelf.getName(),
                        diff,
                        LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME),
                        sensor
                );

                // Add to beginning of list
                recentChanges.add(0, change);

                // Keep only last 5 changes
                if (recentChanges.size() > 5) {
                    recentChanges.remove(5);
                }
            }

            // Update previous weight
            previousWeights.put(sensor, newWeight);
        }
    }

    /**
     * Get notifications from recent weight changes
     */
    public List<Notification> getWeightChangeNotifications() {
        List<Notification> notifications = new ArrayList<>();

        for (int i = 0; i < recentChanges.size(); i++) {
            WeightChange change = recentChanges.get(i);

            String action = change.getAmount() > 0 ? "took" : "put";
            String message = String.format("You %s %.0fг on shelf '%s'",
                    action, Math.abs(change.getAmount()), change.getShelfName());

            notifications.add(new Notification(
                    1000 + i, // ID starts at 1000
                    "weight_change",
                    message,
                    null,
                    "info",
                    false,
                    change.getTimestamp()
            ));
        }

        return notifications;
    }

    // Generate all notifications
    public List<Notification> calculateNotifications() {
        List<Notification> notifications = new ArrayList<>();

        SensorData sensorData = dataService.loadSensorData();
        UserSettings settings = dataService.loadUserSettings();

        if (sensorData == null || settings == null) {
            System.err.println("ERROR: sensorData or settings is null!");
            return notifications;
        }

        System.out.println("=== CALCULATING NOTIFICATIONS ===");

        // Add weight change notifications FIRST
        notifications.addAll(getWeightChangeNotifications());

        // Check each shelf
        for (Shelf shelf : settings.getShelves()) {
            double currentWeight = sensorData.getWeight(shelf.getWeightSensor());

            System.out.println("🔍 Shelf: " + shelf.getName() +
                    " | Current: " + currentWeight +
                    " | Target: " + shelf.getTargetWeight());

            // Check low stock
            if (currentWeight < shelf.getTargetWeight()) {
                System.out.println("⚠️ LOW STOCK for: " + shelf.getName());

                notifications.add(createNotification(
                        "low_stock",
                        String.format("%s - low stock (%.0f%s out of %.0f%s)",
                                shelf.getName(),
                                currentWeight,
                                shelf.getUnit(),
                                shelf.getTargetWeight(),
                                shelf.getUnit()
                        ),
                        shelf.getId(),
                        "warning"
                ));

                try {
                    shoppingListService.autoAddFromShelf(shelf);
                    System.out.println("🛒 Added to shopping list: " + shelf.getName());
                } catch (Exception e) {
                    System.err.println("❌ Error adding to shopping list: " + e.getMessage());
                }

            } else {
                System.out.println("✅ Stock OK for: " + shelf.getName());

                try {
                    shoppingListService.removeFromShelfIfExists(shelf.getId());
                } catch (Exception e) {
                    System.err.println("Error removing from shopping list: " + e.getMessage());
                }
            }

            // Check sensor error
            if (currentWeight < 0) {
                notifications.add(createNotification(
                        "sensor_error",
                        String.format("Sensor error on %s (negative value)", shelf.getName()),
                        shelf.getId(),
                        "critical"
                ));
            }
        }

        // Check climate
        ClimateThresholds thresholds = settings.getClimateThresholds();

        if (sensorData.getTemperature() < thresholds.getMinTemperature()) {
            notifications.add(createNotification(
                    "climate_warning",
                    String.format("Temperature below normal (%.1f°C)", sensorData.getTemperature()),
                    null,
                    "warning"
            ));
        } else if (sensorData.getTemperature() > thresholds.getMaxTemperature()) {
            notifications.add(createNotification(
                    "climate_warning",
                    String.format("Temperature above normal (%.1f°C)", sensorData.getTemperature()),
                    null,
                    "warning"
            ));
        }

        if (sensorData.getHumidity() < thresholds.getMinHumidity()) {
            notifications.add(createNotification(
                    "climate_warning",
                    String.format("Humidity below normal (%.0f%%)", sensorData.getHumidity()),
                    null,
                    "warning"
            ));
        } else if (sensorData.getHumidity() > thresholds.getMaxHumidity()) {
            notifications.add(createNotification(
                    "climate_warning",
                    String.format("Humidity above normal (%.0f%%)", sensorData.getHumidity()),
                    null,
                    "warning"
            ));
        }

        if (sensorData.getAirQuality() > thresholds.getAirQualityThreshold()) {
            notifications.add(createNotification(
                    "spoiled",
                    String.format("Possible spoiled products (air quality: %.0f ppm)",
                            sensorData.getAirQuality()),
                    null,
                    "critical"
            ));
        }

        System.out.println("=== TOTAL NOTIFICATIONS: " + notifications.size() + " ===");

        return notifications;
    }

    public List<Notification> getUnreadNotifications() {
        return calculateNotifications().stream()
                .filter(n -> !n.isRead())
                .toList();
    }

    private Notification createNotification(String type, String message,
                                            Integer shelfId, String severity) {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ISO_DATE_TIME);

        return new Notification(
                notificationIdCounter++,
                type,
                message,
                shelfId,
                severity,
                false,
                timestamp
        );
    }

    public Map<String, Object> getDashboardStats() {
        List<Notification> notifications = calculateNotifications();

        long lowStockCount = notifications.stream()
                .filter(n -> n.getType().equals("low_stock"))
                .count();

        long spoiledCount = notifications.stream()
                .filter(n -> n.getType().equals("spoiled"))
                .count();

        long unreadCount = notifications.stream()
                .filter(n -> !n.isRead())
                .count();

        SensorData sensorData = dataService.loadSensorData();
        UserSettings settings = dataService.loadUserSettings();

        String climateStatus = "ok";
        if (sensorData != null && settings != null) {
            ClimateThresholds thresholds = settings.getClimateThresholds();
            if (sensorData.getTemperature() < thresholds.getMinTemperature() ||
                    sensorData.getTemperature() > thresholds.getMaxTemperature() ||
                    sensorData.getHumidity() < thresholds.getMinHumidity() ||
                    sensorData.getHumidity() > thresholds.getMaxHumidity()) {
                climateStatus = "warning";
            }
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("lowStockCount", lowStockCount);
        stats.put("spoiledCount", spoiledCount);
        stats.put("unreadNotifications", unreadCount);
        stats.put("climateStatus", climateStatus);

        return stats;
    }
}
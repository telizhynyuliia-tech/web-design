package sk.tuke.iot.backend.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sk.tuke.iot.backend.models.SensorData;
import sk.tuke.iot.backend.models.UserSettings;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
public class MqttMessageHandler implements MqttCallback {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private int messageCount = 0;
    private String lastMessageTime = "N/A";

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private DataService dataService;

    public int getMessageCount() {
        return messageCount;
    }

    public String getLastMessageTime() {
        return lastMessageTime;
    }

    // Get path to sensor_data.json
    private String getSensorDataFilePath() {
        String projectPath = System.getProperty("user.dir");
        String sensorDataPath = projectPath + "/src/main/java/sk/tuke/iot/backend/json/sensor_data.json";

        // Ensure directory exists
        File jsonDir = new File(projectPath + "/src/main/java/sk/tuke/iot/backend/json");
        if (!jsonDir.exists()) {
            jsonDir.mkdirs();
            System.out.println("Created directory: " + jsonDir.getAbsolutePath());
        }

        return sensorDataPath;
    }

    @Override
    public void connectionLost(Throwable cause) {
        System.err.println("✗ Connection to MQTT broker lost!");
        System.err.println("Reason: " + cause.getMessage());
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        messageCount++;
        lastMessageTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        String payload = new String(message.getPayload());

        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("📨 Message #" + messageCount + " received:");
        System.out.println("Topic: " + topic);
        System.out.println("Time: " + lastMessageTime);
        System.out.println("Payload length: " + payload.length() + " bytes");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        // Save sensor data to sensor_data.json
        if (topic.contains("household") && topic.contains("data")) {
            convertAndSaveSensorData(payload);

            // ✅ Check weight changes and create notifications
            try {
                SensorData newData = dataService.loadSensorData();
                UserSettings settings = dataService.loadUserSettings();
                notificationService.checkWeightChanges(newData, settings);
            } catch (Exception e) {
                System.err.println("❌ Error checking weight changes: " + e.getMessage());
            }
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        // Not used for subscriber
    }

    /**
     * Convert NEW format to OLD format and save to sensor_data.json
     *
     * NEW format (from MQTT):
     * {
     *   "metrics": [
     *     {"name": "temperature", "value": 24, "unit": "celsius", "dt": "..."},
     *     {"name": "humidity", "value": 40, "unit": "percent", "dt": "..."}
     *   ],
     *   "dt": "..."
     * }
     *
     * OLD format (for app):
     * {
     *   "temperature": {
     *     "metrics": [{"name": "temperature", "value": 24, "unit": "celsius", "dt": "..."}]
     *   },
     *   "humidity": {
     *     "metrics": [{"name": "humidity", "value": 40, "unit": "percent", "dt": "..."}]
     *   }
     * }
     */
    private void convertAndSaveSensorData(String payload) {
        try {
            String sensorDataPath = getSensorDataFilePath();

            // Parse incoming NEW format
            JsonNode incomingData = objectMapper.readTree(payload);

            if (!incomingData.has("metrics")) {
                System.out.println("⚠️ No 'metrics' field found, skipping...");
                return;
            }

            ArrayNode metricsArray = (ArrayNode) incomingData.get("metrics");

            // Group metrics by name - keep only LATEST value for each metric
            Map<String, JsonNode> latestMetrics = new HashMap<>();

            for (JsonNode metric : metricsArray) {
                String name = metric.get("name").asText();
                // Keep latest metric (overwrites previous)
                latestMetrics.put(name, metric);
            }

            // Build OLD format structure
            ObjectNode oldFormatData = objectMapper.createObjectNode();

            for (Map.Entry<String, JsonNode> entry : latestMetrics.entrySet()) {
                String metricName = entry.getKey();
                JsonNode metricData = entry.getValue();

                // Create wrapper object with metrics array containing single latest value
                ObjectNode wrapper = objectMapper.createObjectNode();
                ArrayNode metricsArray2 = objectMapper.createArrayNode();
                metricsArray2.add(metricData);
                wrapper.set("metrics", metricsArray2);

                // Add to root with metric name as key
                oldFormatData.set(metricName, wrapper);
            }

            // Write to sensor_data.json
            File sensorDataFile = new File(sensorDataPath);
            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(sensorDataFile, oldFormatData);

            System.out.println("✓ Sensor data converted and saved to: " + sensorDataPath);
            System.out.println("  Metrics saved: " + latestMetrics.keySet());

        } catch (IOException e) {
            System.err.println("✗ Failed to convert and save sensor data");
            e.printStackTrace();
        }
    }
}
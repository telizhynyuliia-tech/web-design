package sk.tuke.iot.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sk.tuke.iot.backend.services.MqttClientService;
import sk.tuke.iot.backend.services.MqttMessageHandler;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/mqtt")
public class MqttController {

    @Autowired
    private MqttClientService mqttClientService;

    @Autowired
    private MqttMessageHandler mqttMessageHandler;

    /**
     * Connect to MQTT broker
     * GET /api/mqtt/connect
     */
    @GetMapping("/connect")
    public ResponseEntity<Map<String, Object>> connect() {
        Map<String, Object> response = new HashMap<>();

        try {
            // Set message handler callback
            mqttClientService.setMessageCallback(mqttMessageHandler);

            // Attempt to connect
            mqttClientService.connect();

            // Check if connected
            if (mqttClientService.isConnected()) {
                response.put("status", "success");
                response.put("message", "✓ Successfully connected to MQTT broker!");
                response.put("connected", true);
                response.put("broker", "147.232.205.176:8883");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("message", "✗ Failed to connect to MQTT broker");
                response.put("connected", false);
                return ResponseEntity.status(500).body(response);
            }

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "✗ Exception during connection: " + e.getMessage());
            response.put("connected", false);
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Subscribe to CPU metrics topic
     * GET /api/mqtt/subscribe/cpu
     */
    @GetMapping("/subscribe/cpu")
    public ResponseEntity<Map<String, Object>> subscribeToCpu() {
        Map<String, Object> response = new HashMap<>();

        try {
            if (!mqttClientService.isConnected()) {
                response.put("status", "error");
                response.put("message", "Not connected to MQTT broker. Connect first!");
                return ResponseEntity.status(400).body(response);
            }

            String topic = "kpi/kronos/metrics";  // Changed: subscribe to all metrics
            mqttClientService.subscribe(topic);

            response.put("status", "success");
            response.put("message", "✓ Subscribed to metrics (including CPU)");
            response.put("topic", topic);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "✗ Failed to subscribe: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Get message statistics
     * GET /api/mqtt/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> response = new HashMap<>();

        response.put("connected", mqttClientService.isConnected());
        response.put("messages_received", mqttMessageHandler.getMessageCount());
        response.put("last_message_time", mqttMessageHandler.getLastMessageTime());

        return ResponseEntity.ok(response);
    }

    /**
     * Subscribe to sensor status topic
     * GET /api/mqtt/subscribe/sensor
     */
    @GetMapping("/subscribe/sensor")
    public ResponseEntity<Map<String, Object>> subscribeToSensor() {
        Map<String, Object> response = new HashMap<>();

        try {
            if (!mqttClientService.isConnected()) {
                response.put("status", "error");
                response.put("message", "Not connected to MQTT broker. Connect first!");
                return ResponseEntity.status(400).body(response);
            }

            String topic = "iot/lab402/sensor/rb080mz/status";
            mqttClientService.subscribe(topic);

            response.put("status", "success");
            response.put("message", "✓ Subscribed to sensor status");
            response.put("topic", topic);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "✗ Failed to subscribe: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Subscribe to test topic
     * GET /api/mqtt/subscribe/test
     */
    @GetMapping("/subscribe/test")
    public ResponseEntity<Map<String, Object>> subscribeToTest() {
        Map<String, Object> response = new HashMap<>();

        try {
            if (!mqttClientService.isConnected()) {
                response.put("status", "error");
                response.put("message", "Not connected to MQTT broker. Connect first!");
                return ResponseEntity.status(400).body(response);
            }

            String topic = "home/test";  // Fixed: removed mosquitto/ prefix
            mqttClientService.subscribe(topic);

            response.put("status", "success");
            response.put("message", "✓ Subscribed to test topic");
            response.put("topic", topic);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "✗ Failed to subscribe: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Subscribe to rv506kj sensor data
     * GET /api/mqtt/subscribe/rv506kj
     */
    @GetMapping("/subscribe/rv506kj")
    public ResponseEntity<Map<String, Object>> subscribeToRv506kj() {
        Map<String, Object> response = new HashMap<>();

        try {
            if (!mqttClientService.isConnected()) {
                response.put("status", "error");
                response.put("message", "Not connected to MQTT broker. Connect first!");
                return ResponseEntity.status(400).body(response);
            }

            String topic = "household/rv506kj/+/+/data";
            mqttClientService.subscribe(topic);

            response.put("status", "success");
            response.put("message", "✓ Subscribed to rv506kj sensor data");
            response.put("topic", topic);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "✗ Failed to subscribe: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Check connection status
     * GET /api/mqtt/status
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> response = new HashMap<>();

        boolean connected = mqttClientService.isConnected();
        response.put("connected", connected);
        response.put("message", connected ? "Connected to MQTT broker" : "Not connected");

        return ResponseEntity.ok(response);
    }

    /**
     * Disconnect from MQTT broker
     * GET /api/mqtt/disconnect
     */
    @GetMapping("/disconnect")
    public ResponseEntity<Map<String, Object>> disconnect() {
        Map<String, Object> response = new HashMap<>();

        mqttClientService.disconnect();
        response.put("status", "success");
        response.put("message", "Disconnected from MQTT broker");
        response.put("connected", false);

        return ResponseEntity.ok(response);
    }
}
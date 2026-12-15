
            package sk.tuke.iot.backend.services;

import org.springframework.context.annotation.Configuration;

    @Configuration
    public class MqttConfig {

        // MQTT Broker settings
        public static final String BROKER_URL = "ssl://147.232.205.176:8883";
        public static final String USERNAME = "student";
        public static final String PASSWORD = "dgRk9cQ8sU4fCO";

        // Client settings
        public static final String CLIENT_ID = "JavaClient_" + System.nanoTime() + "_" + (int)(Math.random() * 10000);

        // Connection settings
        public static final int CONNECTION_TIMEOUT = 30;
        public static final int KEEP_ALIVE_INTERVAL = 60;
        public static final boolean CLEAN_SESSION = true;
    }
package sk.tuke.iot.backend.services;

import org.eclipse.paho.client.mqttv3.*;
import org.springframework.stereotype.Service;

import javax.net.ssl.*;
import java.net.Socket;
import java.security.cert.X509Certificate;

@Service
public class MqttClientService {

    private MqttClient mqttClient;
    private boolean isConnected = false;
    private MqttCallback messageCallback;

    /**
     * Set callback for handling incoming messages
     */
    public void setMessageCallback(MqttCallback callback) {
        this.messageCallback = callback;
    }

    /**
     * Connect to MQTT broker
     */
    public void connect() {
        try {
            // Generate NEW unique client ID for each connection
            String uniqueClientId = "JavaClient_" + System.nanoTime() + "_" + (int)(Math.random() * 10000);

            System.out.println("Connecting to MQTT broker: " + MqttConfig.BROKER_URL);
            System.out.println("Client ID: " + uniqueClientId);

            // Create MQTT client with unique ID
            mqttClient = new MqttClient(MqttConfig.BROKER_URL, uniqueClientId);

            // Set callback for incoming messages
            if (messageCallback != null) {
                mqttClient.setCallback(messageCallback);
            }

            // Set connection options
            MqttConnectOptions options = new MqttConnectOptions();

            // Only set username/password if they are not empty
            if (!MqttConfig.USERNAME.isEmpty()) {
                options.setUserName(MqttConfig.USERNAME);
                options.setPassword(MqttConfig.PASSWORD.toCharArray());
            }

            options.setConnectionTimeout(MqttConfig.CONNECTION_TIMEOUT);
            options.setKeepAliveInterval(MqttConfig.KEEP_ALIVE_INTERVAL);
            options.setCleanSession(MqttConfig.CLEAN_SESSION);
            options.setAutomaticReconnect(false); // DISABLE automatic reconnection to avoid conflicts

            // If using SSL, configure SSL settings with proper CA certificate
            if (MqttConfig.BROKER_URL.startsWith("ssl://")) {
                SSLSocketFactory socketFactory = createSSLSocketFactoryWithCA();
                options.setSocketFactory(socketFactory);

                // Skip hostname verification (like bridge_insecure in mosquitto)
                // This allows connection to IP address even if certificate is for domain name
                options.setSSLHostnameVerifier((hostname, session) -> true);

                System.out.println("✓ SSL configured with CA certificate");
                System.out.println("✓ Hostname verification disabled (bridge_insecure mode)");
            }

            // Connect to broker
            mqttClient.connect(options);
            isConnected = true;

            System.out.println("✓ Successfully connected to MQTT broker!");

        } catch (MqttException e) {
            System.err.println("✗ Failed to connect to MQTT broker!");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            isConnected = false;
        } catch (Exception e) {
            System.err.println("✗ Unexpected error during connection!");
            e.printStackTrace();
            isConnected = false;
        }
    }

    /**
     * Subscribe to a topic
     */
    public void subscribe(String topic) throws MqttException {
        if (mqttClient != null && mqttClient.isConnected()) {
            mqttClient.subscribe(topic);
            System.out.println("✓ Subscribed to topic: " + topic);
        } else {
            throw new MqttException(new Exception("Not connected to MQTT broker"));
        }
    }

    /**
     * Unsubscribe from a topic
     */
    public void unsubscribe(String topic) throws MqttException {
        if (mqttClient != null && mqttClient.isConnected()) {
            mqttClient.unsubscribe(topic);
            System.out.println("✓ Unsubscribed from topic: " + topic);
        }
    }

    /**
     * Disconnect from MQTT broker
     */
    public void disconnect() {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                mqttClient.disconnect();
                System.out.println("✓ Disconnected from MQTT broker");
                isConnected = false;
            }
        } catch (MqttException e) {
            System.err.println("✗ Error disconnecting from MQTT broker: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Check if client is connected
     */
    public boolean isConnected() {
        return isConnected && mqttClient != null && mqttClient.isConnected();
    }

    /**
     * Create SSL socket factory with proper CA certificate validation
     * but skip hostname verification (like bridge_insecure in mosquitto)
     */
    private SSLSocketFactory createSSLSocketFactoryWithCA() throws Exception {
        // Load CA certificate from resources
        java.io.InputStream caInput = getClass().getClassLoader()
                .getResourceAsStream("certs/ca.crt");

        if (caInput == null) {
            throw new Exception("CA certificate not found at certs/ca.crt");
        }

        // Create certificate factory
        java.security.cert.CertificateFactory cf =
                java.security.cert.CertificateFactory.getInstance("X.509");

        java.security.cert.Certificate ca;
        try {
            ca = cf.generateCertificate(caInput);
            System.out.println("✓ Loaded CA certificate: " +
                    ((java.security.cert.X509Certificate) ca).getSubjectDN());
        } finally {
            caInput.close();
        }

        // Create KeyStore containing our trusted CA
        String keyStoreType = java.security.KeyStore.getDefaultType();
        java.security.KeyStore keyStore = java.security.KeyStore.getInstance(keyStoreType);
        keyStore.load(null, null);
        keyStore.setCertificateEntry("ca", ca);

        // Create TrustManager that trusts the CA but skips hostname check
        String tmfAlgorithm = javax.net.ssl.TrustManagerFactory.getDefaultAlgorithm();
        javax.net.ssl.TrustManagerFactory tmf =
                javax.net.ssl.TrustManagerFactory.getInstance(tmfAlgorithm);
        tmf.init(keyStore);

        // Wrap the TrustManager to skip hostname verification
        TrustManager[] trustManagers = tmf.getTrustManagers();
        TrustManager[] wrappedTrustManagers = new TrustManager[trustManagers.length];

        for (int i = 0; i < trustManagers.length; i++) {
            final int index = i; // Make final for use in anonymous class
            if (trustManagers[index] instanceof X509ExtendedTrustManager) {
                final X509ExtendedTrustManager originalTM = (X509ExtendedTrustManager) trustManagers[index];

                wrappedTrustManagers[index] = new X509ExtendedTrustManager() {
                    @Override
                    public void checkClientTrusted(X509Certificate[] chain, String authType)
                            throws java.security.cert.CertificateException {
                        originalTM.checkClientTrusted(chain, authType);
                    }

                    @Override
                    public void checkServerTrusted(X509Certificate[] chain, String authType)
                            throws java.security.cert.CertificateException {
                        originalTM.checkServerTrusted(chain, authType);
                    }

                    @Override
                    public void checkClientTrusted(X509Certificate[] chain, String authType, Socket socket)
                            throws java.security.cert.CertificateException {
                        originalTM.checkClientTrusted(chain, authType);
                    }

                    @Override
                    public void checkServerTrusted(X509Certificate[] chain, String authType, Socket socket)
                            throws java.security.cert.CertificateException {
                        originalTM.checkServerTrusted(chain, authType);
                    }

                    @Override
                    public void checkClientTrusted(X509Certificate[] chain, String authType, SSLEngine engine)
                            throws java.security.cert.CertificateException {
                        originalTM.checkClientTrusted(chain, authType);
                    }

                    @Override
                    public void checkServerTrusted(X509Certificate[] chain, String authType, SSLEngine engine)
                            throws java.security.cert.CertificateException {
                        originalTM.checkServerTrusted(chain, authType);
                    }

                    @Override
                    public X509Certificate[] getAcceptedIssuers() {
                        return originalTM.getAcceptedIssuers();
                    }
                };
            } else {
                wrappedTrustManagers[index] = trustManagers[index];
            }
        }

        // Create SSL context with our wrapped TrustManager
        SSLContext sslContext = SSLContext.getInstance("TLSv1.2");
        sslContext.init(null, wrappedTrustManagers, null);

        return sslContext.getSocketFactory();
    }

    public void cleanup() {
        disconnect();
    }
}
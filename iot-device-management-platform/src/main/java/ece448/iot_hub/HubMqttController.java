package ece448.iot_hub;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import org.eclipse.paho.client.mqttv3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

public class HubMqttController implements MqttCallback, AutoCloseable {
    private final String broker;
    private final String clientId;
    private final String topicPrefix;
    private MqttClient client;
    private final Map<String, String> plugStates = new ConcurrentHashMap<>();
    private final Map<String, Integer> plugPowers = new ConcurrentHashMap<>();
    private static final Logger logger = LoggerFactory.getLogger(HubMqttController.class);

    public HubMqttController(String broker, String clientId, String topicPrefix) {
        this.broker = broker;
        this.clientId = clientId;
        this.topicPrefix = topicPrefix;
    }

    public void start() throws Exception {
        client = new MqttClient(broker, clientId, new MemoryPersistence());
        client.setCallback(this);
        client.connect();
        logger.info("HubMqttController connected to {}", broker);
        client.subscribe(topicPrefix + "/#", 1);
        logger.info("HubMqttController subscribed to {}/#", topicPrefix);
    }

    @Override
    public void close() throws Exception {
        if (client != null && client.isConnected()) {
            client.disconnect();
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        logger.error("HubMqttController: connection lost", cause);
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        String payload = new String(message.getPayload()).trim();
        logger.info("HubMqttController received: {} -> {}", topic, payload);
        if (!topic.startsWith(topicPrefix + "/")) return;
        String suffix = topic.substring(topicPrefix.length() + 1);
        String[] parts = suffix.split("/");
        if (parts.length >= 3 && "update".equals(parts[0])) {
            String plugName = parts[1];
            String field = parts[2];
            if ("state".equals(field)) {
                plugStates.put(plugName, payload);
                plugPowers.putIfAbsent(plugName, 0);
            } else if ("power".equals(field)) {
                try {
                    plugPowers.put(plugName, (int) Double.parseDouble(payload));
                    plugStates.putIfAbsent(plugName, "off");
                } catch (NumberFormatException e) {
                    logger.warn("Invalid power: {}", payload);
                }
            }
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {}

    public void publishAction(String plugName, String action) throws Exception {
        String topic = topicPrefix + "/action/" + plugName + "/" + action;
        MqttMessage msg = new MqttMessage(new byte[0]);
        msg.setQos(1);
        msg.setRetained(false);
        client.publish(topic, msg);
        logger.info("HubMqttController published: {} -> {}", topic, action);
    }

    public String getState(String plugName) {
        return plugStates.getOrDefault(plugName, "off");
    }

    public int getPower(String plugName) {
        return plugPowers.getOrDefault(plugName, 0);
    }

    public List<String> getPlugNames() {
        TreeMap<String, String> all = new TreeMap<>(plugStates);
        plugPowers.forEach((k, v) -> all.putIfAbsent(k, "off"));
        return new ArrayList<>(all.keySet());
    }

    public boolean isKnown(String plugName) {
        return plugStates.containsKey(plugName) || plugPowers.containsKey(plugName);
    }
}
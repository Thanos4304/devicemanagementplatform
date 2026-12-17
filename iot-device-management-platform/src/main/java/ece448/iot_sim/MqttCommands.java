package ece448.iot_sim;
import java.util.List;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MqttCommands implements AutoCloseable {
    private final MqttClient client;
    private final String topicPrefix;
    private final List<PlugSim> plugs;

    public MqttCommands(String broker, String clientId, 
                        String topicPrefix, List<PlugSim> plugs) throws Exception {
        this.client = (broker!=null)? 
        new MqttClient(broker, clientId, new MemoryPersistence()):null;
        this.topicPrefix = topicPrefix;
        this.plugs = plugs;
    }

    public void start() throws Exception {
        client.connect();
        registerObservers();
        client.subscribe(topicPrefix + "/action/#", this::handleAction);
    }

    public void registerObservers() {
        for (PlugSim plug : plugs) {
            plug.addObserver(p -> {
                publishState(p);
                publishPower(p);
            });
            publishState(plug);
            publishPower(plug);
        }
    }

    private void publishState(PlugSim plug) {
        String topic = String.format("%s/update/%s/state", topicPrefix, plug.getName());
        String payload = plug.isOn() ? "on" : "off";
        publish(topic, payload);
    }

    private void publishPower(PlugSim plug) {
        String topic = String.format("%s/update/%s/power", topicPrefix, plug.getName());
        String payload = String.format("%.3f", plug.getPower());
        publish(topic, payload);
    }

    public void handleAction(String topic, MqttMessage msg) {
        String[] parts = topic.split("/");
        if (parts.length < 4) return;
        String action = parts[parts.length - 1];
        String name = parts[parts.length - 2];
        for (PlugSim plug : plugs) {
            if (plug.getName().equals(name)) {
                if (action.equals("on")) plug.switchOn();
                else if (action.equals("off")) plug.switchOff();
                else if (action.equals("toggle")) plug.toggle();
                break;
            }
        }
    }

    private void publish(String topic, String payload) {
        if (client == null) return;
        try {
            MqttMessage message = new MqttMessage(payload.getBytes());
            // CHANGED: set retained=true so hub receives last state when it subscribes late
            message.setRetained(true);
            client.publish(topic, message);
        } catch (MqttException e) {
            logger.error("MQTT publish failed: {}", e.getMessage());
        }
    }

    @Override
    public void close() throws Exception {
        if (client.isConnected()) {
            client.disconnect();
        }
        client.close();
    }

    private static final Logger logger = LoggerFactory.getLogger(MqttCommands.class);
}
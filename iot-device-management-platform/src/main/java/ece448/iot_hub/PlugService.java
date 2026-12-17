package ece448.iot_hub;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PlugService {

    private static final Logger logger = LoggerFactory.getLogger(PlugService.class);

    private final Map<String, Plug> plugs = new ConcurrentHashMap<>();

    public PlugService() {
        plugs.put("plug1", new Plug("plug1", "on", 100));
        plugs.put("plug2", new Plug("plug2", "off", 0));
    }

    public Plug getPlug(String name) {
        return plugs.getOrDefault(name, new Plug(name, "unknown", 0));
    }

    public List<Plug> getAllPlugs() {
        return new ArrayList<>(plugs.values());
    }

    public Plug setPlugState(String name, String state) {
        Plug plug = plugs.get(name);
        if (plug == null) return null;
        plug.setState(state);
        plug.setPower("on".equals(state) ? 100 : 0);
        return plug;
    }

    // Called by MqttHubService when a state update arrives from the broker
    public void updateFromMqtt(String name, String state, int power) {
        plugs.putIfAbsent(name, new Plug(name, "off", 0));
        Plug plug = plugs.get(name);
        plug.setState(state);
        plug.setPower(power);
        logger.debug("MQTT update: plug={} state={} power={}", name, state, power);
    }
}
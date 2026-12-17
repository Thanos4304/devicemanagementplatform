package ece448.iot_hub;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

public class Main implements AutoCloseable {

    private ConfigurableApplicationContext context;

    public Main() {
    }

    public Main(HubConfig config, String[] args) throws Exception {
        // CHANGED: use System.setProperty instead of setDefaultProperties
        // setDefaultProperties has lowest priority and gets overridden by application.properties
        // System properties have higher priority and correctly override application.properties
        System.setProperty("server.port", String.valueOf(config.port));
        System.setProperty("mqtt.broker", config.broker);
        System.setProperty("mqtt.clientId", config.clientId);
        System.setProperty("mqtt.topicPrefix", config.topicPrefix);
        SpringApplication app = new SpringApplication(App.class);
        context = app.run(args);
    }

    public static void main(String[] args) throws Exception {
        HubConfig config = new HubConfig();
        try (Main main = new Main(config, args)) {
            Thread.currentThread().join();
        }
    }

    @Override
    public void close() throws Exception {
        if (context != null) {
            context.close();
        }
    }
}
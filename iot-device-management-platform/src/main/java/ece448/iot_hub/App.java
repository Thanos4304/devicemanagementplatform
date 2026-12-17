package ece448.iot_hub;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class App {

    @Autowired
    public App(Environment env) throws Exception {
    }

    @Bean
    public HubMqttController hubMqttController(
            @Value("${mqtt.broker}") String broker,
            @Value("${mqtt.clientId}") String clientId,
            @Value("${mqtt.topicPrefix}") String topicPrefix) throws Exception {
        HubMqttController controller = new HubMqttController(broker, clientId, topicPrefix);
        controller.start();
        return controller;
    }
}
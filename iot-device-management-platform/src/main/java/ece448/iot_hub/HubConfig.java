package ece448.iot_hub;

public class HubConfig {
    public final int port;
    public final String broker;
    public final String clientId;
    public final String topicPrefix;

    // Original constructor (needed by grading files)
    public HubConfig(int port, String broker, String clientId, String topicPrefix) {
        this.port = port;
        this.broker = broker;
        this.clientId = clientId;
        this.topicPrefix = topicPrefix;
    }
    public HubConfig() {
    this.port = 8080;
    this.broker = "tcp://localhost:1883";
    this.clientId = "iot_hub";
    // CHANGED: fixed default topicPrefix to match simConfig.json
    this.topicPrefix = "iot_ece448";
}
}
package ece448.iot_hub;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HubConfigTestCase {

    @Test
    public void testHubConfigStoresValues() {
        HubConfig config = new HubConfig(8080, "tcp://localhost", "clientId", "prefix");
        assertEquals(8080, config.port);
        assertEquals("tcp://localhost", config.broker);
        assertEquals("clientId", config.clientId);
        assertEquals("prefix", config.topicPrefix);
    }

    @Test
    public void testHubConfigDifferentValues() {
        HubConfig config = new HubConfig(9090, "tcp://remote", "myClient", "myPrefix");
        assertEquals(9090, config.port);
        assertEquals("tcp://remote", config.broker);
        assertEquals("myClient", config.clientId);
        assertEquals("myPrefix", config.topicPrefix);
    }
}
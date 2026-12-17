package ece448.iot_sim;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import java.util.Arrays;
import java.util.List;

public class MqttcommandsTests {

    @Test
    public void testConstructorAndGetTopic() throws Exception  {
        PlugSim p1 = new PlugSim("p1");
        List<PlugSim> plugs = Arrays.asList(p1);
        MqttCommands mqtt = new MqttCommands(null, "testClient", "test/prefix", plugs);
        assertNotNull(mqtt);

    }

    @Test
    public void testHandleMessageOn() throws Exception {
        PlugSim p1 = new PlugSim("p1");
        List<PlugSim> plugs = Arrays.asList(p1);
        MqttCommands mqtt = new MqttCommands(null, "testClient", "test", plugs);

        mqtt.handleAction("test/action/p1/on", new MqttMessage());
        assertTrue(p1.isOn());
    }

    @Test
    public void testHandleMessageOff() throws Exception {
        PlugSim p1 = new PlugSim("p1");
        p1.switchOn();
        List<PlugSim> plugs = Arrays.asList(p1);
        MqttCommands mqtt = new MqttCommands(null, "testClient", "test", plugs);

        mqtt.handleAction("test/action/p1/off", new MqttMessage());
        assertFalse(p1.isOn());
    }

    @Test
    public void testHandleMessageToggle() throws Exception {
        PlugSim p1 = new PlugSim("p1");
        List<PlugSim> plugs = Arrays.asList(p1);
        MqttCommands mqtt = new MqttCommands(null, "testClient", "test", plugs);

        mqtt.handleAction("test/action/p1/toggle", new MqttMessage());
        assertTrue(p1.isOn());
        mqtt.handleAction("test/action/p1/toggle", new MqttMessage());
        assertFalse(p1.isOn());
    }

    @Test
    public void testHandleMessageUnknownPlug() throws Exception {
        PlugSim p1 = new PlugSim("p1");
        List<PlugSim> plugs = Arrays.asList(p1);
        MqttCommands mqtt = new MqttCommands(null, "testClient", "test", plugs);

        mqtt.handleAction("test/action/unknown/on", new MqttMessage());
        assertFalse(p1.isOn());
    }

    @Test
    public void testHandleMessageInvalidTopic() throws Exception {
        PlugSim p1 = new PlugSim("p1");
        List<PlugSim> plugs = Arrays.asList(p1);
        MqttCommands mqtt = new MqttCommands(null, "testClient", "test", plugs);

        mqtt.handleAction("short/topic", new MqttMessage());
        mqtt.handleAction("too/short/to/work", new MqttMessage());
        assertFalse(p1.isOn());
    }

    @Test
    public void testHandleMessageInvalidAction() throws Exception {
        PlugSim p1 = new PlugSim("p1");
        List<PlugSim> plugs = Arrays.asList(p1);
        MqttCommands mqtt = new MqttCommands(null, "testClient", "test", plugs);

        mqtt.handleAction("test/action/p1/jump", new MqttMessage());
        assertFalse(p1.isOn());
    }

    @Test
    public void testPublishStateOnSwitchOn() throws Exception {
        PlugSim p1 = new PlugSim("p1");
        List<PlugSim> plugs = Arrays.asList(p1);
        MqttCommands mqtt = new MqttCommands(null, "testClient", "test", plugs);
            mqtt.registerObservers();
        p1.switchOn();
        assertTrue(p1.isOn());
}

    @Test
    public void testPublishStateOnSwitchOff() throws Exception {
        PlugSim p1 = new PlugSim("p1");
        p1.switchOn();
        List<PlugSim> plugs = Arrays.asList(p1);
        MqttCommands mqtt = new MqttCommands(null, "testClient", "test", plugs);
        mqtt.registerObservers();
        p1.switchOff();
        assertFalse(p1.isOn());
}

    @Test
    public void testPublishPowerOnMeasure() throws Exception {
        PlugSim p1 = new PlugSim("p1");
        List<PlugSim> plugs = Arrays.asList(p1);
        MqttCommands mqtt = new MqttCommands(null, "testClient", "test", plugs);
        mqtt.registerObservers();
        p1.switchOn();
        p1.measurePower();
        assertTrue(p1.getPower() >= 0);
    }
    @Test
    public void testStartAndClose() throws Exception {
        PlugSim p1 = new PlugSim("p1");
        List<PlugSim> plugs = Arrays.asList(p1);
        MqttCommands mqtt = new MqttCommands(
        "tcp://127.0.0.1", "testClient2", "test", plugs);
    mqtt.start();
    mqtt.close();
}

    @Test
    public void testPublishWithRealBroker() throws Exception {
        PlugSim p1 = new PlugSim("p1");
        List<PlugSim> plugs = Arrays.asList(p1);
        MqttCommands mqtt = new MqttCommands(
        "tcp://127.0.0.1", "testClient3", "test", plugs);
    mqtt.start();
    p1.switchOn();
    p1.switchOff();
    p1.toggle();
    mqtt.close();
    
}
    @Test
    public void testCloseWhenNotConnected() throws Exception {
        PlugSim p1 = new PlugSim("p1");
        List<PlugSim> plugs = Arrays.asList(p1);
        MqttCommands mqtt = new MqttCommands(
        "tcp://127.0.0.1", "testClient4", "test", plugs);
    mqtt.close();
}
    @Test
    public void testPublishAfterDisconnect() throws Exception {
        PlugSim p1 = new PlugSim("p1");
        List<PlugSim> plugs = Arrays.asList(p1);
        MqttCommands mqtt = new MqttCommands(
        "tcp://127.0.0.1", "testClient5", "test", plugs);
    mqtt.start();
    mqtt.close(); 
    p1.switchOn(); 
}
}
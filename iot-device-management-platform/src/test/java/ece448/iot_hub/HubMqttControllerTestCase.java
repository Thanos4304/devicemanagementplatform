package ece448.iot_hub;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import java.util.List;

public class HubMqttControllerTestCase {

    private HubMqttController makeController() {
        return new HubMqttController("tcp://localhost", "testClient", "testPrefix");
    }

    @Test
    public void testGetStateDefault() {
        HubMqttController ctrl = makeController();
        assertEquals("off", ctrl.getState("unknown"));
    }

    @Test
    public void testGetPowerDefault() {
        HubMqttController ctrl = makeController();
        assertEquals(0, ctrl.getPower("unknown"));
    }

    @Test
    public void testGetPlugNamesEmpty() {
        HubMqttController ctrl = makeController();
        assertTrue(ctrl.getPlugNames().isEmpty());
    }

    @Test
    public void testIsKnownFalse() {
        HubMqttController ctrl = makeController();
        assertFalse(ctrl.isKnown("plug1"));
    }

    @Test
    public void testMessageArrivedState() throws Exception {
        HubMqttController ctrl = makeController();
        MqttMessage msg = new MqttMessage("on".getBytes());
        ctrl.messageArrived("testPrefix/update/plug1/state", msg);
        assertEquals("on", ctrl.getState("plug1"));
    }

    @Test
    public void testMessageArrivedStateOff() throws Exception {
        HubMqttController ctrl = makeController();
        MqttMessage msg = new MqttMessage("off".getBytes());
        ctrl.messageArrived("testPrefix/update/plug1/state", msg);
        assertEquals("off", ctrl.getState("plug1"));
    }

    @Test
    public void testMessageArrivedPower() throws Exception {
        HubMqttController ctrl = makeController();
        MqttMessage msg = new MqttMessage("42.500".getBytes());
        ctrl.messageArrived("testPrefix/update/plug1/power", msg);
        assertEquals(42, ctrl.getPower("plug1"));
    }

    @Test
    public void testMessageArrivedInvalidPower() throws Exception {
        HubMqttController ctrl = makeController();
        MqttMessage msg = new MqttMessage("notANumber".getBytes());
        ctrl.messageArrived("testPrefix/update/plug1/power", msg);
        assertEquals(0, ctrl.getPower("plug1"));
    }

    @Test
    public void testMessageArrivedWrongPrefix() throws Exception {
        HubMqttController ctrl = makeController();
        MqttMessage msg = new MqttMessage("on".getBytes());
        ctrl.messageArrived("wrongPrefix/update/plug1/state", msg);
        assertFalse(ctrl.isKnown("plug1"));
    }

    @Test
    public void testGetPlugNamesAfterMessage() throws Exception {
        HubMqttController ctrl = makeController();
        ctrl.messageArrived("testPrefix/update/plug1/state", new MqttMessage("on".getBytes()));
        ctrl.messageArrived("testPrefix/update/plug2/state", new MqttMessage("off".getBytes()));
        List<String> names = ctrl.getPlugNames();
        assertEquals(2, names.size());
        assertTrue(names.contains("plug1"));
        assertTrue(names.contains("plug2"));
    }

    @Test
    public void testIsKnownAfterMessage() throws Exception {
        HubMqttController ctrl = makeController();
        ctrl.messageArrived("testPrefix/update/plug1/state", new MqttMessage("on".getBytes()));
        assertTrue(ctrl.isKnown("plug1"));
    }

    @Test
    public void testPlugNamesAreSorted() throws Exception {
        HubMqttController ctrl = makeController();
        ctrl.messageArrived("testPrefix/update/b/state", new MqttMessage("on".getBytes()));
        ctrl.messageArrived("testPrefix/update/a/state", new MqttMessage("on".getBytes()));
        List<String> names = ctrl.getPlugNames();
        assertEquals("a", names.get(0));
        assertEquals("b", names.get(1));
    }

    @Test
    public void testConnectionLostNoException() {
        HubMqttController ctrl = makeController();
        ctrl.connectionLost(new RuntimeException("test"));
    }

    @Test
    public void testDeliveryCompleteNoException() {
        HubMqttController ctrl = makeController();
        ctrl.deliveryComplete(null);
    }

    @Test
    public void testCloseWhenNotStarted() throws Exception {
        HubMqttController ctrl = makeController();
        ctrl.close();
    }

    @Test
    public void testIsKnownAfterPowerMessage() throws Exception {
        HubMqttController ctrl = makeController();
        ctrl.messageArrived("testPrefix/update/plug1/power", new MqttMessage("50.000".getBytes()));
        assertTrue(ctrl.isKnown("plug1"));
    }

    @Test
    public void testGetStateAfterPowerMessage() throws Exception {
        HubMqttController ctrl = makeController();
        ctrl.messageArrived("testPrefix/update/plug1/power", new MqttMessage("50.000".getBytes()));
        assertEquals("off", ctrl.getState("plug1"));
    }

    @Test
    public void testGetPlugNamesIncludesPowerOnlyPlug() throws Exception {
        HubMqttController ctrl = makeController();
        ctrl.messageArrived("testPrefix/update/plug1/power", new MqttMessage("50.000".getBytes()));
        assertTrue(ctrl.getPlugNames().contains("plug1"));
    }
    @Test
    public void testMessageArrivedShortTopic() throws Exception {
        HubMqttController ctrl = makeController();
        MqttMessage msg = new MqttMessage("on".getBytes());
        ctrl.messageArrived("testPrefix/update/plug1", msg); // only 2 parts, not 3
        assertFalse(ctrl.isKnown("plug1"));
}

    @Test
    public void testMessageArrivedUnknownField() throws Exception {
        HubMqttController ctrl = makeController();
        MqttMessage msg = new MqttMessage("somevalue".getBytes());
        ctrl.messageArrived("testPrefix/update/plug1/unknown", msg);
        assertFalse(ctrl.isKnown("plug1"));
}

    @Test   
    public void testMessageArrivedNotUpdateTopic() throws Exception {
        HubMqttController ctrl = makeController();
        MqttMessage msg = new MqttMessage("on".getBytes());
        ctrl.messageArrived("testPrefix/action/plug1/on", msg);
        assertFalse(ctrl.isKnown("plug1"));
}
}
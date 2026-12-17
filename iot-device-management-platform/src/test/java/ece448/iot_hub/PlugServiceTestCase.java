package ece448.iot_hub;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PlugServiceTestCase{

    @Test
    public void testExistingPlug1() {
        PlugService svc = new PlugService();
        Plug p = svc.getPlug("plug1");
        assertEquals("plug1", p.getName());
        assertEquals("on", p.getState());
        assertEquals(100, p.getPower());
    }

    @Test
    public void testExistingPlug2() {
        PlugService svc = new PlugService();
        Plug p = svc.getPlug("plug2");
        assertEquals("plug2", p.getName());
        assertEquals("off", p.getState());
        assertEquals(0, p.getPower());
    }

    @Test 
    public void testUnknownPlug() {
        PlugService svc = new PlugService();
        Plug p = svc.getPlug("unknown");
        assertEquals("unknown", p.getName());
        assertEquals("unknown", p.getState());
        assertEquals(0, p.getPower());
    }

    @Test
    public void testTurnPlugOn() {
        PlugService svc = new PlugService();
        Plug p = svc.setPlugState("plug2", "on");
        assertEquals("on", p.getState());
        assertEquals(100, p.getPower());
    }

    @Test
    public void testTurnPlugOff() {
        PlugService svc = new PlugService();
        Plug p = svc.setPlugState("plug1", "off");
        assertEquals("off", p.getState());
        assertEquals(0, p.getPower());
    }

    @Test
    public void testStatePersistence() {
        PlugService svc = new PlugService();
        svc.setPlugState("plug1", "off");
        Plug p = svc.getPlug("plug1");
        assertEquals("off", p.getState());
    }

    @Test
    public void testIndependentPlugs() {
        PlugService svc = new PlugService();
        svc.setPlugState("plug1", "off");
        Plug p2 = svc.getPlug("plug2");
        assertEquals("off", p2.getState()); // remains unchanged
    }

    @Test
    public void testSetPlugStateReturnNotNull() {
        PlugService svc = new PlugService();
        Plug p = svc.setPlugState("plug1", "on");
        assertNotNull(p);
    }

    @Test
    public void testSetPlugStateUnknownReturnsNull() {
        PlugService svc = new PlugService();
        Plug p = svc.setPlugState("notExist", "on");
        assertNull(p);
    }

    @Test
    public void testPowerOnLogic() {
        PlugService svc = new PlugService();
        Plug p = svc.setPlugState("plug2", "on");
        assertEquals(100, p.getPower());
    }

    @Test
    public void testPowerOffLogic() {
        PlugService svc = new PlugService();
        Plug p = svc.setPlugState("plug1", "off");
        assertEquals(0, p.getPower());
    }

    @Test
    public void testMultipleStateChanges() {
        PlugService svc = new PlugService();
        svc.setPlugState("plug1", "off");
        svc.setPlugState("plug1", "on");
        Plug p = svc.getPlug("plug1");
        assertEquals("on", p.getState());
        assertEquals(100, p.getPower());
    }

    @Test
    public void testGetAllPlugs() {
    PlugService svc = new PlugService();
    java.util.List<Plug> plugs = svc.getAllPlugs();
    assertEquals(2, plugs.size());
}

    @Test
    public void testUpdateFromMqtt() {
    PlugService svc = new PlugService();
    svc.updateFromMqtt("plug1", "off", 0);
    Plug p = svc.getPlug("plug1");
    assertEquals("off", p.getState());
    assertEquals(0, p.getPower());
}

    @Test
    public void testUpdateFromMqttNewPlug() {
    PlugService svc = new PlugService();
    svc.updateFromMqtt("newplug", "on", 100);
    Plug p = svc.getPlug("newplug");
    assertEquals("newplug", p.getName());
    assertEquals("on", p.getState());
    assertEquals(100, p.getPower());
}
}
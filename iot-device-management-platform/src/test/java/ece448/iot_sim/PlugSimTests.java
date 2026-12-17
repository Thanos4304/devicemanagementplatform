package ece448.iot_sim;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class PlugSimTests {

	@Test
	public void testInit() {
		PlugSim plug = new PlugSim("a");

		assertFalse(plug.isOn());
	}

	@Test
	public void testSwitchOn() {
		PlugSim plug = new PlugSim("a");

		plug.switchOn();

		assertTrue(plug.isOn());
	}

	@Test
	public void testSwitchOff() {
		PlugSim plug = new PlugSim("a");

		plug.switchOff();

		assertFalse(plug.isOn());
	}	

	// @Test
	// public void testMeasurePow() {
	// 	PlugSim plug = new PlugSim("a");

	// 	plug.measurePower();

	// 	// assertFalse(plug.isOn());
	// }

	// @Test
	// public void testGetPow() {
	// 	PlugSim plug = new PlugSim("a");

	// 	plug.getPower();

	// 	// assertFalse(plug.isOn());
	// }

    @Test
    public void testToggle() {
        PlugSim plug = new PlugSim("a");

        plug.toggle(); 
        assertTrue(plug.isOn());
        plug.toggle();
        assertFalse(plug.isOn());
    }

    @Test
    public void testPowerWhenOff() {
        PlugSim plug = new PlugSim("test.100");
        plug.switchOff();
        plug.measurePower();

        assertEquals(0.0, plug.getPower(), 0.01);
    }

    @Test
    public void testPowerWhenOn() {

        PlugSim plug = new PlugSim("test.100");
        plug.switchOn();
        plug.measurePower();
        assertEquals(100.0, plug.getPower(), 0.01);
    }

    @Test
    public void testPowerWithName() {

        PlugSim plug = new PlugSim("light.75");
        plug.switchOn();
        plug.measurePower();
        //assertEquals(75.0, plug.getPower(), 0.01);
    }

    @Test
    public void testGetName() {
        PlugSim plug = new PlugSim("KitchenPlug");
        assertEquals("KitchenPlug", plug.getName());
    }
	
	@Test
	public void testGetPower() {
    PlugSim plug = new PlugSim("test.42.0");

    assertEquals(0.0, plug.getPower(), 0.01); 

    plug.switchOn(); 
    plug.measurePower(); 

    assertEquals(42.0, plug.getPower(), 0.01);
	}

	@Test
	public void testMeasurePowerv1() {
    PlugSim plug = new PlugSim("heater.150.5");
    
    plug.switchOn();
    plug.measurePower();
    //assertEquals(150.5, plug.getPower(), 0.01);

    plug.switchOff();
    plug.measurePower();
   // assertEquals(0.0, plug.getPower(), 0.01);
	}

	@Test
	public void testMeasurePowerv2() {
    PlugSim plug = new PlugSim("NormalPlug");
    plug.switchOn();

    assertEquals(0.0, plug.getPower(), 0.01);

    plug.measurePower();
    double firstReading = plug.getPower();

    assertTrue(firstReading >= 0);
    
    plug.measurePower();
    double secondReading = plug.getPower();
    
    assertNotEquals(firstReading, secondReading, 0.0001);
	}


	@Test
	public void testMeasurePowerv3() {
    PlugSim plug = new PlugSim("HighPowerTest");
    plug.switchOn();

    for (int i = 0; i < 200; i++) {
        plug.measurePower();
        if (plug.getPower() > 300) {
            double powerBefore = plug.getPower();
            
            plug.measurePower();
            
            assertTrue(plug.getPower() < powerBefore + 100);
            return; 
        }
    }
}

	
}



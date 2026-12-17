package ece448.iot_sim;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class HTTPCommandsTests {

    private HTTPCommands makeCommands() {
        PlugSim p1 = new PlugSim("plug1");
        PlugSim p2 = new PlugSim("plug2");
        return new HTTPCommands(Arrays.asList(p1, p2));
    }

    private Map<String, String> noParams() {
        return new HashMap<>();
    }

    private Map<String, String> params(String action) {
        Map<String, String> p = new HashMap<>();
        p.put("action", action);
        return p;
    }

    @Test
    public void testListPlugs() {
        HTTPCommands cmd = makeCommands();
        String result = cmd.handleGet("/", noParams());
        assertTrue(result.contains("plug1"));
        assertTrue(result.contains("plug2"));
    }

    @Test
    public void testReportPlug() {
        HTTPCommands cmd = makeCommands();
        String result = cmd.handleGet("/plug1", noParams());
        assertTrue(result.contains("plug1"));
        assertTrue(result.contains("off"));
        assertTrue(result.contains("Power reading"));
    }

    @Test
    public void testUnknownPlug() {
        HTTPCommands cmd = makeCommands();
        assertNull(cmd.handleGet("/unknown", noParams()));
    }

    @Test
    public void testSwitchOn() {
        HTTPCommands cmd = makeCommands();
        String result = cmd.handleGet("/plug1", params("on"));
        assertTrue(result.contains("plug1 is on"));
    }

    @Test
    public void testSwitchOff() {
        HTTPCommands cmd = makeCommands();
        cmd.handleGet("/plug1", params("on"));
        String result = cmd.handleGet("/plug1", params("off"));
        assertTrue(result.contains("plug1 is off"));
    }

    @Test
    public void testToggle() {
        HTTPCommands cmd = makeCommands();
        String result = cmd.handleGet("/plug1", params("toggle"));
        assertTrue(result.contains("plug1 is on"));
    }

    @Test
    public void testControlFeedback() {
        HTTPCommands cmd = makeCommands();
        String result = cmd.handleGet("/plug1", params("on"));
        assertTrue(result.contains("plug1"));
        assertTrue(result.contains("Power reading"));
    }

    @Test
    public void testListPlugsContainsLinks() {
        HTTPCommands cmd = makeCommands();
        String result = cmd.handleGet("/", noParams());
        assertTrue(result.contains("<a href="));
    }


    @Test
    public void testReportContainsActions() {
        HTTPCommands cmd = makeCommands();
        String result = cmd.handleGet("/plug1", noParams());
        assertTrue(result.contains("action=on"));
        assertTrue(result.contains("action=off"));
        assertTrue(result.contains("action=toggle"));
    }

    @Test
    public void testReportPowerValue() {
        HTTPCommands cmd = makeCommands();
        String result = cmd.handleGet("/plug1", noParams());
        assertTrue(result.contains("0.000"));
    }


    @Test
    public void testSwitchOnState() {
        HTTPCommands cmd = makeCommands();
        cmd.handleGet("/plug1", params("on"));
        String result = cmd.handleGet("/plug1", noParams());
        assertTrue(result.contains("plug1 is on"));
    }


    @Test
    public void testToggleTwice() {
        HTTPCommands cmd = makeCommands();
        cmd.handleGet("/plug1", params("toggle")); 
        String result = cmd.handleGet("/plug1", params("toggle")); 
        assertTrue(result.contains("plug1 is off"));
    }

    @Test
    public void testInvalidAction() {
        HTTPCommands cmd = makeCommands();
        String result = cmd.handleGet("/plug1", params("invalid"));
        assertTrue(result.contains("plug1"));
    }
}
package ece448.iot_hub;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.lang.reflect.Field;

public class GroupControllerTestCase {

    private GroupController makeController() throws Exception {
        GroupController gc = new GroupController();

        GroupService gs = new GroupService();
        Field gsField = GroupController.class.getDeclaredField("groupService");
        gsField.setAccessible(true);
        gsField.set(gc, gs);

        HubMqttController mqtt = new HubMqttController("tcp://localhost", "testClient", "testPrefix");
        Field mqttField = GroupController.class.getDeclaredField("mqttController");
        mqttField.setAccessible(true);
        mqttField.set(gc, mqtt);

        return gc;
    }

    @Test
    public void testCreateGroup() throws Exception {
        GroupController gc = makeController();
        gc.createGroup("living", Arrays.asList("plug1", "plug2"));
    }

    @Test
    public void testRemoveGroup() throws Exception {
        GroupController gc = makeController();
        gc.createGroup("living", Arrays.asList("plug1"));
        gc.removeGroup("living");
    }

    @Test
    public void testGetAllGroupsEmpty() throws Exception {
        GroupController gc = makeController();
        List<Map<String, Object>> result = gc.getAllGroups();
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetAllGroupsAfterCreate() throws Exception {
        GroupController gc = makeController();
        gc.createGroup("g1", Arrays.asList("plug1"));
        gc.createGroup("g2", Arrays.asList("plug2"));
        List<Map<String, Object>> result = gc.getAllGroups();
        assertEquals(2, result.size());
    }

    @Test
    public void testGetGroupNoAction() throws Exception {
        GroupController gc = makeController();
        gc.createGroup("living", Arrays.asList("plug1"));
        Map<String, Object> result = gc.getOrControlGroup("living", null);
        assertEquals("living", result.get("name"));
        assertNotNull(result.get("members"));
    }

    @Test
    public void testGetUnknownGroup() throws Exception {
        GroupController gc = makeController();
        Map<String, Object> result = gc.getOrControlGroup("unknown", null);
        assertEquals("unknown", result.get("name"));
    }

    @Test
    public void testGetGroupMembersInResponse() throws Exception {
        GroupController gc = makeController();
        gc.createGroup("g1", Arrays.asList("plug1", "plug2"));
        Map<String, Object> result = gc.getOrControlGroup("g1", null);
        List<?> members = (List<?>) result.get("members");
        assertEquals(2, members.size());
    }
    @Test
    public void testGetGroupWithAction() throws Exception {
        GroupController gc = makeController();
        gc.createGroup("living", Arrays.asList("plug1"));
        try {
            gc.getOrControlGroup("living", "on");
        } catch (Exception e) {
        // expected - no real broker
    }
}
}
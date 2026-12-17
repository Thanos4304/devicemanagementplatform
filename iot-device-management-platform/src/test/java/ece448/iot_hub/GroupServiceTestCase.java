package ece448.iot_hub;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class GroupServiceTestCase {

    @Test
    public void testCreateGroup() {
        GroupService svc = new GroupService();
        svc.createGroup("living", Arrays.asList("plug1", "plug2"));
        List<String> members = svc.getGroupMembers("living");
        assertNotNull(members);
        assertEquals(2, members.size());
    }

    @Test
    public void testCreateGroupContainsCorrectMembers() {
        GroupService svc = new GroupService();
        svc.createGroup("living", Arrays.asList("plug1", "plug2"));
        List<String> members = svc.getGroupMembers("living");
        assertTrue(members.contains("plug1"));
        assertTrue(members.contains("plug2"));
    }

    @Test
    public void testCreateGroupReplacesExisting() {
        GroupService svc = new GroupService();
        svc.createGroup("living", Arrays.asList("plug1", "plug2"));
        svc.createGroup("living", Arrays.asList("plug3"));
        List<String> members = svc.getGroupMembers("living");
        assertEquals(1, members.size());
        assertTrue(members.contains("plug3"));
    }

    @Test
    public void testRemoveGroup() {
        GroupService svc = new GroupService();
        svc.createGroup("living", Arrays.asList("plug1"));
        svc.removeGroup("living");
        assertNull(svc.getGroupMembers("living"));
    }

    @Test
    public void testGetUnknownGroupReturnsNull() {
        GroupService svc = new GroupService();
        assertNull(svc.getGroupMembers("unknown"));
    }

    @Test
    public void testGetAllGroupsEmpty() {
        GroupService svc = new GroupService();
        Map<String, List<String>> all = svc.getAllGroups();
        assertNotNull(all);
        assertEquals(0, all.size());
    }

    @Test
    public void testGetAllGroupsAfterCreate() {
        GroupService svc = new GroupService();
        svc.createGroup("g1", Arrays.asList("plug1"));
        svc.createGroup("g2", Arrays.asList("plug2"));
        assertEquals(2, svc.getAllGroups().size());
    }

    @Test
    public void testRemoveNonExistentGroupNoError() {
        GroupService svc = new GroupService();
        svc.removeGroup("doesNotExist");
    }

    @Test
    public void testSinglePlugInMultipleGroups() {
        GroupService svc = new GroupService();
        svc.createGroup("g1", Arrays.asList("plug1"));
        svc.createGroup("g2", Arrays.asList("plug1"));
        assertTrue(svc.getGroupMembers("g1").contains("plug1"));
        assertTrue(svc.getGroupMembers("g2").contains("plug1"));
    }

    @Test
    public void testCreateEmptyGroup() {
        GroupService svc = new GroupService();
        svc.createGroup("empty", Arrays.asList());
        assertNotNull(svc.getGroupMembers("empty"));
        assertEquals(0, svc.getGroupMembers("empty").size());
    }
}
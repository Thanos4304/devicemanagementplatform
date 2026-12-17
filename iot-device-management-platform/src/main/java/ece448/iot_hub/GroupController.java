package ece448.iot_hub;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    @Autowired
    private GroupService groupService;

    @Autowired
    private HubMqttController mqttController;

    // POST /api/groups/{groupName} - Create a group
    @PostMapping("/{groupName}")
    public void createGroup(@PathVariable String groupName, @RequestBody List<String> members) {
        groupService.createGroup(groupName, members);
    }

    // DELETE /api/groups/{groupName} - Remove a group
    @DeleteMapping("/{groupName}")
    public void removeGroup(@PathVariable String groupName) {
        groupService.removeGroup(groupName);
    }
    // GET /api/groups - States of all groups
    @GetMapping
    public List<Map<String, Object>> getAllGroups() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : groupService.getAllGroups().entrySet()) {
            result.add(buildGroupResponse(entry.getKey(), entry.getValue()));
        }
        return result;
    }

    // GET /api/groups/{groupName} - State of a group or control it
    @GetMapping("/{groupName}")
    public Map<String, Object> getOrControlGroup(
            @PathVariable String groupName,
            @RequestParam(required = false) String action) throws Exception {
        List<String> members = groupService.getGroupMembers(groupName);
        if (action != null && members != null) {
            for (String plugName : members) {
                mqttController.publishAction(plugName, action);
            }
        }
        return buildGroupResponse(groupName, members);
    }

    // Helper method to build the response format
    private Map<String, Object> buildGroupResponse(String groupName, List<String> members) {
        List<Map<String, Object>> memberStates = new ArrayList<>();
        if (members != null) {
            for (String plugName : members) {
                memberStates.add(Map.of(
                    "name", plugName,
                    "state", mqttController.getState(plugName),
                    "power", mqttController.getPower(plugName)
                ));
            }
        }
        return Map.of("name", groupName, "members", memberStates);
    }
}
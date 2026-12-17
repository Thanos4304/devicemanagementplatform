package ece448.iot_hub;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class GroupService {

    private final Map<String, List<String>> groups = new ConcurrentHashMap<>();
    public void createGroup(String groupName, List<String> members) {
    groups.put(groupName, members);
    }

    public void removeGroup(String groupName) {
    groups.remove(groupName);
    }   
    public List<String> getGroupMembers(String groupName) {
    return groups.get(groupName);
    }

    public Map<String, List<String>> getAllGroups() {
    return groups;
    }

    
}
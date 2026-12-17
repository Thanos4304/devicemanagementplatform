package ece448.iot_hub;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/plugs")
public class PlugController {

    @Autowired
    private HubMqttController mqttController;

    @GetMapping
    public List<Plug> getAllPlugs() {
        List<Plug> result = new ArrayList<>();
        for (String name : mqttController.getPlugNames()) {
            String state = mqttController.getState(name);
            int power = mqttController.getPower(name);
            result.add(new Plug(name, state, power));
        }
        return result;
    }

    @GetMapping("/{name:.+}")
    public Plug getOrControlPlug(
            @PathVariable String name,
            @RequestParam(required = false) String action) throws Exception {
        if (action != null) {
            mqttController.publishAction(name, action);
        }
        String state = mqttController.getState(name);
        int power = mqttController.getPower(name);
        return new Plug(name, state, power);
    }
}
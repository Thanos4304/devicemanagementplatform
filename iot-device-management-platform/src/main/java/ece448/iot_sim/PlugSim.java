package ece448.iot_sim;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Simulate a smart plug with power monitoring.
 */
public class PlugSim {

    private final String name;
    private boolean on = false;
    private double power = 0; // in watts
    
    // P3: List to hold observers (listeners)
    private final List<Consumer<PlugSim>> observers = new ArrayList<>();

    public PlugSim(String name) {
        this.name = name;
    }

    /**
     * P3: Add an observer to be notified of changes.
     */
    synchronized public void addObserver(Consumer<PlugSim> observer) {
        observers.add(observer);
    }

    /**
     * P3: Notify all registered observers of a state or power change.
     */
    protected void notifyObservers() {
        for (Consumer<PlugSim> observer : observers) {
            observer.accept(this);
        }
    }

    public String getName() {
        return name;
    }

    synchronized public void switchOn() {
        on = true;
        notifyObservers(); // Notify MQTT of "on" state [cite: 46, 47]
    }

    synchronized public void switchOff() {
        on = false;
        notifyObservers(); // Notify MQTT of "off" state [cite: 46, 47]
    }

    synchronized public void toggle() {
        on = !on;
        notifyObservers(); // Notify MQTT of toggled state [cite: 55]
    }

    synchronized public void measurePower() {
        if (!on) {
            updatePower(0);
            return;
        }

        if (name.indexOf(".") != -1) {
            updatePower(Double.parseDouble(name.split("\\.")[1]));
        } else if (power < 100) {
            updatePower(power + Math.random() * 100);
        } else if (power > 300) {
            updatePower(power - Math.random() * 100);
        } else {
            updatePower(power + Math.random() * 40 - 20);
        }
    }

    protected void updatePower(double p) {
        power = p;
        logger.debug("Plug {}: power {}", name, power);
        notifyObservers(); // Notify MQTT of new power reading [cite: 51, 52]
    }

    synchronized public boolean isOn() {
        return on;
    }

    synchronized public double getPower() {
        return power;
    }

    private static final Logger logger = LoggerFactory.getLogger(PlugSim.class);
}
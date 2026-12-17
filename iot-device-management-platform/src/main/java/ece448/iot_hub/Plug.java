package ece448.iot_hub;

public class Plug {
    private String plugName;
    private String currentState;
    private int currentPower;

    public Plug(String plugName, String currentState, int currentPower) {
        this.plugName = plugName;
        this.currentState = currentState;
        this.currentPower = currentPower;
    }

    public String getName() {
        return plugName;
    }

    public String getState() {
        return currentState;
    }

    public int getPower() {
        return currentPower;
    }

    public void setState(String state) {
        this.currentState = state;
    }

    public void setPower(int power) {
        this.currentPower = power;
    }
}
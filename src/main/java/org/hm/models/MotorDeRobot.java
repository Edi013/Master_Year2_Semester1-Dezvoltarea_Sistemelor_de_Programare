package org.hm.models;

public class MotorDeRobot {
    private static int count = 0;
    private int id;

    public MotorDeRobot() {
        id = ++count;
    }

    public int getId() {
        return id;
    }
}

package org.hm.models;

public class Robot {
    private static int count = 0;
    private int id;
    private ScheletDeRobot schelet;
    private MotorDeRobot motor;

    public Robot(ScheletDeRobot schelet, MotorDeRobot motor) {
        this.schelet = schelet;
        this.motor = motor;
        id = ++count;
    }

    public void assemble() {
        System.out.println("Robot #" + id + " asamblat folosind Schelet #"
                + schelet.getId() + " si Motor #" + motor.getId());
    }
}


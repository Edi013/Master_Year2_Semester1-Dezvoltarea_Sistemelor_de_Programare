package org.hm.models;

public class ScheletDeRobot {
    private static int count = 0;
    private int id;

    public ScheletDeRobot() {
        id = ++count;
    }

    public int getId() {
        return id;
    }
}
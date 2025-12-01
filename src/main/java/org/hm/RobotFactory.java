package org.hm;

import org.hm.producers.RobotProducer;
import org.hm.models.MotorDeRobot;
import org.hm.models.ScheletDeRobot;
import org.hm.producers.MotorProducer;
import org.hm.producers.ScheletProducer;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class RobotFactory {
    public static void main(String[] args) {
        Properties props = new Properties();

        try (InputStream inputStream = RobotFactory.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (inputStream == null) {
                System.err.println("File config.properties not found in resources!");
                return;
            }
            props.load(inputStream);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        int scheletDelay = Integer.parseInt(props.getProperty("schelet_delay", "1000"));
        int motorDelay = Integer.parseInt(props.getProperty("motor_delay", "1500"));
        int assembleDelay = Integer.parseInt(props.getProperty("robot_assemble_delay", "2000"));

        BlockingQueue<ScheletDeRobot> scheletQueue = new LinkedBlockingQueue<>();
        BlockingQueue<MotorDeRobot> motorQueue = new LinkedBlockingQueue<>();

        Thread scheletThread = new Thread(new ScheletProducer(scheletQueue, scheletDelay));
        Thread motorThread = new Thread(new MotorProducer(motorQueue, motorDelay));
        Thread robotThread = new Thread(new RobotProducer(scheletQueue, motorQueue, assembleDelay));

        scheletThread.start();
        motorThread.start();
        robotThread.start();
    }
}


package org.hm.producers;

import org.hm.models.MotorDeRobot;
import org.hm.models.ScheletDeRobot;
import org.hm.models.Robot;

import java.util.concurrent.BlockingQueue;

public class RobotProducer implements Runnable {
    private BlockingQueue<ScheletDeRobot> scheletQueue;
    private BlockingQueue<MotorDeRobot> motorQueue;
    private int assembleDelay;

    public RobotProducer(BlockingQueue<ScheletDeRobot> scheletQueue,
                         BlockingQueue<MotorDeRobot> motorQueue,
                         int assembleDelay) {
        this.scheletQueue = scheletQueue;
        this.motorQueue = motorQueue;
        this.assembleDelay = assembleDelay;
    }

    @Override
    public void run() {
        try {
            while (true) {
                ScheletDeRobot schelet = scheletQueue.take();
                MotorDeRobot motor = motorQueue.take();
                Thread.sleep(assembleDelay);
                Robot robot = new Robot(schelet, motor);
                robot.assemble();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
